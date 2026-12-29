package com.example.opengluco.wear.updater

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import com.example.opengluco.core.model.AppReleaseInfo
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

    private var modeState by mutableStateOf(MODE_INSTALL_READY)
    private var versionState by mutableStateOf("")
    private var directUrlState by mutableStateOf("")
    private var directShaState by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        applyIntent(intent)

        setContent {
            LibreWearTheme {
                WearUpdatePromptScreen(
                    mode = modeState,
                    initialVersionName = versionState,
                    directDownloadUrl = directUrlState,
                    directExpectedSha256 = directShaState,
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
        applyIntent(intent)
    }

    private fun applyIntent(intent: Intent?) {
        modeState = intent?.getStringExtra(EXTRA_MODE) ?: MODE_INSTALL_READY
        versionState = intent?.getStringExtra(EXTRA_VERSION_NAME)
            ?: WearApkInstaller.getReadyVersionName(applicationContext)
        directUrlState = intent?.getStringExtra(EXTRA_DOWNLOAD_URL).orEmpty()
        directShaState = intent?.getStringExtra(EXTRA_EXPECTED_SHA256).orEmpty()
    }

    companion object {
        const val EXTRA_MODE = "extra_mode"
        const val EXTRA_VERSION_NAME = "extra_version_name"
        const val EXTRA_DOWNLOAD_URL = "extra_download_url"
        const val EXTRA_EXPECTED_SHA256 = "extra_expected_sha256"

        const val MODE_INSTALL_READY = "install_ready"
        const val MODE_CHECK_AND_UPDATE = "check_and_update"
        const val MODE_DIRECT_DOWNLOAD = "direct_download"
    }
}

private enum class WatchUpdateUiStage {
    CHECKING,
    UP_TO_DATE,
    AVAILABLE,
    DOWNLOADING,
    READY_TO_INSTALL,
    INSTALLING,
    ERROR
}

@Composable
private fun WearUpdatePromptScreen(
    mode: String,
    initialVersionName: String,
    directDownloadUrl: String,
    directExpectedSha256: String,
    onLaunchConfirmIntent: (Intent) -> Boolean,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScalingLazyListState()
    val currentInstalledVersion = remember { WearApkInstaller.getCurrentVersionName(context) }

    var canInstall by remember { mutableStateOf(WearApkInstaller.canRequestPackageInstalls(context)) }
    var stage by remember(mode) {
        mutableStateOf(
            when (mode) {
                WearUpdatePromptActivity.MODE_CHECK_AND_UPDATE -> WatchUpdateUiStage.CHECKING
                WearUpdatePromptActivity.MODE_DIRECT_DOWNLOAD -> WatchUpdateUiStage.DOWNLOADING
                else -> WatchUpdateUiStage.READY_TO_INSTALL
            }
        )
    }
    var targetVersion by remember(mode, initialVersionName) { mutableStateOf(initialVersionName) }
    var remoteRelease by remember { mutableStateOf<AppReleaseInfo?>(null) }
    var downloadProgress by remember { mutableIntStateOf(0) }
    var statusText by remember { mutableStateOf<String?>(null) }

    fun launchInstallerSession() {
        canInstall = WearApkInstaller.canRequestPackageInstalls(context)
        if (!canInstall) {
            stage = WatchUpdateUiStage.READY_TO_INSTALL
            statusText = "Permiso aun no concedido en el reloj."
            return
        }
        stage = WatchUpdateUiStage.INSTALLING
        statusText = "Preparando instalacion..."
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                val apk = WearApkInstaller.getIncomingApkFile(context)
                WearApkInstaller.commitPackageInstallerSession(context, apk)
            }
            when (res) {
                is WearInstallOutcome.SessionCommitted -> {
                    statusText = "Confirmando con el sistema..."
                    stage = WatchUpdateUiStage.READY_TO_INSTALL
                }
                is WearInstallOutcome.NeedsInstallPermission -> {
                    canInstall = false
                    statusText = "Falta permiso de instalacion."
                    stage = WatchUpdateUiStage.READY_TO_INSTALL
                }
                is WearInstallOutcome.Error -> {
                    statusText = res.message
                    stage = WatchUpdateUiStage.ERROR
                }
            }
        }
    }

    fun startDirectDownload(ver: String, url: String, sha256: String, autoInstallAfterVerify: Boolean) {
        stage = WatchUpdateUiStage.DOWNLOADING
        downloadProgress = 0
        statusText = "Descargando v$ver por HTTPS..."
        scope.launch {
            val res = WearApkInstaller.downloadAndVerifyDirectApk(
                context = context,
                versionName = ver,
                apkUrl = url,
                expectedSha256 = sha256,
                onProgress = { pct -> downloadProgress = pct }
            )
            when (res) {
                is WearReceiveResult.Ready -> {
                    targetVersion = res.versionName
                    canInstall = res.canInstall
                    statusText = null
                    stage = WatchUpdateUiStage.READY_TO_INSTALL
                    if (autoInstallAfterVerify && res.canInstall) {
                        launchInstallerSession()
                    }
                }
                is WearReceiveResult.Error -> {
                    statusText = res.message
                    stage = WatchUpdateUiStage.ERROR
                }
            }
        }
    }

    fun checkGitHubForUpdate() {
        stage = WatchUpdateUiStage.CHECKING
        statusText = "Comprobando GitHub..."
        scope.launch {
            val pending = withContext(Dispatchers.IO) { WearApkInstaller.getPendingUpdateVersion(context) }
            val res = WearApkInstaller.checkLatestWatchRelease(context)
            res.fold(
                onSuccess = { info ->
                    remoteRelease = info
                    if (info.isUpdateAvailable && info.apkDownloadUrl.isNotBlank()) {
                        targetVersion = info.versionName
                        statusText = null
                        if (pending != null && pending == info.versionName) {
                            stage = WatchUpdateUiStage.READY_TO_INSTALL
                        } else {
                            stage = WatchUpdateUiStage.AVAILABLE
                        }
                    } else if (pending != null) {
                        targetVersion = pending
                        statusText = null
                        stage = WatchUpdateUiStage.READY_TO_INSTALL
                    } else {
                        targetVersion = currentInstalledVersion
                        statusText = null
                        stage = WatchUpdateUiStage.UP_TO_DATE
                    }
                },
                onFailure = { err ->
                    if (pending != null) {
                        targetVersion = pending
                        statusText = "Sin red, pero hay v$pending lista en cache."
                        stage = WatchUpdateUiStage.READY_TO_INSTALL
                    } else {
                        statusText = err.message ?: "No se pudo conectar con GitHub."
                        stage = WatchUpdateUiStage.ERROR
                    }
                }
            )
        }
    }

    DisposableEffect(Unit) {
        WearApkInstallResultReceiver.registerConfirmationHandler { confirmIntent ->
            onLaunchConfirmIntent(confirmIntent)
        }
        onDispose {
            WearApkInstallResultReceiver.unregisterConfirmationHandler()
        }
    }

    LaunchedEffect(mode, directDownloadUrl) {
        when (mode) {
            WearUpdatePromptActivity.MODE_CHECK_AND_UPDATE -> checkGitHubForUpdate()
            WearUpdatePromptActivity.MODE_DIRECT_DOWNLOAD -> {
                if (directDownloadUrl.isNotBlank()) {
                    startDirectDownload(
                        ver = initialVersionName,
                        url = directDownloadUrl,
                        sha256 = directExpectedSha256,
                        autoInstallAfterVerify = false
                    )
                } else {
                    checkGitHubForUpdate()
                }
            }
            else -> {
                stage = WatchUpdateUiStage.READY_TO_INSTALL
            }
        }
    }

    val isBusy = stage == WatchUpdateUiStage.CHECKING ||
        stage == WatchUpdateUiStage.DOWNLOADING ||
        stage == WatchUpdateUiStage.INSTALLING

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
                val subtitle = when (stage) {
                    WatchUpdateUiStage.CHECKING -> "Actual: v$currentInstalledVersion"
                    WatchUpdateUiStage.UP_TO_DATE -> "OpenGluco v$currentInstalledVersion"
                    else -> "OpenGluco v$targetVersion"
                }
                Text(
                    text = subtitle,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ClinicalTextPrimary,
                    textAlign = TextAlign.Center
                )
            }

            when (stage) {
                WatchUpdateUiStage.CHECKING -> {
                    item {
                        CircularProgressIndicator(
                            progress = { 0.72f },
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .size(24.dp)
                        )
                    }
                    item {
                        Text(
                            text = "Buscando nueva version en GitHub...",
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            color = ClinicalTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                WatchUpdateUiStage.UP_TO_DATE -> {
                    item {
                        Text(
                            text = "Tu reloj ya tiene la ultima version publicada.",
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            color = ClinicalMint,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                WatchUpdateUiStage.AVAILABLE -> {
                    item {
                        Text(
                            text = "Actual: v$currentInstalledVersion. Descarga directa por HTTPS sin perder tu sesion.",
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            color = ClinicalTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                WatchUpdateUiStage.DOWNLOADING -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.88f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(ClinicalPillSurface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((downloadProgress / 100f).coerceIn(0.04f, 1f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(ClinicalMint)
                            )
                        }
                    }
                    item {
                        Text(
                            text = "Descargando v$targetVersion ($downloadProgress%)",
                            fontSize = 10.sp,
                            color = ClinicalMint,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                WatchUpdateUiStage.READY_TO_INSTALL, WatchUpdateUiStage.INSTALLING -> {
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
                }
                WatchUpdateUiStage.ERROR -> {
                    item {
                        Text(
                            text = statusText ?: "No se pudo completar la actualizacion.",
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            color = ClinicalLowCoral,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (statusText != null && stage != WatchUpdateUiStage.ERROR && stage != WatchUpdateUiStage.DOWNLOADING && stage != WatchUpdateUiStage.CHECKING) {
                item {
                    Text(
                        text = statusText.orEmpty(),
                        fontSize = 10.sp,
                        color = if (stage == WatchUpdateUiStage.INSTALLING) ClinicalMint else ClinicalLowCoral,
                        textAlign = TextAlign.Center
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val showPrimary = stage == WatchUpdateUiStage.AVAILABLE ||
                        stage == WatchUpdateUiStage.READY_TO_INSTALL ||
                        stage == WatchUpdateUiStage.INSTALLING ||
                        stage == WatchUpdateUiStage.ERROR

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 34.dp)
                            .clip(RoundedCornerShape(50))
                            .background(ClinicalPillSurface)
                            .clickable(enabled = !isBusy, onClick = onClose)
                            .padding(horizontal = 6.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (showPrimary) "Posponer" else "Cerrar",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ClinicalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (showPrimary) {
                        val primaryLabel = when (stage) {
                            WatchUpdateUiStage.AVAILABLE -> "Descargar"
                            WatchUpdateUiStage.INSTALLING -> "Instalando..."
                            WatchUpdateUiStage.ERROR -> "Reintentar"
                            else -> if (canInstall) "Actualizar" else "Reintentar"
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 34.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (isBusy) ClinicalMint.copy(alpha = 0.55f) else ClinicalMint)
                                .clickable(enabled = !isBusy) {
                                    when (stage) {
                                        WatchUpdateUiStage.AVAILABLE -> {
                                            val info = remoteRelease
                                            if (info != null && info.apkDownloadUrl.isNotBlank()) {
                                                startDirectDownload(
                                                    ver = info.versionName,
                                                    url = info.apkDownloadUrl,
                                                    sha256 = info.apkSha256,
                                                    autoInstallAfterVerify = true
                                                )
                                            } else {
                                                checkGitHubForUpdate()
                                            }
                                        }
                                        WatchUpdateUiStage.ERROR -> {
                                            val info = remoteRelease
                                            if (info != null && info.isUpdateAvailable && info.apkDownloadUrl.isNotBlank()) {
                                                startDirectDownload(
                                                    ver = info.versionName,
                                                    url = info.apkDownloadUrl,
                                                    sha256 = info.apkSha256,
                                                    autoInstallAfterVerify = true
                                                )
                                            } else if (directDownloadUrl.isNotBlank()) {
                                                startDirectDownload(
                                                    ver = targetVersion,
                                                    url = directDownloadUrl,
                                                    sha256 = directExpectedSha256,
                                                    autoInstallAfterVerify = true
                                                )
                                            } else {
                                                checkGitHubForUpdate()
                                            }
                                        }
                                        else -> launchInstallerSession()
                                    }
                                }
                                .padding(horizontal = 6.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = primaryLabel,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(18.dp)) }
        }
    }
}
