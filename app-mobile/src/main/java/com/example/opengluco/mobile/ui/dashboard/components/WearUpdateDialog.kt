package com.example.opengluco.mobile.ui.dashboard.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.opengluco.core.model.AppReleaseInfo
import com.example.opengluco.mobile.ui.components.ClinicalActionButtonRow
import com.example.opengluco.mobile.ui.theme.ClinicalTheme
import com.example.opengluco.mobile.updater.ConnectedWatchNode
import com.example.opengluco.mobile.updater.WearApkUpdateSender
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class WatchOtaStatus(
    val versionName: String,
    val versionCode: Long,
    val canInstall: Boolean,
    val supportsDirectHttps: Boolean = false
)

@Composable
fun WearUpdateDialog(
    onDismiss: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(true) }
    var isTransferring by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var stageMessage by remember { mutableStateOf("Comprobando reloj conectado y última versión...") }
    var watchNodes by remember { mutableStateOf<List<ConnectedWatchNode>>(emptyList()) }
    var releaseInfo by remember { mutableStateOf<AppReleaseInfo?>(null) }
    var watchOtaStatus by remember { mutableStateOf<WatchOtaStatus?>(null) }
    var pingFinished by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var watchFeedback by remember { mutableStateOf<String?>(null) }
    var watchNeedsPermission by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val messageClient = Wearable.getMessageClient(context)
        val listener = MessageClient.OnMessageReceivedListener { event ->
            if (event.path == WearApkUpdateSender.PATH_OTA_STATUS) {
                val payload = String(event.data, Charsets.UTF_8)
                when {
                    payload.startsWith("PONG:") -> {
                        val parts = payload.removePrefix("PONG:").split(":")
                        if (parts.size >= 3) {
                            val ver = parts[0]
                            val code = parts[1].toLongOrNull() ?: 0L
                            val canInstall = parts[2].equals("true", ignoreCase = true)
                            val supportsDirectHttps = parts.getOrNull(3).equals("DIRECT_HTTPS", ignoreCase = true)
                            watchOtaStatus = WatchOtaStatus(ver, code, canInstall, supportsDirectHttps)
                            watchNeedsPermission = !canInstall
                            pingFinished = true
                        }
                    }
                    payload.startsWith("READY:") -> {
                        val ver = payload.substringAfter("READY:")
                        watchNeedsPermission = false
                        errorMessage = null
                        watchFeedback = "OpenGluco v$ver verificado en el reloj. Pulsa Actualizar en el reloj (o abre OpenGluco Wear)."
                    }
                    payload.startsWith("NEEDS_PERMISSION:") -> {
                        val ver = payload.substringAfter("NEEDS_PERMISSION:")
                        watchNeedsPermission = true
                        errorMessage = null
                        watchFeedback = "APK v$ver recibido en el reloj, pero Wear OS requiere conceder el permiso de instalación una sola vez por ADB."
                    }
                    payload.startsWith("INSTALLED:") -> {
                        val ver = payload.substringAfter("INSTALLED:")
                        watchNeedsPermission = false
                        errorMessage = null
                        watchFeedback = "OpenGluco v$ver instalado correctamente en el reloj."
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

    LaunchedEffect(Unit) {
        val nodes = WearApkUpdateSender.getConnectedWatchNodes(context)
        watchNodes = nodes
        val targetNode = nodes.firstOrNull()
        if (targetNode != null) {
            scope.launch {
                WearApkUpdateSender.pingWatchNode(context, targetNode.id)
                delay(1800L)
                if (watchOtaStatus == null) {
                    WearApkUpdateSender.pingWatchNode(context, targetNode.id)
                    delay(2200L)
                }
                pingFinished = true
            }
        } else {
            pingFinished = true
        }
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

    val dismissInteraction = remember { MutableInteractionSource() }
    val sheetInteraction = remember { MutableInteractionSource() }

    Dialog(
        onDismissRequest = { if (!isTransferring) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isTransferring,
            dismissOnClickOutside = !isTransferring,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (colors.isDark) 0.74f else 0.44f))
                .clickable(
                    interactionSource = dismissInteraction,
                    indication = null,
                    onClick = { if (!isTransferring) onDismiss() }
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = responsive.dialogMaxWidth)
                    .fillMaxWidth()
                    .heightIn(max = responsive.sheetMaxHeight)
                    .clickable(
                        interactionSource = sheetInteraction,
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = colors.background,
                border = BorderStroke(1.dp, colors.hairlineDivider)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        val centerAlpha = if (colors.isDark) 0.20f else 0.13f
                        val midAlpha = if (colors.isDark) 0.06f else 0.04f
                        val brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to colors.mint.copy(alpha = centerAlpha),
                                0.50f to colors.mint.copy(alpha = midAlpha),
                                1.0f to Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, 0f),
                            radius = size.width * 0.85f
                        )
                        drawRect(brush = brush)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.hairlineDivider)
                        )

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(colors.mint.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Watch,
                                contentDescription = "Reloj Wear OS",
                                tint = colors.mint,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Actualizar reloj (Wear OS)",
                                fontSize = 19.sp,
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
                        }

                        if (isLoading) {
                            CircularProgressIndicator(
                                color = colors.mint,
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(28.dp),
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = stageMessage,
                                fontSize = 12.sp,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                        } else {
                            val info = releaseInfo
                            val targetNode = watchNodes.firstOrNull()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.surfaceSubtle)
                                    .border(1.dp, colors.hairlineDivider, RoundedCornerShape(16.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "RELOJ DETECTADO",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = colors.textMuted
                                )
                                Text(
                                    text = targetNode?.displayName ?: "Sin reloj Wear OS conectado",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (targetNode != null) colors.textPrimary else colors.highAmber
                                )
                                if (targetNode == null) {
                                    Text(
                                        text = "Asegúrate de tener el reloj vinculado por Bluetooth o en la misma red Wi-Fi.",
                                        fontSize = 11.5.sp,
                                        color = colors.textSecondary,
                                        lineHeight = 15.sp
                                    )
                                } else {
                                    val status = watchOtaStatus
                                    when {
                                        status != null -> {
                                            val permText = if (status.canInstall) "OTA listo" else "Falta permiso ADB"
                                            val modeTag = if (status.supportsDirectHttps) " · HTTPS directo" else ""
                                            Text(
                                                text = "Instalado: v${status.versionName} · $permText$modeTag",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = if (status.canInstall) colors.mint else colors.highAmber
                                            )
                                        }
                                        !pingFinished -> {
                                            Text(
                                                text = "Comprobando versión instalada en el reloj...",
                                                fontSize = 11.5.sp,
                                                color = colors.textSecondary
                                            )
                                        }
                                        else -> {
                                            Text(
                                                text = "Sin respuesta OTA. Si el reloj tiene una versión anterior a v1.4.7, instálala una primera vez por ADB.",
                                                fontSize = 11.5.sp,
                                                color = colors.highAmber,
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }
                                }
                            }

                            if (watchFeedback != null || watchNeedsPermission) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            (if (watchNeedsPermission) colors.highAmber else colors.mint).copy(alpha = 0.13f)
                                        )
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = watchFeedback
                                            ?: "El reloj requiere conceder el permiso de instalación una sola vez por ADB:",
                                        fontSize = 11.5.sp,
                                        color = if (watchNeedsPermission) colors.highAmber else colors.mint,
                                        lineHeight = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (watchNeedsPermission) {
                                        Text(
                                            text = "adb shell appops set com.example.opengluco REQUEST_INSTALL_PACKAGES allow",
                                            fontSize = 10.sp,
                                            color = colors.textPrimary,
                                            lineHeight = 14.sp
                                        )
                                    }
                                }
                            }

                            if (errorMessage != null) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    fontSize = 12.sp,
                                    color = colors.urgentCrimson,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 16.sp
                                )
                            }

                            if (isTransferring) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { (progress / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = colors.mint,
                                        trackColor = colors.hairlineDivider
                                    )
                                    Text(
                                        text = "$stageMessage ($progress%)",
                                        fontSize = 11.5.sp,
                                        color = colors.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                val canSend = targetNode != null && info != null && info.apkDownloadUrl.isNotBlank()
                                val useDirectHttps = watchOtaStatus?.supportsDirectHttps == true
                                ClinicalActionButtonRow(
                                    secondaryText = "Cerrar",
                                    onSecondaryClick = onDismiss,
                                    primaryText = if (useDirectHttps) "Actualizar reloj" else "Enviar al reloj",
                                    primaryEnabled = canSend,
                                    primaryWeight = 1.35f,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 6.dp),
                                    onPrimaryClick = {
                                        if (targetNode == null || info == null) return@ClinicalActionButtonRow
                                        isTransferring = true
                                        errorMessage = null
                                        watchFeedback = null
                                        scope.launch {
                                            val sendRes = if (useDirectHttps) {
                                                val directRes = WearApkUpdateSender.triggerDirectWatchUpdate(
                                                    context = context,
                                                    releaseInfo = info,
                                                    targetNode = targetNode,
                                                    onStage = { stageMessage = it },
                                                    onProgress = { progress = it }
                                                )
                                                if (directRes.isSuccess) {
                                                    directRes
                                                } else {
                                                    stageMessage = "Descarga directa no disponible; usando envío por Bluetooth..."
                                                    WearApkUpdateSender.downloadAndSendToWatch(
                                                        context = context,
                                                        releaseInfo = info,
                                                        targetNode = targetNode,
                                                        onStage = { stageMessage = it },
                                                        onProgress = { progress = it }
                                                    )
                                                }
                                            } else {
                                                WearApkUpdateSender.downloadAndSendToWatch(
                                                    context = context,
                                                    releaseInfo = info,
                                                    targetNode = targetNode,
                                                    onStage = { stageMessage = it },
                                                    onProgress = { progress = it }
                                                )
                                            }
                                            isTransferring = false
                                            sendRes.fold(
                                                onSuccess = {
                                                    if (watchFeedback == null) {
                                                        watchFeedback = "APK listo en ${targetNode.displayName}. Revisa la notificación o abre OpenGluco en el reloj para pulsar Actualizar."
                                                    }
                                                },
                                                onFailure = { err ->
                                                    errorMessage = err.message ?: "No se pudo transferir la actualización al reloj."
                                                }
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
