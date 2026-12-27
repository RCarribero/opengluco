package com.example.opengluco.mobile.updater

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import com.example.opengluco.core.data.AppUpdateRepository
import com.example.opengluco.core.model.AppReleaseInfo
import com.google.android.gms.tasks.Task
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class ConnectedWatchNode(
    val id: String,
    val displayName: String
)

object WearApkUpdateSender {

    private const val TAG = "WearApkUpdateSender"
    const val PATH_OTA_META = "/opengluco_wear_ota_meta"
    const val PATH_OTA_APK = "/opengluco_wear_ota_apk"
    const val PATH_OTA_STATUS = "/opengluco_wear_ota_status"

    private val repository = AppUpdateRepository()

    suspend fun getConnectedWatchNodes(context: Context): List<ConnectedWatchNode> = withContext(Dispatchers.IO) {
        try {
            val nodes = awaitTask(Wearable.getNodeClient(context).connectedNodes)
            nodes.map { ConnectedWatchNode(id = it.id, displayName = it.displayName) }
        } catch (e: Exception) {
            Log.w(TAG, "No se pudieron consultar nodos Wear OS: ${e.message}")
            emptyList()
        }
    }

    suspend fun fetchLatestWearRelease(): Result<AppReleaseInfo> {
        return repository.checkLatestRelease(
            currentVersionName = "0.0.0",
            targetKeyword = "Wear"
        )
    }

    suspend fun downloadAndSendToWatch(
        context: Context,
        releaseInfo: AppReleaseInfo,
        targetNode: ConnectedWatchNode,
        onStage: (String) -> Unit,
        onProgress: (Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (releaseInfo.apkDownloadUrl.isBlank()) {
            return@withContext Result.failure(IllegalStateException("La release no incluye un APK para Wear OS."))
        }

        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val apkFile = File(updatesDir, "opengluco_wear_outbound.apk")

        try {
            onStage("Descargando APK del reloj...")
            onProgress(0)
            val downloadRes = repository.downloadApk(
                apkUrl = releaseInfo.apkDownloadUrl,
                destinationFile = apkFile,
                expectedSha256 = releaseInfo.apkSha256,
                onProgress = { pct -> onProgress((pct * 0.5f).toInt().coerceIn(0, 50)) }
            )
            if (downloadRes.isFailure) {
                return@withContext Result.failure(downloadRes.exceptionOrNull() ?: Exception("Fallo al descargar APK Wear."))
            }

            onStage("Verificando firma oficial...")
            val verifyError = verifyWearApkSignature(context, apkFile)
            if (verifyError != null) {
                apkFile.delete()
                return@withContext Result.failure(SecurityException(verifyError))
            }

            val sha256 = repository.calculateSha256(apkFile)
            val metaJson = JSONObject().apply {
                put("versionName", releaseInfo.versionName)
                put("sha256", sha256)
                put("sizeBytes", apkFile.length())
            }.toString()

            onStage("Preparando envio a ${targetNode.displayName}...")
            val messageClient = Wearable.getMessageClient(context)
            awaitTask(
                messageClient.sendMessage(
                    targetNode.id,
                    PATH_OTA_META,
                    metaJson.toByteArray(Charsets.UTF_8)
                )
            )

            onStage("Enviando APK a ${targetNode.displayName}...")
            val channelClient = Wearable.getChannelClient(context)
            val channel = awaitTask(channelClient.openChannel(targetNode.id, PATH_OTA_APK))
            try {
                val outputStream = awaitTask(channelClient.getOutputStream(channel))
                val totalLength = apkFile.length().coerceAtLeast(1L)
                var sentBytes = 0L
                outputStream.use { out ->
                    FileInputStream(apkFile).use { input ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            out.write(buffer, 0, read)
                            sentBytes += read
                            val transferPct = ((sentBytes * 50L) / totalLength).toInt().coerceIn(0, 50)
                            onProgress(50 + transferPct)
                        }
                    }
                    out.flush()
                }
            } finally {
                try {
                    awaitTask(channelClient.close(channel))
                } catch (_: Exception) {}
            }

            onProgress(100)
            onStage("Transferencia completada. Verificando en el reloj...")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error enviando actualizacion al reloj: ${e.message}", e)
            Result.failure(e)
        } finally {
            apkFile.delete()
        }
    }

    @Suppress("DEPRECATION")
    private fun verifyWearApkSignature(context: Context, apkFile: File): String? {
        if (!apkFile.exists() || apkFile.length() <= 0L) {
            return "El APK descargado esta vacio."
        }
        val pm = context.packageManager
        val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)
            ?: return "El archivo descargado no es un APK valido."
        if (archiveInfo.packageName != context.packageName) {
            return "El identificador del paquete Wear no coincide con OpenGluco."
        }
        val currentInfo = try {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        } catch (_: Exception) {
            null
        }
        val installedDigests = currentInfo?.signingInfo?.apkContentsSigners
            ?.map { sha256Hex(it.toByteArray()) }?.toSet().orEmpty()
        val archiveDigests = archiveInfo.signingInfo?.apkContentsSigners
            ?.map { sha256Hex(it.toByteArray()) }?.toSet().orEmpty()
        if (archiveDigests.isEmpty() || (installedDigests.isNotEmpty() && installedDigests.intersect(archiveDigests).isEmpty())) {
            return "La firma del APK de Wear OS no coincide con el certificado oficial instalado."
        }
        return null
    }

    private fun sha256Hex(bytes: ByteArray): String {
        return MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }

    private suspend fun <T> awaitTask(task: Task<T>): T {
        return suspendCancellableCoroutine { cont ->
            task.addOnSuccessListener { result ->
                if (cont.isActive) cont.resume(result)
            }.addOnFailureListener { e ->
                if (cont.isActive) cont.resumeWithException(e)
            }
        }
    }
}
