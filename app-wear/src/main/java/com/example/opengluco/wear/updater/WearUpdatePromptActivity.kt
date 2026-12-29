package com.example.opengluco.wear.updater

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import com.example.opengluco.wear.ui.theme.ClinicalBackground
import com.example.opengluco.wear.ui.theme.ClinicalHighAmber
import com.example.opengluco.wear.ui.theme.ClinicalLowCoral
import com.example.opengluco.wear.ui.theme.ClinicalMint
import com.example.opengluco.wear.ui.theme.ClinicalPillSurface
import com.example.opengluco.wear.ui.theme.ClinicalTextPrimary
import com.example.opengluco.wear.ui.theme.ClinicalTextSecondary
import com.example.opengluco.wear.ui.theme.LibreWearTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WearUpdatePromptActivity : ComponentActivity() {

    private var versionState by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        versionState = intent.getStringExtra(EXTRA_VERSION_NAME)
            ?: WearApkInstaller.getReadyVersionName(applicationContext)

        setContent {
            LibreWearTheme {
                WearUpdatePromptScreen(
                    versionName = versionState,
                    onLaunchConfirmIntent = { confirmIntent ->
                        try {
                            startActivity(confirmIntent)
                            true
                        } catch (e: Exception) {
                            Log.e("WearUpdatePrompt", "No se pudo lanzar confirmacion del sistema: ${e.message}", e)
                            false
                        }
                    },
                    onClose = { finish() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        versionState = intent.getStringExtra(EXTRA_VERSION_NAME)
            ?: WearApkInstaller.getReadyVersionName(applicationContext)
    }

    companion object {
        const val EXTRA_VERSION_NAME = "extra_version_name"
    }
}

@Composable
private fun WearUpdatePromptScreen(
    versionName: String,
    onLaunchConfirmIntent: (Intent) -> Boolean,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScalingLazyListState()
    var canInstall by remember { mutableStateOf(WearApkInstaller.canRequestPackageInstalls(context)) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isInstalling by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        WearApkInstallResultReceiver.registerConfirmationHandler { confirmIntent ->
            onLaunchConfirmIntent(confirmIntent)
        }
        onDispose {
            WearApkInstallResultReceiver.unregisterConfirmationHandler()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ClinicalBackground)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to ClinicalMint.copy(alpha = 0.24f),
                    0.5f to ClinicalMint.copy(alpha = 0.08f),
                    0.85f to Color.Transparent
                ),
                center = Offset(size.width / 2f, size.height * 0.04f),
                radius = size.minDimension * 0.7f
            )
            drawRect(brush = brush)
        }

        TimeText { time() }

        ScalingLazyColumn(
            state = scrollState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item { Spacer(modifier = Modifier.height(18.dp)) }

            item {
                Text(
                    text = "Actualizacion",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ClinicalMint,
                    textAlign = TextAlign.Center
                )
            }

            item {
                Text(
                    text = "OpenGluco v$versionName",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ClinicalTextPrimary,
                    textAlign = TextAlign.Center
                )
            }

            if (!canInstall) {
                item {
                    Text(
                        text = "Concede permiso de instalacion una vez por ADB: appops set com.example.opengluco REQUEST_INSTALL_PACKAGES allow",
                        fontSize = 9.5.sp,
                        lineHeight = 13.sp,
                        color = ClinicalHighAmber,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                item {
                    Text(
                        text = "Firma oficial verificada. Pulsa Actualizar para instalar sin perder tu sesion.",
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        color = ClinicalTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (statusText != null) {
                item {
                    Text(
                        text = statusText.orEmpty(),
                        fontSize = 10.sp,
                        color = if (isInstalling) ClinicalMint else ClinicalLowCoral,
                        textAlign = TextAlign.Center
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 34.dp)
                            .clip(RoundedCornerShape(50))
                            .background(ClinicalPillSurface)
                            .clickable(enabled = !isInstalling, onClick = onClose)
                            .padding(horizontal = 6.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Posponer",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ClinicalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 34.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (isInstalling) ClinicalMint.copy(alpha = 0.55f) else ClinicalMint)
                            .clickable(enabled = !isInstalling) {
                                canInstall = WearApkInstaller.canRequestPackageInstalls(context)
                                if (!canInstall) {
                                    statusText = "Permiso aun no concedido en el reloj."
                                    return@clickable
                                }
                                isInstalling = true
                                statusText = "Preparando instalacion..."
                                scope.launch {
                                    val res = withContext(Dispatchers.IO) {
                                        val apk = WearApkInstaller.getIncomingApkFile(context)
                                        WearApkInstaller.commitPackageInstallerSession(context, apk)
                                    }
                                    when (res) {
                                        is WearInstallOutcome.SessionCommitted -> {
                                            statusText = "Confirmando con el sistema..."
                                            isInstalling = false
                                        }
                                        is WearInstallOutcome.NeedsInstallPermission -> {
                                            canInstall = false
                                            statusText = "Falta permiso de instalacion."
                                            isInstalling = false
                                        }
                                        is WearInstallOutcome.Error -> {
                                            statusText = res.message
                                            isInstalling = false
                                        }
                                    }
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when {
                                isInstalling -> "Instalando..."
                                canInstall -> "Actualizar"
                                else -> "Reintentar"
                            },
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(18.dp)) }
        }
    }
}
