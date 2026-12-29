package com.example.opengluco.wear.service

import android.content.Context
import android.content.Intent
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
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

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
                    val pongPayload = "PONG:$versionName:$versionCode:$canInstall"
                    Wearable.getMessageClient(applicationContext).sendMessage(
                        sourceNodeId,
                        WearApkInstaller.PATH_OTA_STATUS,
                        pongPayload.toByteArray(Charsets.UTF_8)
                    )
                } catch (e: Exception) {
                    Log.w(TAG, "Error respondiendo ping OTA Wear: ${e.message}")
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

        CoroutineScope(Dispatchers.IO).launch {
            val powerManager = applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
            val wakeLock = try {
                powerManager?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "OpenGluco:WearOtaReceive")?.apply {
                    acquire(360_000L)
                }
            } catch (_: Exception) {
                null
            }

            try {
                val inputStream = awaitTask(channelClient.getInputStream(channel))
                val result = inputStream.use { stream ->
                    WearApkInstaller.receiveAndVerifyApk(applicationContext, stream)
                }
                channelClient.close(channel)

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
                        Log.e(TAG, "Fallo recibiendo APK OTA en Wear: ${result.code} - ${result.message}")
                        val statusPayload = "ERROR:${result.message}"
                        messageClient.sendMessage(
                            sourceNodeId,
                            WearApkInstaller.PATH_OTA_STATUS,
                            statusPayload.toByteArray(Charsets.UTF_8)
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error en canal OTA Wear: ${e.message}", e)
                try { channelClient.close(channel) } catch (_: Exception) {}
                messageClient.sendMessage(
                    sourceNodeId,
                    WearApkInstaller.PATH_OTA_STATUS,
                    "ERROR:${e.message ?: "Fallo de canal"}".toByteArray(Charsets.UTF_8)
                )
            } finally {
                try {
                    if (wakeLock?.isHeld == true) wakeLock.release()
                } catch (_: Exception) {}
            }
        }
    }

    private suspend fun <T> awaitTask(task: com.google.android.gms.tasks.Task<T>): T {
        return suspendCancellableCoroutine { cont ->
            task.addOnSuccessListener { result ->
                if (cont.isActive) cont.resume(result)
            }.addOnFailureListener { e ->
                if (cont.isActive) cont.resumeWithException(e)
            }
        }
    }

    companion object {
        private const val TAG = "WearAuthMessage"
    }
}
