package com.example.opengluco.wear.service

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.util.Log
import com.example.opengluco.core.data.AlarmRepository
import com.example.opengluco.core.data.UserPreferencesRepository
import com.example.opengluco.core.model.AlarmTriggerPayload
import com.example.opengluco.wear.notification.WearAlarmNotificationHelper
import com.example.opengluco.wear.updater.WearApkInstaller
import com.example.opengluco.wear.updater.WearReceiveResult
import com.example.opengluco.wear.updater.WearUpdatePromptActivity
import com.google.android.gms.wearable.ChannelClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.WearableListenerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.json.JSONObject

class WearAuthMessageListenerService : WearableListenerService() {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override fun onMessageReceived(messageEvent: MessageEvent) {
        when (messageEvent.path) {
            "/opengluco_alarms_sync" -> {
                val rawJson = String(messageEvent.data, Charsets.UTF_8)
                if (rawJson.isNotBlank()) {
                    val alarmRepository = AlarmRepository(applicationContext)
                    CoroutineScope(Dispatchers.IO).launch {
                        alarmRepository.importAlarmsFromJson(rawJson)
                    }
                }
            }
            "/opengluco_alarm_trigger" -> {
                val rawJson = String(messageEvent.data, Charsets.UTF_8)
                if (rawJson.isNotBlank()) {
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val payload = json.decodeFromString<AlarmTriggerPayload>(rawJson)
                            val prefs = UserPreferencesRepository(applicationContext)
                            val settings = prefs.userSettingsFlow.first()
                            if (settings.hapticAlertsEnabled) {
                                WearAlarmNotificationHelper.triggerAlarmBySeverity(
                                    context = applicationContext,
                                    alarm = payload.alarm,
                                    glucoseValueMgDl = payload.glucoseValueMgDl,
                                    trendArrow = payload.trendArrow
                                )
                            } else {
                                Log.i(TAG, "Alerta descartada en reloj: alertas hapticas desactivadas por el usuario")
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Error al procesar trigger de alarma en Wear OS: ${e.message}", e)
                        }
                    }
                }
            }
            "/opengluco_alarm_dismiss" -> {
                val alarmId = String(messageEvent.data, Charsets.UTF_8)
                if (alarmId.isNotBlank()) {
                    Log.i(TAG, "Orden de silenciar recibida desde el movil para alarma: $alarmId")
                    WearAlarmNotificationHelper.dismissAlarm(applicationContext, alarmId)
                }
            }
            WearApkInstaller.PATH_OTA_PING -> {
                val sourceNodeId = messageEvent.sourceNodeId
                try {
                    val pkgInfo = applicationContext.packageManager.getPackageInfo(applicationContext.packageName, 0)
                    val versionName = pkgInfo.versionName ?: "unknown"
                    val versionCode = pkgInfo.longVersionCode
                    val canInstall = WearApkInstaller.canRequestPackageInstalls(applicationContext)
                    val pongPayload = "PONG:$versionName:$versionCode:$canInstall:DIRECT_HTTPS"
                    Wearable.getMessageClient(applicationContext).sendMessage(
                        sourceNodeId,
                        WearApkInstaller.PATH_OTA_STATUS,
                        pongPayload.toByteArray(Charsets.UTF_8)
                    )
                } catch (e: Exception) {
                    Log.w(TAG, "Error respondiendo ping OTA Wear: ${e.message}")
                }
            }
            WearApkInstaller.PATH_OTA_DIRECT_URL -> {
                val sourceNodeId = messageEvent.sourceNodeId
                val rawJson = String(messageEvent.data, Charsets.UTF_8)
                if (rawJson.isNotBlank()) {
                    CoroutineScope(Dispatchers.IO).launch {
                        handleDirectHttpsUpdateTrigger(sourceNodeId, rawJson)
                    }
                }
            }
            WearApkInstaller.PATH_OTA_META -> {
                val rawJson = String(messageEvent.data, Charsets.UTF_8)
                if (rawJson.isNotBlank()) {
                    WearApkInstaller.saveExpectedMetadata(applicationContext, rawJson)
                    Log.i(TAG, "Metadatos OTA Wear recibidos desde el movil")
                }
            }
        }
    }

    override fun onChannelOpened(channel: ChannelClient.Channel) {
        if (channel.path != WearApkInstaller.PATH_OTA_APK) return
        val channelClient = Wearable.getChannelClient(applicationContext)
        val messageClient = Wearable.getMessageClient(applicationContext)
        val sourceNodeId = channel.nodeId
        val tempFile = WearApkInstaller.getIncomingTempApkFile(applicationContext)

        try {
            if (tempFile.exists()) tempFile.delete()
            tempFile.createNewFile()
        } catch (e: Exception) {
            Log.e(TAG, "No se pudo preparar archivo temporal OTA: ${e.message}", e)
            try { channelClient.close(channel) } catch (_: Exception) {}
            messageClient.sendMessage(
                sourceNodeId,
                WearApkInstaller.PATH_OTA_STATUS,
                "ERROR:No se pudo preparar almacenamiento temporal en el reloj.".toByteArray(Charsets.UTF_8)
            )
            return
        }

        // Delegar la recepcion del APK al daemon de Google Play Services (receiveFile) para que
        // la transferencia sobreviva aunque Wear OS desvincule el WearableListenerService.
        // El cierre limpio del canal y la verificacion SHA-256 ocurren en onInputClosed().
        channelClient.receiveFile(channel, Uri.fromFile(tempFile), false)
            .addOnSuccessListener {
                Log.i(TAG, "Recepcion OTA nativa iniciada en ${tempFile.name}")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error iniciando receiveFile OTA en Wear: ${e.message}", e)
                try { tempFile.delete() } catch (_: Exception) {}
                try { channelClient.close(channel) } catch (_: Exception) {}
                messageClient.sendMessage(
                    sourceNodeId,
                    WearApkInstaller.PATH_OTA_STATUS,
                    "ERROR:Error al recibir el APK: ${e.message ?: "Fallo de canal"}".toByteArray(Charsets.UTF_8)
                )
            }
    }

    override fun onInputClosed(
        channel: ChannelClient.Channel,
        closeReason: Int,
        appSpecificErrorCode: Int
    ) {
        if (channel.path != WearApkInstaller.PATH_OTA_APK) return
        val channelClient = Wearable.getChannelClient(applicationContext)
        val messageClient = Wearable.getMessageClient(applicationContext)
        val sourceNodeId = channel.nodeId
        val tempFile = WearApkInstaller.getIncomingTempApkFile(applicationContext)

        if (closeReason != ChannelClient.ChannelCallback.CLOSE_REASON_NORMAL) {
            Log.e(TAG, "Canal OTA cerrado antes de completar transferencia (closeReason=$closeReason, err=$appSpecificErrorCode)")
            try { tempFile.delete() } catch (_: Exception) {}
            try { channelClient.close(channel) } catch (_: Exception) {}
            val reasonMsg = when (closeReason) {
                ChannelClient.ChannelCallback.CLOSE_REASON_DISCONNECTED ->
                    "Conexión Bluetooth interrumpida durante la transferencia."
                ChannelClient.ChannelCallback.CLOSE_REASON_REMOTE_CLOSE ->
                    "El móvil cerró el canal antes de completar el envío."
                else ->
                    "Transferencia interrumpida en el reloj (código $closeReason)."
            }
            messageClient.sendMessage(
                sourceNodeId,
                WearApkInstaller.PATH_OTA_STATUS,
                "ERROR:$reasonMsg".toByteArray(Charsets.UTF_8)
            )
            return
        }

        val powerManager = applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = try {
            powerManager?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "OpenGluco:WearOtaVerify")?.apply {
                acquire(60_000L)
            }
        } catch (_: Exception) {
            null
        }

        try {
            // onInputClosed se ejecuta en el hilo de fondo de WearableListenerService:
            // verificar directamente garantiza que el servicio permanezca activo hasta enviar el veredicto.
            val result = WearApkInstaller.verifyReceivedApkFile(applicationContext, tempFile)
            try { channelClient.close(channel) } catch (_: Exception) {}

            when (result) {
                is WearReceiveResult.Ready -> {
                    val statusPayload = if (result.canInstall) {
                        "READY:${result.versionName}"
                    } else {
                        "NEEDS_PERMISSION:${result.versionName}"
                    }
                    messageClient.sendMessage(
                        sourceNodeId,
                        WearApkInstaller.PATH_OTA_STATUS,
                        statusPayload.toByteArray(Charsets.UTF_8)
                    )
                    try {
                        val promptIntent = Intent(applicationContext, WearUpdatePromptActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            putExtra(WearUpdatePromptActivity.EXTRA_VERSION_NAME, result.versionName)
                        }
                        applicationContext.startActivity(promptIntent)
                    } catch (e: Exception) {
                        Log.i(TAG, "Prompt de actualizacion disponible en notificacion y pantalla principal del reloj: ${e.message}")
                    }
                }
                is WearReceiveResult.Error -> {
                    Log.e(TAG, "Fallo verificando APK OTA en Wear: ${result.code} - ${result.message}")
                    messageClient.sendMessage(
                        sourceNodeId,
                        WearApkInstaller.PATH_OTA_STATUS,
                        "ERROR:${result.message}".toByteArray(Charsets.UTF_8)
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error en verificacion OTA Wear: ${e.message}", e)
            try { tempFile.delete() } catch (_: Exception) {}
            try { channelClient.close(channel) } catch (_: Exception) {}
            messageClient.sendMessage(
                sourceNodeId,
                WearApkInstaller.PATH_OTA_STATUS,
                "ERROR:${e.message ?: "Error verificando APK"}".toByteArray(Charsets.UTF_8)
            )
        } finally {
            try {
                if (wakeLock?.isHeld == true) wakeLock.release()
            } catch (_: Exception) {}
        }
    }

    private suspend fun handleDirectHttpsUpdateTrigger(sourceNodeId: String, rawJson: String) {
        val messageClient = Wearable.getMessageClient(applicationContext)
        val powerManager = applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = try {
            powerManager?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "OpenGluco:WearOtaDirectHttps")?.apply {
                acquire(180_000L)
            }
        } catch (_: Exception) {
            null
        }

        try {
            val payload = JSONObject(rawJson)
            val versionName = payload.optString("versionName", "").trim()
            val apkUrl = payload.optString("apkDownloadUrl", "").trim()
            val expectedSha256 = payload.optString("sha256", "").trim()

            var lastSentPct = -15
            val result = WearApkInstaller.downloadAndVerifyDirectApk(
                context = applicationContext,
                versionName = versionName,
                apkUrl = apkUrl,
                expectedSha256 = expectedSha256,
                onProgress = { pct ->
                    if (pct >= lastSentPct + 15 || pct == 100) {
                        lastSentPct = pct
                        messageClient.sendMessage(
                            sourceNodeId,
                            WearApkInstaller.PATH_OTA_STATUS,
                            "PROGRESS:$pct".toByteArray(Charsets.UTF_8)
                        )
                    }
                }
            )

            when (result) {
                is WearReceiveResult.Ready -> {
                    val statusPayload = if (result.canInstall) {
                        "READY:${result.versionName}"
                    } else {
                        "NEEDS_PERMISSION:${result.versionName}"
                    }
                    messageClient.sendMessage(
                        sourceNodeId,
                        WearApkInstaller.PATH_OTA_STATUS,
                        statusPayload.toByteArray(Charsets.UTF_8)
                    )
                    try {
                        val promptIntent = Intent(applicationContext, WearUpdatePromptActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            putExtra(WearUpdatePromptActivity.EXTRA_MODE, WearUpdatePromptActivity.MODE_INSTALL_READY)
                            putExtra(WearUpdatePromptActivity.EXTRA_VERSION_NAME, result.versionName)
                        }
                        applicationContext.startActivity(promptIntent)
                    } catch (e: Exception) {
                        Log.i(TAG, "Prompt de actualizacion disponible en notificacion y pantalla principal del reloj: ${e.message}")
                    }
                }
                is WearReceiveResult.Error -> {
                    Log.e(TAG, "Fallo en descarga directa HTTPS en Wear: ${result.code} - ${result.message}")
                    messageClient.sendMessage(
                        sourceNodeId,
                        WearApkInstaller.PATH_OTA_STATUS,
                        "ERROR:${result.message}".toByteArray(Charsets.UTF_8)
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error procesando disparo OTA directo en Wear: ${e.message}", e)
            messageClient.sendMessage(
                sourceNodeId,
                WearApkInstaller.PATH_OTA_STATUS,
                "ERROR:${e.message ?: "Error al descargar en el reloj"}".toByteArray(Charsets.UTF_8)
            )
        } finally {
            try {
                if (wakeLock?.isHeld == true) wakeLock.release()
            } catch (_: Exception) {}
        }
    }

    companion object {
        private const val TAG = "WearAuthMessage"
    }
}
