package com.example.opengluco.mobile.updater

import android.content.Context
import android.content.pm.PackageManager
import android.os.PowerManager
import android.util.Log
import com.example.opengluco.core.data.AppUpdateRepository
import com.example.opengluco.core.model.AppReleaseInfo
import com.google.android.gms.tasks.Task
import com.google.android.gms.wearable.ChannelClient
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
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
    private const val WATCH_CONFIRM_TIMEOUT_MS = 180_000L
    private const val POST_CLOSE_STATUS_GRACE_MS = 15_000L
    private const val DISCONNECT_STATUS_GRACE_MS = 3_000L
    const val PATH_OTA_PING = "/opengluco_wear_ota_ping"
    const val PATH_OTA_META = "/opengluco_wear_ota_meta"
    const val PATH_OTA_APK = "/opengluco_wear_ota_apk"
    const val PATH_OTA_DIRECT_URL = "/opengluco_wear_ota_direct_url"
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

    suspend fun pingWatchNode(context: Context, nodeId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            awaitTask(
                Wearable.getMessageClient(context).sendMessage(
                    nodeId,
                    PATH_OTA_PING,
                    "PING".toByteArray(Charsets.UTF_8)
                )
            )
            true
        } catch (e: Exception) {
            Log.w(TAG, "No se pudo consultar estado OTA del reloj: ${e.message}")
            false
        }
    }

    suspend fun fetchLatestWearRelease(): Result<AppReleaseInfo> {
        return repository.checkLatestRelease(
            currentVersionName = "0.0.0",
            targetKeyword = "Wear"
        )
    }

    /**
     * Dispara una descarga directa por HTTPS en el propio reloj enviando solo un mensaje ligero
     * (~250 bytes) con la URL oficial de GitHub Releases y el digest SHA-256 esperado.
     * Evita el tunel Bluetooth ChannelClient para archivos grandes.
     */
    suspend fun triggerDirectWatchUpdate(
        context: Context,
        releaseInfo: AppReleaseInfo,
        targetNode: ConnectedWatchNode,
        onStage: (String) -> Unit,
        onProgress: (Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (releaseInfo.apkDownloadUrl.isBlank()) {
            return@withContext Result.failure(IllegalStateException("La release no incluye un APK para Wear OS."))
        }

        val messageClient = Wearable.getMessageClient(context)
        val watchVerdict = CompletableDeferred<String>()
        val statusListener = MessageClient.OnMessageReceivedListener { event ->
            if (event.path == PATH_OTA_STATUS && event.sourceNodeId == targetNode.id) {
                val payload = String(event.data, Charsets.UTF_8)
                when {
                    payload.startsWith("PROGRESS:") -> {
                        val pct = payload.substringAfter("PROGRESS:").toIntOrNull()
                        if (pct != null) {
                            onProgress(pct.coerceIn(5, 95))
                            onStage("El reloj está descargando v${releaseInfo.versionName} por HTTPS...")
                        }
                    }
                    payload.startsWith("READY:") ||
                        payload.startsWith("NEEDS_PERMISSION:") ||
                        payload.startsWith("ERROR:") -> {
                        watchVerdict.complete(payload)
                    }
                }
            }
        }

        try {
            messageClient.addListener(statusListener)
            onStage("Solicitando descarga HTTPS directa en ${targetNode.displayName}...")
            onProgress(5)

            val payloadJson = JSONObject().apply {
                put("versionName", releaseInfo.versionName)
                put("apkDownloadUrl", releaseInfo.apkDownloadUrl)
                put("sha256", releaseInfo.apkSha256)
            }.toString()

            awaitTask(
                messageClient.sendMessage(
                    targetNode.id,
                    PATH_OTA_DIRECT_URL,
                    payloadJson.toByteArray(Charsets.UTF_8)
                )
            )
            onStage("Esperando descarga directa en ${targetNode.displayName}...")

            val verdict = withTimeoutOrNull(WATCH_CONFIRM_TIMEOUT_MS) { watchVerdict.await() }
                ?: return@withContext Result.failure(
                    IllegalStateException("Tiempo de espera agotado esperando descarga directa en ${targetNode.displayName}.")
                )

            if (verdict.startsWith("ERROR:")) {
                return@withContext Result.failure(IllegalStateException(verdict.substringAfter("ERROR:")))
            }

            onProgress(100)
            onStage("APK verificado en ${targetNode.displayName}.")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error disparando descarga HTTPS directa en el reloj: ${e.message}", e)
            Result.failure(e)
        } finally {
            try {
                messageClient.removeListener(statusListener)
            } catch (_: Exception) {}
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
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
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = try {
            powerManager?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "OpenGluco:MobileOtaSend")?.apply {
                acquire(300_000L)
            }
        } catch (_: Exception) {
            null
        }

        val messageClient = Wearable.getMessageClient(context)
        val channelClient = Wearable.getChannelClient(context)
        val watchVerdict = CompletableDeferred<String>()
        val channelClosedReason = CompletableDeferred<Int>()

        val statusListener = MessageClient.OnMessageReceivedListener { event ->
            if (event.path == PATH_OTA_STATUS && event.sourceNodeId == targetNode.id) {
                val payload = String(event.data, Charsets.UTF_8)
                if (payload.startsWith("READY:") ||
                    payload.startsWith("NEEDS_PERMISSION:") ||
                    payload.startsWith("ERROR:")
                ) {
                    watchVerdict.complete(payload)
                }
            }
        }
        val channelCallback = object : ChannelClient.ChannelCallback() {
            override fun onChannelClosed(
                channel: ChannelClient.Channel,
                closeReason: Int,
                appSpecificErrorCode: Int
            ) {
                if (channel.nodeId == targetNode.id && channel.path == PATH_OTA_APK) {
                    channelClosedReason.complete(closeReason)
                }
            }

            override fun onOutputClosed(
                channel: ChannelClient.Channel,
                closeReason: Int,
                appSpecificErrorCode: Int
            ) {
                if (channel.nodeId == targetNode.id && channel.path == PATH_OTA_APK) {
                    if (closeReason == CLOSE_REASON_DISCONNECTED) {
                        channelClosedReason.complete(closeReason)
                    }
                }
            }
        }

        var openedChannel: ChannelClient.Channel? = null
        var shouldForceCloseChannel = false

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

            messageClient.addListener(statusListener)
            channelClient.registerChannelCallback(channelCallback)

            onStage("Preparando envío a ${targetNode.displayName}...")
            awaitTask(
                messageClient.sendMessage(
                    targetNode.id,
                    PATH_OTA_META,
                    metaJson.toByteArray(Charsets.UTF_8)
                )
            )
            // Margen breve para asegurar persistencia de metadatos antes de abrir el canal Bluetooth
            delay(450L)

            onStage("Enviando APK a ${targetNode.displayName}...")
            val channel = awaitTask(channelClient.openChannel(targetNode.id, PATH_OTA_APK))
            openedChannel = channel

            try {
                val outputStream = awaitTask(channelClient.getOutputStream(channel))
                val totalLength = apkFile.length().coerceAtLeast(1L)
                var sentBytes = 0L
                outputStream.use { out ->
                    FileInputStream(apkFile).use { input ->
                        val buffer = ByteArray(8 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            out.write(buffer, 0, read)
                            sentBytes += read
                            val transferPct = ((sentBytes * 42L) / totalLength).toInt().coerceIn(0, 42)
                            onProgress(50 + transferPct)
                        }
                    }
                    out.flush()
                }
            } catch (writeErr: Exception) {
                shouldForceCloseChannel = true
                val remoteMsg = withTimeoutOrNull(2_000L) { watchVerdict.await() }
                if (remoteMsg != null && remoteMsg.startsWith("ERROR:")) {
                    return@withContext Result.failure(IllegalStateException(remoteMsg.substringAfter("ERROR:")))
                }
                throw writeErr
            }

            // CRITICO: NO llamar a channelClient.close(channel) tras cerrar outputStream.
            // Cerrar outputStream encola el marcador EOF en orden detras de los paquetes Bluetooth.
            // Llamar a channelClient.close(channel) enviaria un CLOSE fuera de banda que aborta
            // la lectura en el reloj con ChannelIOException ("Channel closed").
            onProgress(95)
            onStage("Esperando verificación en ${targetNode.displayName}...")

            val deadlineMs = System.currentTimeMillis() + WATCH_CONFIRM_TIMEOUT_MS
            var disconnectedAtMs: Long? = null
            var closedNormallyAtMs: Long? = null
            while (System.currentTimeMillis() < deadlineMs && !watchVerdict.isCompleted) {
                if (channelClosedReason.isCompleted) {
                    val reason = channelClosedReason.getCompleted()
                    if (reason == ChannelClient.ChannelCallback.CLOSE_REASON_DISCONNECTED) {
                        if (disconnectedAtMs == null) disconnectedAtMs = System.currentTimeMillis()
                        if (System.currentTimeMillis() - disconnectedAtMs >= DISCONNECT_STATUS_GRACE_MS) break
                    } else {
                        if (closedNormallyAtMs == null) closedNormallyAtMs = System.currentTimeMillis()
                        if (System.currentTimeMillis() - closedNormallyAtMs >= POST_CLOSE_STATUS_GRACE_MS) break
                    }
                }
                delay(150L)
            }

            if (watchVerdict.isCompleted) {
                val verdict = watchVerdict.getCompleted()
                return@withContext when {
                    verdict.startsWith("ERROR:") -> {
                        Result.failure(IllegalStateException(verdict.substringAfter("ERROR:")))
                    }
                    else -> {
                        onProgress(100)
                        onStage("APK verificado en ${targetNode.displayName}.")
                        Result.success(Unit)
                    }
                }
            }

            if (channelClosedReason.isCompleted) {
                val reason = channelClosedReason.getCompleted()
                if (reason == ChannelClient.ChannelCallback.CLOSE_REASON_DISCONNECTED) {
                    shouldForceCloseChannel = true
                    return@withContext Result.failure(
                        IllegalStateException("Se perdió la conexión con ${targetNode.displayName} durante el envío. Acerca el reloj y reintenta.")
                    )
                }
                // El reloj cerro el canal limpiamente tras leer el EOF
                onProgress(100)
                onStage("Transferencia completada. Revisa el reloj para actualizar.")
                return@withContext Result.success(Unit)
            }

            shouldForceCloseChannel = true
            Result.failure(
                IllegalStateException("Tiempo de espera agotado esperando confirmación de ${targetNode.displayName}. Abre OpenGluco en el reloj y reintenta.")
            )
        } catch (e: Exception) {
            shouldForceCloseChannel = true
            Log.e(TAG, "Error enviando actualizacion al reloj: ${e.message}", e)
            Result.failure(e)
        } finally {
            if (shouldForceCloseChannel && openedChannel != null) {
                try {
                    awaitTask(channelClient.close(openedChannel))
                } catch (_: Exception) {}
            }
            try {
                messageClient.removeListener(statusListener)
            } catch (_: Exception) {}
            try {
                channelClient.unregisterChannelCallback(channelCallback)
            } catch (_: Exception) {}
            apkFile.delete()
            try {
                if (wakeLock?.isHeld == true) wakeLock.release()
            } catch (_: Exception) {}
        }
    }

    @Suppress("DEPRECATION")
    private fun verifyWearApkSignature(context: Context, apkFile: File): String? {
        if (!apkFile.exists() || apkFile.length() <= 0L) {
            return "El APK descargado está vacío."
        }
        val pm = context.packageManager
        val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)
            ?: return "El archivo descargado no es un APK válido."
        if (archiveInfo.packageName != context.packageName) {
            return "El identificador del paquete Wear no coincide con OpenGluco."
        }
        val currentInfo = try {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        } catch (_: Exception) {
            null
        }
        val installedSigners = currentInfo?.signingInfo?.let { it.apkContentsSigners ?: it.signingCertificateHistory }
        val archiveSigners = archiveInfo.signingInfo?.let { it.apkContentsSigners ?: it.signingCertificateHistory }
        val installedDigests = installedSigners
            ?.map { sha256Hex(it.toByteArray()) }?.toSet().orEmpty()
        val archiveDigests = archiveSigners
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
