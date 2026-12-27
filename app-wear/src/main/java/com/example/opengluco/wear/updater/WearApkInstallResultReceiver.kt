package com.example.opengluco.wear.updater

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.util.Log
import com.google.android.gms.wearable.Wearable
import java.lang.ref.WeakReference

class WearApkInstallResultReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_INSTALL_RESULT) return
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()

        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirmIntent: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_INTENT)
                }
                if (confirmIntent != null) {
                    val handledByForeground = foregroundConfirmationHandler?.get()?.invoke(confirmIntent) == true
                    if (!handledByForeground) {
                        confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        val started = try {
                            context.startActivity(confirmIntent)
                            true
                        } catch (e: Exception) {
                            Log.w(TAG, "No se pudo abrir confirmacion directa desde BroadcastReceiver: ${e.message}")
                            false
                        }
                        if (!started) {
                            WearApkInstaller.postConfirmInstallNotification(context, confirmIntent)
                        }
                    }
                }
            }
            PackageInstaller.STATUS_SUCCESS -> {
                val installedVersion = WearApkInstaller.getReadyVersionName(context)
                WearApkInstaller.clearPendingUpdate(context)
                WearApkInstaller.postInstallResultNotification(
                    context = context,
                    title = "OpenGluco actualizado",
                    message = "OpenGluco v$installedVersion se ha instalado correctamente."
                )
                notifyPhoneInstallResult(context, "INSTALLED:$installedVersion")
            }
            PackageInstaller.STATUS_FAILURE_ABORTED -> {
                Log.i(TAG, "Instalacion cancelada por el usuario")
            }
            else -> {
                Log.e(TAG, "Fallo en PackageInstaller (status=$status): $message")
                val errMsg = message.ifBlank { "No se pudo completar la instalacion ($status)." }
                WearApkInstaller.postInstallResultNotification(
                    context = context,
                    title = "Error de actualizacion",
                    message = errMsg
                )
                notifyPhoneInstallResult(context, "ERROR:$errMsg")
            }
        }
    }

    private fun notifyPhoneInstallResult(context: Context, payload: String) {
        try {
            val nodeClient = Wearable.getNodeClient(context)
            val messageClient = Wearable.getMessageClient(context)
            nodeClient.connectedNodes.addOnSuccessListener { nodes ->
                for (node in nodes) {
                    messageClient.sendMessage(
                        node.id,
                        WearApkInstaller.PATH_OTA_STATUS,
                        payload.toByteArray(Charsets.UTF_8)
                    )
                }
            }
        } catch (_: Exception) {}
    }

    companion object {
        const val ACTION_INSTALL_RESULT = "com.example.opengluco.wear.ACTION_INSTALL_RESULT"
        private const val TAG = "WearInstallReceiver"

        @Volatile
        private var foregroundConfirmationHandler: WeakReference<(Intent) -> Boolean>? = null

        fun registerConfirmationHandler(handler: (Intent) -> Boolean) {
            foregroundConfirmationHandler = WeakReference(handler)
        }

        fun unregisterConfirmationHandler() {
            foregroundConfirmationHandler = null
        }
    }
}
