package com.example.opengluco.mobile.ui.dashboard.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.opengluco.core.model.AppReleaseInfo
import com.example.opengluco.mobile.ui.theme.ClinicalTheme
import com.example.opengluco.mobile.updater.ConnectedWatchNode
import com.example.opengluco.mobile.updater.WearApkUpdateSender
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.launch

@Composable
fun WearUpdateDialog(
    onDismiss: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(true) }
    var isTransferring by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var stageMessage by remember { mutableStateOf("Comprobando reloj conectado y última versión...") }
    var watchNodes by remember { mutableStateOf<List<ConnectedWatchNode>>(emptyList()) }
    var releaseInfo by remember { mutableStateOf<AppReleaseInfo?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var watchFeedback by remember { mutableStateOf<String?>(null) }
    var watchNeedsPermission by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val nodes = WearApkUpdateSender.getConnectedWatchNodes(context)
        watchNodes = nodes
        val res = WearApkUpdateSender.fetchLatestWearRelease()
        res.fold(
            onSuccess = { info ->
                releaseInfo = info
                if (info.apkDownloadUrl.isBlank()) {
                    errorMessage = "No se encontró un APK de Wear OS en la última release de GitHub."
                }
            },
            onFailure = { err ->
                errorMessage = "No se pudo consultar GitHub: ${err.message}"
            }
        )
        isLoading = false
    }

    DisposableEffect(Unit) {
        val messageClient = Wearable.getMessageClient(context)
        val listener = MessageClient.OnMessageReceivedListener { event ->
            if (event.path == WearApkUpdateSender.PATH_OTA_STATUS) {
                val payload = String(event.data, Charsets.UTF_8)
                when {
                    payload.startsWith("READY:") -> {
                        val ver = payload.substringAfter("READY:")
                        watchNeedsPermission = false
                        errorMessage = null
                        watchFeedback = "OpenGluco v$ver verificado en el reloj. Pulsa Actualizar en la pantalla del reloj."
                    }
                    payload.startsWith("NEEDS_PERMISSION:") -> {
                        val ver = payload.substringAfter("NEEDS_PERMISSION:")
                        watchNeedsPermission = true
                        errorMessage = null
                        watchFeedback = "APK v$ver recibido en el reloj, pero Wear OS requiere conceder el permiso de instalación una sola vez por ADB."
                    }
                    payload.startsWith("ERROR:") -> {
                        errorMessage = payload.substringAfter("ERROR:")
                    }
                }
            }
        }
        messageClient.addListener(listener)
        onDispose { messageClient.removeListener(listener) }
    }

    Dialog(
        onDismissRequest = { if (!isTransferring) onDismiss() },
        properties = DialogProperties(dismissOnBackPress = !isTransferring, dismissOnClickOutside = !isTransferring)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceSubtle),
            border = BorderStroke(1.dp, colors.hairlineDivider),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.mint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Watch,
                        contentDescription = "Reloj Wear OS",
                        tint = colors.mint,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Actualizar Reloj (Wear OS)",
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                val info = releaseInfo
                if (info != null && info.versionName.isNotBlank()) {
                    Text(
                        text = "Última release disponible: v${info.versionName}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.mint
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isLoading) {
                    CircularProgressIndicator(
                        color = colors.mint,
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stageMessage,
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                } else {
                    val targetNode = watchNodes.firstOrNull()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceElevated)
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Reloj detectado",
                                fontSize = 11.sp,
                                color = colors.textMuted
                            )
                            Text(
                                text = targetNode?.displayName ?: "Sin reloj Wear OS conectado",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (targetNode != null) colors.textPrimary else colors.highAmber
                            )
                            if (targetNode == null) {
                                Text(
                                    text = "Asegúrate de tener el reloj vinculado por Bluetooth o en la misma red Wi-Fi.",
                                    fontSize = 11.sp,
                                    color = colors.textSecondary,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }

                    if (watchFeedback != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    (if (watchNeedsPermission) colors.highAmber else colors.mint).copy(alpha = 0.14f)
                                )
                                .padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = watchFeedback.orEmpty(),
                                    fontSize = 11.5.sp,
                                    color = if (watchNeedsPermission) colors.highAmber else colors.mint,
                                    lineHeight = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (watchNeedsPermission) {
                                    Text(
                                        text = "adb shell appops set com.example.opengluco REQUEST_INSTALL_PACKAGES allow",
                                        fontSize = 10.5.sp,
                                        color = colors.textPrimary,
                                        lineHeight = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage.orEmpty(),
                            fontSize = 11.5.sp,
                            color = colors.urgentCrimson,
                            textAlign = TextAlign.Center,
                            lineHeight = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (isTransferring) {
                        LinearProgressIndicator(
                            progress = { (progress / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = colors.mint,
                            trackColor = colors.hairlineDivider
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$stageMessage ($progress%)",
                            fontSize = 11.5.sp,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colors.hairlineDivider),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textSecondary)
                            ) {
                                Text("Cerrar", fontSize = 12.5.sp)
                            }

                            val canSend = targetNode != null && info != null && info.apkDownloadUrl.isNotBlank()
                            Button(
                                onClick = {
                                    if (targetNode == null || info == null) return@Button
                                    isTransferring = true
                                    errorMessage = null
                                    watchFeedback = null
                                    watchNeedsPermission = false
                                    scope.launch {
                                        val sendRes = WearApkUpdateSender.downloadAndSendToWatch(
                                            context = context,
                                            releaseInfo = info,
                                            targetNode = targetNode,
                                            onStage = { stageMessage = it },
                                            onProgress = { progress = it }
                                        )
                                        isTransferring = false
                                        sendRes.fold(
                                            onSuccess = {
                                                if (watchFeedback == null) {
                                                    watchFeedback = "APK enviado a ${targetNode.displayName}. Revisa la notificación en el reloj para pulsar Actualizar."
                                                }
                                            },
                                            onFailure = { err ->
                                                errorMessage = err.message ?: "No se pudo transferir la actualización al reloj."
                                            }
                                        )
                                    }
                                },
                                enabled = canSend,
                                modifier = Modifier.weight(1.2f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.mint,
                                    contentColor = if (colors.isDark) Color.Black else Color.White
                                )
                            ) {
                                Text("Enviar al Reloj", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
