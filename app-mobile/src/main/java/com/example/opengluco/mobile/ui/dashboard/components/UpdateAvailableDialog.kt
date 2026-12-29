package com.example.opengluco.mobile.ui.dashboard.components

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.opengluco.core.model.AppReleaseInfo
import com.example.opengluco.mobile.ui.theme.ClinicalTheme
import com.example.opengluco.mobile.updater.AppUpdateInstaller
import com.example.opengluco.mobile.updater.InstallOutcome
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun UpdateAvailableDialog(
    releaseInfo: AppReleaseInfo,
    onDismiss: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var pendingApkFile by remember { mutableStateOf<File?>(null) }
    var waitingPermission by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    fun handleInstall(apkFile: File) {
        when (val outcome = AppUpdateInstaller.installApk(context, apkFile, releaseInfo.apkSha256)) {
            is InstallOutcome.Launched -> {
                waitingPermission = false
                onDismiss()
            }
            is InstallOutcome.NeedsInstallPermission -> {
                pendingApkFile = apkFile
                waitingPermission = true
                errorMessage = "Concede el permiso para instalar aplicaciones y vuelve a OpenGluco."
            }
            is InstallOutcome.InvalidPackage -> {
                pendingApkFile = null
                errorMessage = "El paquete APK descargado no es válido."
            }
            is InstallOutcome.SignatureMismatch -> {
                pendingApkFile = null
                errorMessage = "La firma del APK no coincide con la versión instalada. Si actualizas desde una build previa de desarrollo, desinstala primero la versión anterior."
            }
            is InstallOutcome.ChecksumMismatch -> {
                pendingApkFile = null
                errorMessage = "Error de integridad SHA-256 en el paquete descargado."
            }
            is InstallOutcome.LaunchError -> {
                errorMessage = outcome.message
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && waitingPermission) {
                val cached = pendingApkFile
                if (cached != null && cached.exists() && AppUpdateInstaller.canRequestInstalls(context)) {
                    waitingPermission = false
                    handleInstall(cached)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val dismissInteraction = remember { MutableInteractionSource() }
    val sheetInteraction = remember { MutableInteractionSource() }

    Dialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isDownloading,
            dismissOnClickOutside = !isDownloading,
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
                    onClick = { if (!isDownloading) onDismiss() }
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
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
                        val centerAlpha = if (colors.isDark) 0.22f else 0.13f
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
                                .background(colors.mint.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = "Actualización",
                                tint = colors.mint,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Actualización de software",
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Versión ${releaseInfo.versionName}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = colors.mint
                            )
                        }

                        // Notas de la version
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 100.dp, max = 180.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surfaceSubtle)
                                .border(1.dp, colors.hairlineDivider, RoundedCornerShape(16.dp))
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = releaseInfo.releaseTitle,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = colors.textPrimary
                            )
                            Text(
                                text = releaseInfo.releaseNotes,
                                fontSize = 12.sp,
                                color = colors.textSecondary,
                                lineHeight = 17.sp
                            )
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

                        if (isDownloading) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { (downloadProgress / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = colors.mint,
                                    trackColor = colors.hairlineDivider
                                )
                                Text(
                                    text = "Descargando actualización: $downloadProgress%",
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(colors.surfaceSubtle)
                                        .border(1.dp, colors.hairlineDivider, RoundedCornerShape(50))
                                        .clickable(onClick = onDismiss),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Posponer", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
                                }

                                Button(
                                    onClick = {
                                        val cached = pendingApkFile
                                        if (cached != null && cached.exists()) {
                                            handleInstall(cached)
                                            return@Button
                                        }
                                        if (releaseInfo.apkDownloadUrl.isNotBlank()) {
                                            if (!AppUpdateInstaller.canRequestInstalls(context)) {
                                                AppUpdateInstaller.openInstallPermissionSettings(context)
                                                errorMessage = "Concede primero el permiso para instalar actualizaciones."
                                                return@Button
                                            }
                                            isDownloading = true
                                            errorMessage = null
                                            scope.launch {
                                                val result = AppUpdateInstaller.downloadApk(
                                                    context = context,
                                                    apkUrl = releaseInfo.apkDownloadUrl,
                                                    expectedSha256 = releaseInfo.apkSha256,
                                                    onProgress = { p -> downloadProgress = p }
                                                )
                                                isDownloading = false
                                                result.fold(
                                                    onSuccess = { apkFile -> handleInstall(apkFile) },
                                                    onFailure = { err -> errorMessage = "Error al descargar: ${err.message}" }
                                                )
                                            }
                                        } else if (releaseInfo.htmlUrl.startsWith("https://", ignoreCase = true)) {
                                            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(releaseInfo.htmlUrl)).apply {
                                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                            }
                                            context.startActivity(browserIntent)
                                            onDismiss()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.mint,
                                        contentColor = if (colors.isDark) Color.Black else Color.White
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Descargar",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Instalar", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
