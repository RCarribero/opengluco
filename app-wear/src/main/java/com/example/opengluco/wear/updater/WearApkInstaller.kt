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
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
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
    private const val MAX_APK_BYTES = 120L * 1024L * 1024L

    const val PATH_OTA_META = "/opengluco_wear_ota_meta"
    const val PATH_OTA_APK = "/opengluco_wear_ota_apk"
    const val PATH_OTA_STATUS = "/opengluco_wear_ota_status"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun getIncomingApkFile(context: Context): File {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        return File(dir, "opengluco_wear_incoming.apk")
    }

    fun saveExpectedMetadata(context: Context, rawJson: String): WearOtaMetadata? {
        return try {
            val meta = json.decodeFromString<WearOtaMetadata>(rawJson)
            if (meta.sha256.length != 64 || meta.versionName.isBlank()) return null
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_META_JSON, rawJson)
                .apply()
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

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun receiveAndVerifyApk(context: Context, inputStream: InputStream): WearReceiveResult {
        val expectedMeta = getExpectedMetadata(context)
            ?: return WearReceiveResult.Error("NO_META", "Faltan metadatos SHA-256 antes de recibir el APK.")

        val targetFile = getIncomingApkFile(context)
        if (targetFile.exists()) targetFile.delete()

        val digest = MessageDigest.getInstance("SHA-256")
        var totalBytes = 0L
        try {
            FileOutputStream(targetFile).use { out ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val read = inputStream.read(buffer)
                    if (read <= 0) break
                    totalBytes += read
                    if (totalBytes > MAX_APK_BYTES) {
                        out.close()
                        targetFile.delete()
                        return WearReceiveResult.Error("TOO_LARGE", "El archivo APK supera el limite permitido.")
                    }
                    digest.update(buffer, 0, read)
                    out.write(buffer, 0, read)
                }
                out.flush()
            }
        } catch (e: Exception) {
            targetFile.delete()
            return WearReceiveResult.Error("IO_ERROR", "Error al recibir el APK: ${e.message}")
        }

        if (totalBytes <= 0L) {
            targetFile.delete()
            return WearReceiveResult.Error("EMPTY", "APK vacio recibido.")
        }

        val actualSha256 = digest.digest().joinToString("") { "%02x".format(it) }
        if (!actualSha256.equals(expectedMeta.sha256.trim(), ignoreCase = true)) {
            targetFile.delete()
            return WearReceiveResult.Error("CHECKSUM_MISMATCH", "Error de integridad SHA-256 en el reloj.")
        }

        val sigError = verifyPackageAndSignature(context, targetFile)
        if (sigError != null) {
            targetFile.delete()
            return sigError
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_READY_VERSION, expectedMeta.versionName)
            .apply()

        val canInstall = canRequestPackageInstalls(context)
        postUpdateReadyNotification(context, expectedMeta.versionName, canInstall)
        return WearReceiveResult.Ready(targetFile, expectedMeta.versionName, canInstall)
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

        val installedDigests = currentInfo?.signingInfo?.apkContentsSigners
            ?.map { sha256Hex(it.toByteArray()) }?.toSet().orEmpty()
        val archiveDigests = archiveInfo.signingInfo?.apkContentsSigners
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

    fun postUpdateReadyNotification(context: Context, versionName: String, canInstall: Boolean) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID_OTA,
                "Actualizaciones OpenGluco",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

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

    fun postInstallResultNotification(context: Context, title: String, message: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID_OTA,
                "Actualizaciones OpenGluco",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_OTA)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(NOTIFICATION_ID_OTA + 1, notification)
        } catch (_: SecurityException) {}
    }

    private fun sha256Hex(bytes: ByteArray): String {
        return MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}
