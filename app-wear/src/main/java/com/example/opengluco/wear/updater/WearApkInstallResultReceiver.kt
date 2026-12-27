package com.example.opengluco.wear.updater

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.util.Log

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
                    confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    try {
                        context.startActivity(confirmIntent)
                    } catch (e: Exception) {
                        Log.e(TAG, "No se pudo abrir confirmacion de instalacion: ${e.message}", e)
                    }
                }
            }
            PackageInstaller.STATUS_SUCCESS -> {
                WearApkInstaller.getIncomingApkFile(context).delete()
                WearApkInstaller.postInstallResultNotification(
                    context = context,
                    title = "OpenGluco actualizado",
                    message = "La nueva version se ha instalado correctamente."
                )
            }
            PackageInstaller.STATUS_FAILURE_ABORTED -> {
                Log.i(TAG, "Instalacion cancelada por el usuario")
            }
            else -> {
                Log.e(TAG, "Fallo en PackageInstaller (status=$status): $message")
                WearApkInstaller.postInstallResultNotification(
                    context = context,
                    title = "Error de actualizacion",
                    message = message.ifBlank { "No se pudo completar la instalacion ($status)." }
                )
            }
        }
    }

    companion object {
        const val ACTION_INSTALL_RESULT = "com.example.opengluco.wear.ACTION_INSTALL_RESULT"
        private const val TAG = "WearInstallReceiver"
    }
}
