package com.example.opengluco.wear.updater

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.opengluco.core.data.AppUpdateRepository
import com.example.opengluco.core.model.AppReleaseInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.security.MessageDigest

@Serializable
data class WearOtaMetadata(
    val versionName: String,
    val sha256: String,
    val sizeBytes: Long = 0L
)

sealed interface WearReceiveResult {
    data class Ready(val apkFile: File, val versionName: String, val canInstall: Boolean) : WearReceiveResult
    data class Error(val code: String, val message: String) : WearReceiveResult
}

sealed interface WearInstallOutcome {
    object SessionCommitted : WearInstallOutcome
    object NeedsInstallPermission : WearInstallOutcome
    data class Error(val message: String) : WearInstallOutcome
}

object WearApkInstaller {

    private const val TAG = "WearApkInstaller"
    private const val PREFS_NAME = "opengluco_wear_ota"
    private const val KEY_META_JSON = "expected_meta_json"
    private const val KEY_READY_VERSION = "ready_version"
    private const val CHANNEL_ID_OTA = "opengluco_wear_ota_channel"
    private const val NOTIFICATION_ID_OTA = 9401
    private const val NOTIFICATION_ID_CONFIRM = 9402
    private const val NOTIFICATION_ID_RESULT = 9403
    private const val MAX_APK_BYTES = 120L * 1024L * 1024L

    const val PATH_OTA_PING = "/opengluco_wear_ota_ping"
    const val PATH_OTA_META = "/opengluco_wear_ota_meta"
    const val PATH_OTA_APK = "/opengluco_wear_ota_apk"
    const val PATH_OTA_DIRECT_URL = "/opengluco_wear_ota_direct_url"
    const val PATH_OTA_STATUS = "/opengluco_wear_ota_status"

    private val updateRepository = AppUpdateRepository()

    fun getCurrentVersionName(context: Context): String {
        return try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
        } catch (_: Exception) {
            "1.0.0"
        }
    }

    suspend fun checkLatestWatchRelease(context: Context): Result<AppReleaseInfo> {
        return updateRepository.checkLatestRelease(
            currentVersionName = getCurrentVersionName(context),
            targetKeyword = "Wear"
        )
    }

    /**
     * Descarga el APK de Wear OS directamente desde GitHub Releases por HTTPS (Wi-Fi o puente de red
     * nativo de Wear OS), verifica SHA-256 (si esta disponible) y firma oficial CN=OpenGluco,
     * y lo promociona a opengluco_wear_incoming.apk listo para PackageInstaller.
     */
    suspend fun downloadAndVerifyDirectApk(
        context: Context,
        versionName: String,
        apkUrl: String,
        expectedSha256: String = "",
        onProgress: (Int) -> Unit = {}
    ): WearReceiveResult = withContext(Dispatchers.IO) {
        if (apkUrl.isBlank() || !updateRepository.isAllowedGitHubUrl(apkUrl)) {
            return@withContext WearReceiveResult.Error(
                "INVALID_URL",
                "Origen de descarga no autorizado para OpenGluco."
            )
        }

        val tempFile = getIncomingTempApkFile(context)
        if (tempFile.exists()) tempFile.delete()

        val downloadRes = updateRepository.downloadApk(
            apkUrl = apkUrl,
            destinationFile = tempFile,
            expectedSha256 = expectedSha256,
            onProgress = onProgress
        )
        if (downloadRes.isFailure) {
            tempFile.delete()
            val msg = downloadRes.exceptionOrNull()?.message ?: "Sin conexión a GitHub Releases."
            return@withContext WearReceiveResult.Error("DOWNLOAD_ERROR", msg)
        }

        val effectiveSha = expectedSha256.trim().ifBlank { updateRepository.calculateSha256(tempFile) }
        val metaJson = JSONObject().apply {
            put("versionName", versionName.ifBlank { "Nueva" })
            put("sha256", effectiveSha)
            put("sizeBytes", tempFile.length())
        }.toString()
        saveExpectedMetadata(context, metaJson)

        verifyReceivedApkFile(context, tempFile)
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun getIncomingApkFile(context: Context): File {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        return File(dir, "opengluco_wear_incoming.apk")
    }

    fun getIncomingTempApkFile(context: Context): File {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        return File(dir, "opengluco_wear_incoming.tmp")
    }

    fun saveExpectedMetadata(context: Context, rawJson: String): WearOtaMetadata? {
        return try {
            val meta = json.decodeFromString<WearOtaMetadata>(rawJson)
            if (meta.sha256.length != 64 || meta.versionName.isBlank()) return null
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_META_JSON, rawJson)
                .commit()
            meta
        } catch (e: Exception) {
            Log.w(TAG, "Metadatos OTA invalidos: ${e.message}")
            null
        }
    }

    fun getExpectedMetadata(context: Context): WearOtaMetadata? {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_META_JSON, null) ?: return null
        return try {
            json.decodeFromString<WearOtaMetadata>(raw)
        } catch (_: Exception) {
            null
        }
    }

    fun getReadyVersionName(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_READY_VERSION, null)
            ?: getExpectedMetadata(context)?.versionName
            ?: "Nueva"
    }

    fun clearPendingUpdate(context: Context) {
        try {
            getIncomingApkFile(context).delete()
        } catch (_: Exception) {}
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_READY_VERSION)
            .apply()
    }

    /**
     * Devuelve la version pendiente lista para instalar si existe un APK verificado en cache
     * con versionCode estrictamente mayor que el instalado. Limpia automaticamente APKs ya instalados.
     */
    @Suppress("DEPRECATION")
    fun getPendingUpdateVersion(context: Context): String? {
        val apkFile = getIncomingApkFile(context)
        if (!apkFile.exists() || apkFile.length() <= 0L) return null
        return try {
            val pm = context.packageManager
            val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)
            val currentInfo = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            if (archiveInfo == null || archiveInfo.packageName != context.packageName) {
                clearPendingUpdate(context)
                return null
            }
            if (archiveInfo.longVersionCode <= currentInfo.longVersionCode) {
                clearPendingUpdate(context)
                return null
            }
            if (verifyPackageAndSignature(context, apkFile) != null) {
                clearPendingUpdate(context)
                return null
            }
            archiveInfo.versionName ?: getReadyVersionName(context)
        } catch (_: Exception) {
            null
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun receiveAndVerifyApk(context: Context, inputStream: InputStream): WearReceiveResult {
        val tempFile = getIncomingTempApkFile(context)
        if (tempFile.exists()) tempFile.delete()

        var totalBytes = 0L
        try {
            FileOutputStream(tempFile).use { out ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val read = inputStream.read(buffer)
                    if (read <= 0) break
                    totalBytes += read
                    if (totalBytes > MAX_APK_BYTES) {
                        out.close()
                        tempFile.delete()
                        return WearReceiveResult.Error("TOO_LARGE", "El archivo APK supera el limite permitido.")
                    }
                    out.write(buffer, 0, read)
                }
                out.flush()
            }
        } catch (e: Exception) {
            tempFile.delete()
            return WearReceiveResult.Error("IO_ERROR", "Error al recibir el APK: ${e.message}")
        }

        return verifyReceivedApkFile(context, tempFile)
    }

    /**
     * Valida un archivo APK ya escrito en disco (por ChannelClient.receiveFile o InputStream):
     * comprueba metadatos SHA-256, firma CN=OpenGluco, lo promueve a opengluco_wear_incoming.apk
     * y publica la notificacion de actualizacion lista.
     */
    fun verifyReceivedApkFile(context: Context, receivedFile: File): WearReceiveResult {
        var expectedMeta = getExpectedMetadata(context)
        if (expectedMeta == null) {
            // Reintento breve por si el canal Bluetooth abrio milisegundos antes que el mensaje PATH_OTA_META
            for (attempt in 0 until 25) {
                try {
                    Thread.sleep(100L)
                } catch (_: InterruptedException) {
                    break
                }
                expectedMeta = getExpectedMetadata(context)
                if (expectedMeta != null) break
            }
        }
        val meta = expectedMeta
            ?: run {
                receivedFile.delete()
                return WearReceiveResult.Error("NO_META", "Faltan metadatos SHA-256 antes de recibir el APK.")
            }

        if (!receivedFile.exists() || receivedFile.length() <= 0L) {
            receivedFile.delete()
            return WearReceiveResult.Error("EMPTY", "APK vacio recibido.")
        }

        if (receivedFile.length() > MAX_APK_BYTES) {
            receivedFile.delete()
            return WearReceiveResult.Error("TOO_LARGE", "El archivo APK supera el limite permitido.")
        }

        val actualSha256 = try {
            val digest = MessageDigest.getInstance("SHA-256")
            FileInputStream(receivedFile).use { input ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    digest.update(buffer, 0, read)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            receivedFile.delete()
            return WearReceiveResult.Error("IO_ERROR", "Error calculando integridad del APK: ${e.message}")
        }

        if (!actualSha256.equals(meta.sha256.trim(), ignoreCase = true)) {
            receivedFile.delete()
            return WearReceiveResult.Error("CHECKSUM_MISMATCH", "Error de integridad SHA-256 en el reloj.")
        }

        val sigError = verifyPackageAndSignature(context, receivedFile)
        if (sigError != null) {
            receivedFile.delete()
            return sigError
        }

        val targetFile = getIncomingApkFile(context)
        if (receivedFile.absolutePath != targetFile.absolutePath) {
            if (targetFile.exists()) targetFile.delete()
            if (!receivedFile.renameTo(targetFile)) {
                try {
                    receivedFile.copyTo(targetFile, overwrite = true)
                    receivedFile.delete()
                } catch (e: Exception) {
                    receivedFile.delete()
                    return WearReceiveResult.Error("IO_ERROR", "No se pudo guardar el APK verificado: ${e.message}")
                }
            }
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_READY_VERSION, meta.versionName)
            .commit()

        val canInstall = canRequestPackageInstalls(context)
        postUpdateReadyNotification(context, meta.versionName, canInstall)
        return WearReceiveResult.Ready(targetFile, meta.versionName, canInstall)
    }

    @Suppress("DEPRECATION")
    private fun verifyPackageAndSignature(context: Context, apkFile: File): WearReceiveResult.Error? {
        val pm = context.packageManager
        val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)
            ?: return WearReceiveResult.Error("INVALID_APK", "Paquete APK no valido.")

        if (archiveInfo.packageName != context.packageName) {
            return WearReceiveResult.Error("WRONG_PACKAGE", "El paquete no corresponde a OpenGluco.")
        }

        val currentInfo = try {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        } catch (_: Exception) {
            null
        }
        if (currentInfo != null && archiveInfo.longVersionCode < currentInfo.longVersionCode) {
            return WearReceiveResult.Error("DOWNGRADE", "La version recibida es anterior a la instalada.")
        }

        val installedSigners = currentInfo?.signingInfo?.let { it.apkContentsSigners ?: it.signingCertificateHistory }
        val archiveSigners = archiveInfo.signingInfo?.let { it.apkContentsSigners ?: it.signingCertificateHistory }
        val installedDigests = installedSigners
            ?.map { sha256Hex(it.toByteArray()) }?.toSet().orEmpty()
        val archiveDigests = archiveSigners
            ?.map { sha256Hex(it.toByteArray()) }?.toSet().orEmpty()
        if (archiveDigests.isEmpty() || (installedDigests.isNotEmpty() && installedDigests.intersect(archiveDigests).isEmpty())) {
            return WearReceiveResult.Error("SIGNATURE_MISMATCH", "La firma del APK no coincide con CN=OpenGluco.")
        }
        return null
    }

    fun commitPackageInstallerSession(context: Context, apkFile: File): WearInstallOutcome {
        if (!apkFile.exists() || apkFile.length() <= 0L) {
            return WearInstallOutcome.Error("No hay ningun APK listo para instalar.")
        }
        val sigError = verifyPackageAndSignature(context, apkFile)
        if (sigError != null) {
            apkFile.delete()
            return WearInstallOutcome.Error(sigError.message)
        }
        if (!canRequestPackageInstalls(context)) {
            return WearInstallOutcome.NeedsInstallPermission
        }

        return try {
            val packageInstaller = context.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                setAppPackageName(context.packageName)
                setSize(apkFile.length())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
                }
            }
            val sessionId = packageInstaller.createSession(params)
            val session = packageInstaller.openSession(sessionId)
            session.use { s ->
                FileInputStream(apkFile).use { input ->
                    s.openWrite("opengluco_wear_update.apk", 0L, apkFile.length()).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                        }
                        s.fsync(output)
                    }
                }
                val callbackIntent = Intent(context, WearApkInstallResultReceiver::class.java).apply {
                    action = WearApkInstallResultReceiver.ACTION_INSTALL_RESULT
                }
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
                val pendingIntent = PendingIntent.getBroadcast(context, sessionId, callbackIntent, flags)
                s.commit(pendingIntent.intentSender)
            }
            WearInstallOutcome.SessionCommitted
        } catch (e: Exception) {
            Log.e(TAG, "Error iniciando PackageInstaller: ${e.message}", e)
            WearInstallOutcome.Error(e.message ?: "No se pudo iniciar la instalacion en Wear OS.")
        }
    }

    private fun ensureOtaChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID_OTA,
                "Actualizaciones OpenGluco",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }
    }

    fun postUpdateReadyNotification(context: Context, versionName: String, canInstall: Boolean) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        ensureOtaChannel(manager)

        val promptIntent = Intent(context, WearUpdatePromptActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(WearUpdatePromptActivity.EXTRA_VERSION_NAME, versionName)
        }
        val piFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(context, NOTIFICATION_ID_OTA, promptIntent, piFlags)

        val bodyText = if (canInstall) {
            "OpenGluco v$versionName lista. Pulsa para actualizar."
        } else {
            "v$versionName recibida. Falta permiso de instalacion en Wear OS."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_OTA)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("Actualizacion lista")
            .setContentText(bodyText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            manager.notify(NOTIFICATION_ID_OTA, notification)
        } catch (e: SecurityException) {
            Log.w(TAG, "Sin permiso POST_NOTIFICATIONS en Wear: ${e.message}")
        }
    }

    fun postConfirmInstallNotification(context: Context, confirmIntent: Intent) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        ensureOtaChannel(manager)

        val safeIntent = Intent(confirmIntent).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val piFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(context, NOTIFICATION_ID_CONFIRM, safeIntent, piFlags)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_OTA)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("Confirmar instalacion")
            .setContentText("Pulsa aqui para completar la actualizacion de OpenGluco.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            manager.notify(NOTIFICATION_ID_CONFIRM, notification)
        } catch (e: SecurityException) {
            Log.w(TAG, "Sin permiso POST_NOTIFICATIONS para confirmar instalacion: ${e.message}")
        }
    }

    fun postInstallResultNotification(context: Context, title: String, message: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        ensureOtaChannel(manager)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_OTA)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(NOTIFICATION_ID_RESULT, notification)
        } catch (_: SecurityException) {}
    }

    private fun sha256Hex(bytes: ByteArray): String {
        return MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}
