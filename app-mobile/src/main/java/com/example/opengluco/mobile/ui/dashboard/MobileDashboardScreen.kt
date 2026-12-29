package com.example.opengluco.mobile.ui.dashboard

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.IntOffset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Watch
import android.widget.Toast
import com.example.opengluco.core.data.AppUpdateRepository
import com.example.opengluco.core.model.AppReleaseInfo
import com.example.opengluco.mobile.ui.components.ClinicalActionButtonRow
import com.example.opengluco.mobile.ui.components.ClinicalPrimaryButton
import com.example.opengluco.mobile.ui.dashboard.components.UpdateAvailableDialog
import com.example.opengluco.mobile.ui.dashboard.components.WearUpdateDialog
import androidx.compose.runtime.DisposableEffect
import com.example.opengluco.core.model.QrPairingPayload
import com.example.opengluco.core.data.QrAuthHelper
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.WarningAmber
import com.example.opengluco.core.model.ClinicalErrorType
import com.example.opengluco.core.model.SensorLifecycleState
import com.example.opengluco.core.model.lifecycleState
import com.example.opengluco.core.model.withCustomDuration
import com.example.opengluco.core.data.NetworkException
import com.example.opengluco.core.data.AuthExpiredException
import com.example.opengluco.mobile.ui.qr.MobilePairingHelper
import com.example.opengluco.mobile.service.MobileAlarmSyncHelper
import com.example.opengluco.mobile.service.GlucoseMonitorForegroundService
import com.example.opengluco.mobile.ui.dashboard.components.ConfigurationDiagnosticsDialog
import com.example.opengluco.mobile.ui.dashboard.components.SystemDiagnosticsHelper
import com.example.opengluco.mobile.ui.dashboard.components.SystemDiagnosticsState
import com.example.opengluco.mobile.notification.MobileAlarmNotificationHelper
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Wearable
import com.example.opengluco.mobile.ui.dashboard.components.TargetRangeDialog
import com.example.opengluco.mobile.ui.dashboard.components.SensorDurationDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.graphics.SolidColor
import com.example.opengluco.core.data.AlarmRepository
import com.example.opengluco.core.data.ClinicalReportsCalculator
import com.example.opengluco.core.data.GlucoseUnit
import com.example.opengluco.core.data.HealthDataExporter
import com.example.opengluco.core.data.OpenGlucoRepository
import com.example.opengluco.core.data.UserPreferencesRepository
import com.example.opengluco.core.model.AlarmSeverity
import com.example.opengluco.core.model.AlarmType
import com.example.opengluco.core.model.ConnectionItem
import com.example.opengluco.core.model.GlucoseAlarm
import com.example.opengluco.core.model.GlucoseMeasurement
import com.example.opengluco.core.model.GlucoseEventMarker
import com.example.opengluco.core.model.GlucoseEventType
import com.example.opengluco.mobile.ui.dashboard.components.DetailModalType
import com.example.opengluco.mobile.ui.dashboard.components.LegalNoticeDialog
import com.example.opengluco.mobile.ui.dashboard.components.LegalNoticeType
import com.example.opengluco.mobile.ui.dashboard.components.MobileStatDetailModal
import com.example.opengluco.mobile.ui.dashboard.components.UnifiedSensorQualitySection
import com.example.opengluco.mobile.ui.dashboard.components.GlucoseEventDeleteDialog
import com.example.opengluco.mobile.ui.dashboard.components.GlucoseEventEditorDialog
import com.example.opengluco.mobile.ui.dashboard.components.GlucoseEventListDialog
import com.example.opengluco.mobile.ui.dashboard.components.GlucoseEventNotesMenuButton
import com.example.opengluco.mobile.ui.dashboard.components.PatientHeaderChip
import com.example.opengluco.mobile.ui.dashboard.components.PatientSelectorModal
import com.example.opengluco.mobile.ui.reports.ReportsHubScreen
import com.example.opengluco.mobile.ui.theme.ClinicalTheme
import com.example.opengluco.mobile.ui.theme.getClinicalStatusColor
import com.example.opengluco.mobile.ui.theme.getGlucoseValueColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.flowOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

enum class DashboardTimeframe(val label: String, val hours: Int) {
    H24("24h", 24),
    H12("12h", 12),
    H8("8h", 8),
    H6("6h", 6),
    H2("2h", 2),
    H1("1h", 1);

    fun next(): DashboardTimeframe {
        val list = entries
        val nextIdx = (ordinal + 1) % list.size
        return list[nextIdx]
    }
}

enum class MetricPeriod(val label: String, val days: Int) {
    DAY("Día", 1),
    WEEK("Semana", 7),
    MONTH("Mes", 30),
    THREE_MONTHS("3 Meses", 90)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileDashboardScreen(
    repository: OpenGlucoRepository,
    preferencesRepository: UserPreferencesRepository,
    onOpenQrScanner: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var patients by remember { mutableStateOf<List<ConnectionItem>>(emptyList()) }
    var selectedPatient by remember { mutableStateOf<ConnectionItem?>(null) }
    var history by remember { mutableStateOf<List<GlucoseMeasurement>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var activeModal by remember { mutableStateOf(DetailModalType.NONE) }
    var showPatientSelector by remember { mutableStateOf(false) }
    var selectedPeriod by remember { mutableStateOf(MetricPeriod.DAY) }
    var activeLegalNotice by remember { mutableStateOf(LegalNoticeType.NONE) }
    var showReportsScreen by remember { mutableStateOf(false) }
    var showAlarmsManagementDialog by remember { mutableStateOf(false) }
    var currentSensor by remember { mutableStateOf<com.example.opengluco.core.model.SensorInfo?>(preferencesRepository.getCachedSensorSync(null)) }
    var rawSensorState by remember { mutableStateOf<com.example.opengluco.core.model.SensorInfo?>(preferencesRepository.getCachedSensorSync(null)) }
    var selectedChartTimeframe by remember { mutableStateOf(DashboardTimeframe.H8) }
    var showTargetRangeDialog by remember { mutableStateOf(false) }
    var showSensorDurationDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var autoDiscoveredPairingPayload by remember { mutableStateOf<QrPairingPayload?>(null) }
    var autoPairingSuccess by remember { mutableStateOf(false) }
    var diagnosticsState by remember { mutableStateOf(SystemDiagnosticsHelper.checkDiagnostics(context)) }
    var showDiagnosticsDialog by remember { mutableStateOf(false) }
    val settings by preferencesRepository.userSettingsFlow.collectAsState(initial = null)
    val syncPatientId = selectedPatient?.patientId ?: settings?.selectedPatientId.orEmpty()
    val cachedSensorForPatient = remember(syncPatientId) {
        preferencesRepository.getCachedSensorSync(syncPatientId.ifBlank { null })
    }
    val cachedPatientName = remember(syncPatientId) {
        preferencesRepository.getCachedPatientNameSync(syncPatientId.ifBlank { null })
    }
    val periodReadings by remember(syncPatientId) {
        preferencesRepository.getHistoricalReadings(2, syncPatientId)
    }.collectAsState(initial = emptyList())
    val qualityReadings14d by remember(syncPatientId) {
        preferencesRepository.getHistoricalReadings(14, syncPatientId)
    }.collectAsState(initial = emptyList())
    val lastSuccessfulSyncMs by remember(syncPatientId) {
        if (syncPatientId.isBlank()) flowOf(0L) else preferencesRepository.lastSuccessfulSyncFlow(syncPatientId)
    }.collectAsState(initial = 0L)
    val eventMarkers by remember(syncPatientId) {
        preferencesRepository.getGlucoseEventMarkers(syncPatientId)
    }.collectAsState(initial = emptyList())
    val alarmRepo = remember { AlarmRepository(context) }
    val configuredAlarms by alarmRepo.alarmsFlow.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    var showSettingsScreen by remember { mutableStateOf(false) }

    val updateRepo = remember { AppUpdateRepository() }
    var availableReleaseInfo by remember { mutableStateOf<AppReleaseInfo?>(null) }
    var latestDetectedVersion by remember { mutableStateOf<String?>(null) }
    var isCheckingUpdates by remember { mutableStateOf(false) }
    var showWearUpdateDialog by remember { mutableStateOf(false) }

    fun checkAppUpdates(manual: Boolean) {
        if (isCheckingUpdates) return
        isCheckingUpdates = true
        scope.launch {
            val currentVersion = try {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
            } catch (_: Exception) { "1.0.0" }
            val res = updateRepo.checkLatestRelease(currentVersion, "Mobile")
            isCheckingUpdates = false
            res.fold(
                onSuccess = { info ->
                    if (info.isUpdateAvailable) {
                        latestDetectedVersion = info.versionName
                        availableReleaseInfo = info
                    } else {
                        latestDetectedVersion = null
                        if (manual) {
                            Toast.makeText(context, "OpenGluco está actualizado (v$currentVersion)", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onFailure = {
                    if (manual) {
                        Toast.makeText(context, "No se pudo conectar con GitHub", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }

    LaunchedEffect(Unit) {
        checkAppUpdates(manual = false)
    }

    // Detección automática en segundo plano de solicitudes de emparejamiento desde el reloj
    DisposableEffect(Unit) {
        val messageClient = Wearable.getMessageClient(context)
        val listener = MessageClient.OnMessageReceivedListener { messageEvent ->
            if (messageEvent.path == "/opengluco_pairing_request") {
                val rawJson = String(messageEvent.data, Charsets.UTF_8)
                val payload = QrAuthHelper.parsePairingPayload(rawJson)
                if (payload != null) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    autoDiscoveredPairingPayload = payload
                    autoPairingSuccess = false
                }
            }
        }
        messageClient.addListener(listener)
        onDispose {
            messageClient.removeListener(listener)
        }
    }

    fun evaluateAndNotify(patient: ConnectionItem?) {
        val em = patient?.effectiveMeasurement ?: return
        val value = em.numericValue
        if (value <= 0.0) return

        val arrow = em.trendSymbol
        val name = patient.fullName.ifBlank { "Paciente" }

        val customDuration = (settings?.sensorDurationDays ?: 15).takeIf { it > 0 }
        val activeSensor = (currentSensor ?: patient.sensor?.takeIf { it.isValid }).withCustomDuration(customDuration)
        val isSensorActive = activeSensor != null && (activeSensor.getRemainingDays() ?: 0) > 0 && activeSensor.isSensorActive != false
        val isStale = em.isStale() || !isSensorActive

        // 1. Actualizar la tarjeta persistente de estado en tiempo real en la barra de notificaciones
        MobileAlarmNotificationHelper.updateLiveGlucoseNotification(
            context = context,
            glucoseValueMgDl = if (isStale) 0.0 else value,
            trendArrow = if (isStale) "--" else arrow,
            patientName = name,
            isStale = isStale
        )

        // 2. Actualizar Widgets de escritorio
        com.example.opengluco.mobile.widget.GlucoseWidgetUpdater.updateAllWidgets(
            context = context,
            latestMeasurement = em,
            patientName = name,
            isSensorActive = isSensorActive
        )

        if (isStale) {
            // Inhibir alarmas acústicas/vibratorias si la medición es obsoleta o no hay sensor activo
            return
        }

        // 3. Evaluar alarmas configuradas
        scope.launch {
            val alarms = alarmRepo.getAllAlarms()
            val timestamps = alarmRepo.getLastFiredTimestamps()
            val result = com.example.opengluco.core.data.AlarmEvaluator.evaluate(
                currentValueMgDl = value,
                alarms = alarms,
                lastFiredTimestamps = timestamps
            )
            val triggered = result.triggeredAlarm
            if (triggered != null) {
                MobileAlarmNotificationHelper.triggerAlarm(
                    context = context,
                    alarm = triggered,
                    glucoseValueMgDl = value,
                    trendArrow = arrow
                )
                alarmRepo.recordAlarmFired(triggered.id)
            }
        }
    }

    var clinicalError by remember { mutableStateOf<ClinicalErrorType>(ClinicalErrorType.None) }

    fun loadPatientData(patient: ConnectionItem, silent: Boolean = false) {
        if (!silent && history.isEmpty()) {
            isLoading = true
        }
        scope.launch {
            selectedPatient = patient
            preferencesRepository.saveCachedPatientName(patient.patientId, patient.fullName)
            patient.effectiveSensor?.let { quickSensor ->
                preferencesRepository.saveCachedSensor(patient.patientId, quickSensor)
                if (rawSensorState == null) {
                    rawSensorState = quickSensor
                    currentSensor = quickSensor.withCustomDuration((settings?.sensorDurationDays ?: 15).takeIf { it > 0 })
                }
            }
            preferencesRepository.setSelectedPatient(patient.patientId)
            evaluateAndNotify(patient)
            val graphRes = repository.getPatientGraph(patient.patientId)
            graphRes.fold(
                onSuccess = { graphDataObj ->
                    val graphData = graphDataObj.graphData
                    history = graphData
                    val resolved = graphDataObj.resolvedSensor
                    rawSensorState = resolved
                    preferencesRepository.saveCachedSensor(patient.patientId, resolved)
                    val customDuration = (settings?.sensorDurationDays ?: 15).takeIf { it > 0 }
                    val effectiveSensor = resolved.withCustomDuration(customDuration)
                    currentSensor = effectiveSensor

                    // Actualizar alerta clínica en función del ciclo de vida del sensor
                    val sensorState = effectiveSensor.lifecycleState()
                    when (sensorState) {
                        is SensorLifecycleState.NoSensor -> {
                            clinicalError = ClinicalErrorType.NoSensor()
                        }
                        is SensorLifecycleState.Expired -> {
                            clinicalError = ClinicalErrorType.SensorExpired()
                        }
                        is SensorLifecycleState.WarmingUp -> {
                            clinicalError = ClinicalErrorType.SensorWarmingUp(sensorState.remainingMinutes)
                        }
                        is SensorLifecycleState.Active -> {
                            if (clinicalError is ClinicalErrorType.NoSensor ||
                                clinicalError is ClinicalErrorType.SensorExpired ||
                                clinicalError is ClinicalErrorType.SensorWarmingUp ||
                                clinicalError is ClinicalErrorType.NetworkError) {
                                clinicalError = ClinicalErrorType.None
                            }
                        }
                    }

                    // Notificar alertas preventivas de expiración de sensor
                    com.example.opengluco.core.data.ClinicalReportsCalculator.checkSensorExpirationAlert(effectiveSensor)?.let { alert ->
                        MobileAlarmNotificationHelper.notifySensorExpiration(context, alert)
                    }

                    // Guardar lecturas continuas y última medición en el caché histórico persistente del paciente
                    val allToSave = mutableListOf<GlucoseMeasurement>()
                    allToSave.addAll(graphData)
                    patient.effectiveMeasurement?.let { em ->
                        if (allToSave.none { it.timestamp == em.timestamp && !it.timestamp.isNullOrBlank() }) {
                            allToSave.add(em)
                        }
                    }

                    // Rutina de backfill: si la base de datos local tiene pocos días acumulados (< 14),
                    // consultar /logbook además de /graph para precargar hasta 30 días de eventos/scans
                    val currentDays = preferencesRepository.getAvailableDays(patient.patientId)
                    try {
                        val logbookRes = repository.backfillPatientHistoryIfNeeded(patient.patientId, currentDays)
                        val logbookReadings = logbookRes.getOrNull().orEmpty()
                        if (logbookReadings.isNotEmpty()) {
                            allToSave.addAll(logbookReadings)
                        }
                    } catch (_: Exception) {}

                    preferencesRepository.saveHistoricalReadings(allToSave, patient.patientId)
                    preferencesRepository.recordSuccessfulSync(patient.patientId)
                    val isSensorActive = sensorState is SensorLifecycleState.Active

                    com.example.opengluco.mobile.widget.GlucoseWidgetUpdater.updateAllWidgets(
                        context = context,
                        latestMeasurement = patient.effectiveMeasurement,
                        history = allToSave,
                        patientName = patient.fullName.ifBlank { "Paciente" },
                        isSensorActive = isSensorActive
                    )
                    evaluateAndNotify(patient)
                },
                onFailure = { error ->
                    when (error) {
                        is AuthExpiredException -> clinicalError = ClinicalErrorType.AuthExpired(error.message ?: "Sesión caducada")
                        is NetworkException -> {
                            if (history.isEmpty()) clinicalError = ClinicalErrorType.NetworkError(error.message ?: "Sin conexión a Internet")
                        }
                        else -> {
                            if (history.isEmpty()) clinicalError = ClinicalErrorType.Generic(error.message ?: "Error al obtener datos del sensor")
                        }
                    }
                }
            )
            isLoading = false
        }
    }

    fun loadData(silent: Boolean = false) {
        if (!silent && patients.isEmpty()) {
            isLoading = true
        }
        scope.launch {
            val res = repository.getConnections()
            res.fold(
                onSuccess = { freshPatients ->
                    if (freshPatients.isNotEmpty()) {
                        clinicalError = ClinicalErrorType.None
                        patients = freshPatients
                        val savedId = settings?.selectedPatientId.orEmpty()
                        val targetPatient = freshPatients.find { it.patientId == savedId } ?: freshPatients.first()
                        loadPatientData(targetPatient, silent)
                    } else {
                        clinicalError = ClinicalErrorType.NoPatients()
                    }
                },
                onFailure = { error ->
                    when (error) {
                        is AuthExpiredException -> {
                            clinicalError = ClinicalErrorType.AuthExpired(error.message ?: "Sesión caducada")
                        }
                        is NetworkException -> {
                            clinicalError = ClinicalErrorType.NetworkError(error.message ?: "Sin conexión a Internet")
                        }
                        else -> {
                            clinicalError = ClinicalErrorType.Generic(error.message ?: "Error al conectar con los servidores")
                        }
                    }
                }
            )
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        // Registrar canales de notificacion, servicio foreground y worker de alarmas
        MobileAlarmNotificationHelper.createChannels(context)
        GlucoseMonitorForegroundService.startService(context)
        com.example.opengluco.mobile.service.GlucoseAlarmWorker.enqueue(context)

        // Autodetección al abrir la aplicación: si hay cualquier problema de permisos o batería, abrir Pop-Up
        val currentDiagnostics = SystemDiagnosticsHelper.checkDiagnostics(context)
        diagnosticsState = currentDiagnostics
        if (currentDiagnostics.hasAnyIssue) {
            showDiagnosticsDialog = true
        }

        loadData(silent = false)

        // Escucha reactiva de actualizaciones en la base de datos local
        launch {
            preferencesRepository.localDatabase.dbUpdateEvents.collect {
                evaluateAndNotify(selectedPatient)
            }
        }

        while (true) {
            kotlinx.coroutines.delay(120_000)
            loadData(silent = true)
            evaluateAndNotify(selectedPatient)
        }
    }

    // Lectura local instantanea O(1) de SQLite en el primer frame (< 1 ms)
    val initialLocalReading = remember(syncPatientId) {
        preferencesRepository.localDatabase.getLatestReading(syncPatientId.ifBlank { null })
            ?: preferencesRepository.localDatabase.getLatestReading(null)
    }
    val localLatestReading by produceState<GlucoseMeasurement?>(
        initialValue = initialLocalReading,
        syncPatientId
    ) {
        value = withContext(Dispatchers.IO) {
            preferencesRepository.localDatabase.getLatestReading(syncPatientId.ifBlank { null })
                ?: preferencesRepository.localDatabase.getLatestReading(null)
        }
        preferencesRepository.localDatabase.dbUpdateEvents.collect {
            value = withContext(Dispatchers.IO) {
                preferencesRepository.localDatabase.getLatestReading(syncPatientId.ifBlank { null })
                    ?: preferencesRepository.localDatabase.getLatestReading(null)
            }
        }
    }

    val currentMeasurement = remember(selectedPatient, history, periodReadings, localLatestReading) {
        listOfNotNull(
            selectedPatient?.effectiveMeasurement,
            history.lastOrNull(),
            periodReadings.lastOrNull(),
            localLatestReading
        ).maxByOrNull { it.getEpochMillis() }
    }

    // Unificación y deduplicación completa de historial por epochMs sin alocación de strings (Regla 5 de telemetría)
    val combinedHistory = remember(history, periodReadings, currentMeasurement) {
        val totalEstimate = periodReadings.size + history.size + 1
        val map = LinkedHashMap<Long, GlucoseMeasurement>(totalEstimate)
        for (i in periodReadings.indices) {
            val item = periodReadings[i]
            if (item.numericValue > 0.0) {
                val ep = item.getEpochMillis()
                if (ep > 0L) map[ep] = item
            }
        }
        for (i in history.indices) {
            val item = history[i]
            if (item.numericValue > 0.0) {
                val ep = item.getEpochMillis()
                if (ep > 0L) map[ep] = item
            }
        }
        if (currentMeasurement != null && currentMeasurement.numericValue > 0.0) {
            val ep = currentMeasurement.getEpochMillis()
            if (ep > 0L) map[ep] = currentMeasurement
        }
        val result = ArrayList<GlucoseMeasurement>(map.values)
        result.sortBy { it.getEpochMillis() }
        result
    }

    // Filtrado de historial según el intervalo temporal seleccionado (1h, 2h, 6h, 8h, 12h, 24h) en O(log N)
    val chartHistory = remember(combinedHistory, selectedChartTimeframe) {
        if (combinedHistory.isEmpty()) return@remember emptyList()
        val maxEpoch = maxOf(System.currentTimeMillis(), combinedHistory.last().getEpochMillis())
        val cutoff = maxEpoch - (selectedChartTimeframe.hours * 3600 * 1000L)
        var low = 0
        var high = combinedHistory.size - 1
        var startIdx = combinedHistory.size
        while (low <= high) {
            val mid = (low + high) ushr 1
            if (combinedHistory[mid].getEpochMillis() >= cutoff) {
                startIdx = mid
                high = mid - 1
            } else {
                low = mid + 1
            }
        }
        if (startIdx < combinedHistory.size) {
            combinedHistory.subList(startIdx, combinedHistory.size)
        } else {
            combinedHistory.takeLast(maxOf(2, selectedChartTimeframe.hours * 4))
        }
    }

    // Calculo dinamico de estadisticas reales a partir de los datos acumulados en UserPreferencesRepository
    val targetLow = settings?.lowThreshold ?: selectedPatient?.targetLow ?: 70
    val targetHigh = settings?.highThreshold ?: selectedPatient?.targetHigh ?: 180

    val availableDataDays by produceState(initialValue = 1, syncPatientId, currentMeasurement) {
        value = withContext(Dispatchers.IO) {
            preferencesRepository.getAvailableDays(syncPatientId)
        }
        preferencesRepository.localDatabase.dbUpdateEvents.collect {
            value = withContext(Dispatchers.IO) {
                preferencesRepository.getAvailableDays(syncPatientId)
            }
        }
    }

    val calculatedNotice: String? = null

    val periodSummary by produceState<com.example.opengluco.core.model.PeriodSummary?>(
        initialValue = null,
        selectedPeriod,
        syncPatientId,
        targetLow,
        targetHigh,
        currentMeasurement
    ) {
        suspend fun compute() = withContext(Dispatchers.IO) {
            val summary = preferencesRepository.getPeriodSummary(
                periodDays = selectedPeriod.days,
                patientId = syncPatientId,
                targetLow = targetLow,
                targetHigh = targetHigh
            )
            if (summary.totalCount > 0) summary else null
        }
        value = compute()
        preferencesRepository.localDatabase.dbUpdateEvents.collect {
            value = compute()
        }
    }

    val avgVal = periodSummary?.mean ?: (currentMeasurement?.numericValue ?: 0.0)
    val minVal = periodSummary?.min ?: (currentMeasurement?.numericValue ?: 0.0)
    val maxVal = periodSummary?.max ?: (currentMeasurement?.numericValue ?: 0.0)
    val tirPercent = periodSummary?.inRangePercent?.roundToInt() ?: if (currentMeasurement != null && currentMeasurement.numericValue in targetLow.toDouble()..targetHigh.toDouble()) 100 else 0

    val rawSensor = currentSensor ?: selectedPatient?.sensor?.takeIf { it.isValid } ?: cachedSensorForPatient
    val customDuration = (settings?.sensorDurationDays ?: 15).takeIf { it > 0 }
    val sensor = rawSensor.withCustomDuration(customDuration)
    val sensorState = sensor.lifecycleState()
    val sensorDays = sensor?.getRemainingDays() ?: 0
    val sensorSerial = sensor?.serialNumber ?: selectedPatient?.sensor?.serialNumber ?: cachedSensorForPatient?.serialNumber ?: "Sin Sensor"
    val sensorModel = sensor?.sensorModelName ?: "FreeStyle Libre"
    val isSensorActive = if (sensor != null) {
        sensorState is SensorLifecycleState.Active
    } else {
        currentMeasurement != null
    }
    val isStale = (currentMeasurement?.isStale() ?: true) || !isSensorActive

    // Navegacion nativa con boton atras del sistema: Informes -> Ajustes -> Dashboard -> salir
    BackHandler(enabled = showSettingsScreen && !showReportsScreen) {
        showSettingsScreen = false
    }
    BackHandler(enabled = showReportsScreen) {
        showReportsScreen = false
    }

    var scrubbedMeasurement by remember { mutableStateOf<GlucoseMeasurement?>(null) }

    val displayedHeroMeasurement = scrubbedMeasurement ?: currentMeasurement
    val displayedHeroStale = if (scrubbedMeasurement != null) false else isStale
    val rawAmbientColor = if (!displayedHeroStale && displayedHeroMeasurement != null && displayedHeroMeasurement.numericValue > 0.0) {
        getGlucoseValueColor(
            valueInMgDl = displayedHeroMeasurement.numericValue,
            low = targetLow,
            high = targetHigh,
            alarms = configuredAlarms,
            colors = colors
        )
    } else {
        colors.textMuted
    }
    val ambientWashColor by animateColorAsState(
        targetValue = rawAmbientColor,
        animationSpec = tween(durationMillis = 320),
        label = "dashboardAmbientWashColor"
    )
    val activeUnit = settings?.unit ?: GlucoseUnit.MGDL

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        if (showReportsScreen) {
            ReportsHubScreen(
                patient = selectedPatient,
                historicalReadings = combinedHistory,
                unit = activeUnit,
                preferencesRepository = preferencesRepository,
                onBack = { showReportsScreen = false }
            )
        } else if (showSettingsScreen) {
        MobileSettingsScreen(
            selectedPatient = selectedPatient,
            fallbackPatientName = cachedPatientName,
            currentMeasurement = currentMeasurement,
            sensor = sensor,
            readings = if (qualityReadings14d.isNotEmpty()) qualityReadings14d else combinedHistory,
            isDataStale = isStale,
            lastSuccessfulSyncMs = lastSuccessfulSyncMs,
            configuredAlarms = configuredAlarms,
            isDarkMode = settings?.isDarkMode ?: false,
            onToggleDarkMode = { isDark ->
                scope.launch {
                    preferencesRepository.saveDarkMode(isDark)
                }
            },
            currentUnit = activeUnit,
            onToggleUnit = { unit ->
                scope.launch {
                    preferencesRepository.setUnit(unit)
                }
            },
            targetLow = targetLow,
            targetHigh = targetHigh,
            onOpenTargetRange = { showTargetRangeDialog = true },
            sensorDurationDays = settings?.sensorDurationDays ?: 15,
            onOpenSensorDuration = { showSensorDurationDialog = true },
            alarmsCount = configuredAlarms.size,
            onOpenAlarms = { showAlarmsManagementDialog = true },
            onOpenDiagnostics = { showDiagnosticsDialog = true },
            onOpenReports = { showReportsScreen = true },
            onOpenQrScanner = onOpenQrScanner,
            onExportCsv = {
                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    val fullList = preferencesRepository.getHistoricalReadingsList(90, selectedPatient?.patientId)
                    val exportList = if (fullList.isNotEmpty()) fullList else history
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        HealthDataExporter.shareCsv(
                            context,
                            exportList,
                            activeUnit,
                            selectedPatient?.fullName ?: "Paciente"
                        )
                    }
                }
            },
            onRequestDeleteData = {
                scope.launch {
                    GlucoseMonitorForegroundService.stopService(context)
                    com.example.opengluco.mobile.service.GlucoseAlarmWorker.cancel(context)
                    MobileAlarmNotificationHelper.stopEmergencyAlarmSound()
                    (context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager)?.cancelAll()
                    alarmRepo.purgeAll()
                    preferencesRepository.purgeAllLocalData()
                    onLogout()
                }
            },
            isCheckingUpdates = isCheckingUpdates,
            pendingUpdateVersion = latestDetectedVersion,
            onCheckUpdates = { checkAppUpdates(manual = true) },
            onOpenWearUpdate = { showWearUpdateDialog = true },
            onLogout = {
                scope.launch {
                    GlucoseMonitorForegroundService.stopService(context)
                    com.example.opengluco.mobile.service.GlucoseAlarmWorker.cancel(context)
                    MobileAlarmNotificationHelper.stopEmergencyAlarmSound()
                    (context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager)
                        ?.cancel(MobileAlarmNotificationHelper.NOTIFICATION_ID_LIVE_STATUS)
                    preferencesRepository.clearSession(clearHistory = false)
                    onLogout()
                }
            },
            onBack = { showSettingsScreen = false }
        )
    } else {
        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
            // Sombreado ambiental clinico dinamico al 100% (incluyendo barra de estado y notch)
            AmbientClinicalWash(
                washColor = ambientWashColor,
                isDark = colors.isDark,
                height = 420.dp
            )

            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    TopAppBar(
                        title = {
                            PatientHeaderChip(
                                selectedPatient = selectedPatient,
                                patientCount = patients.size,
                                unit = activeUnit,
                                fallbackName = cachedPatientName,
                                fallbackGlucoseMgDl = currentMeasurement?.numericValue,
                                onClick = {
                                    if (patients.isNotEmpty()) {
                                        showPatientSelector = true
                                    }
                                }
                            )
                        },
                        actions = {
                            // Boton Refrescar
                            IconButton(onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                loadData()
                            }) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = "Refrescar datos",
                                    tint = colors.mint,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // Boton Ajustes
                            IconButton(onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showSettingsScreen = true
                            }) {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = "Ajustes",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = colors.textPrimary,
                            actionIconContentColor = colors.mint
                        )
                    )
                }
            ) { padding ->
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (isLoading && selectedPatient == null && currentMeasurement == null && sensor == null) {
                        CircularProgressIndicator(
                            color = colors.mint,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else if (responsive.isDualColumn) {
                        // Layout 2 Columnas para Tablets, Foldables y Landscape
                        Row(
                            modifier = Modifier
                                .widthIn(max = responsive.contentMaxWidth)
                                .fillMaxWidth()
                                .padding(horizontal = responsive.horizontalPadding, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(responsive.cardSpacing)
                        ) {
                            val leftWeight = if (responsive.isLandscape && responsive.heightClass == com.example.opengluco.mobile.ui.theme.WindowHeightClass.COMPACT) 0.36f else if (responsive.widthClass == com.example.opengluco.mobile.ui.theme.WindowWidthClass.EXPANDED) 0.42f else 0.38f
                            val rightWeight = 1f - leftWeight

                            // Columna Izquierda: Banners de error, Hero Lienzo Unificado, Pie de Sensor
                            Column(
                                modifier = Modifier
                                    .weight(leftWeight)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(responsive.cardSpacing)
                            ) {
                                Spacer(modifier = Modifier.height(2.dp))

                                if (clinicalError !is ClinicalErrorType.None) {
                                    DashboardClinicalErrorBanner(
                                        clinicalError = clinicalError,
                                        onReconnect = {
                                            scope.launch {
                                                GlucoseMonitorForegroundService.stopService(context)
                                                com.example.opengluco.mobile.service.GlucoseAlarmWorker.cancel(context)
                                                preferencesRepository.clearSession(clearHistory = false)
                                                onLogout()
                                            }
                                        },
                                        onRetry = { loadData(silent = false) }
                                    )
                                }

                                DashboardHeroSection(
                                    currentMeasurement = currentMeasurement,
                                    scrubbedMeasurement = scrubbedMeasurement,
                                    unit = activeUnit,
                                    targetLow = targetLow,
                                    targetHigh = targetHigh,
                                    configuredAlarms = configuredAlarms,
                                    sensorModel = sensorModel,
                                    sensorDays = sensorDays,
                                    isSensorActive = isSensorActive,
                                    isStale = isStale,
                                    onSensorClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        activeModal = DetailModalType.SENSOR_INFO
                                    }
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(colors.hairlineDivider)
                                )

                                DashboardSensorCard(
                                    sensorModel = sensorModel,
                                    sensorDays = sensorDays,
                                    totalWearDays = sensor?.totalLifetimeDays ?: 15,
                                    isSensorActive = isSensorActive,
                                    sensorSerial = sensorSerial,
                                    sensorState = sensorState,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        activeModal = DetailModalType.SENSOR_INFO
                                    }
                                )

                                Spacer(modifier = Modifier.height(24.dp))
                            }

                            // Columna Derecha: Grafica Continua con Eje Y, Metricas Estadisticas
                            Column(
                                modifier = Modifier
                                    .weight(rightWeight)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(responsive.cardSpacing)
                            ) {
                                Spacer(modifier = Modifier.height(2.dp))

                                DashboardChartCard(
                                    chartHistory = chartHistory,
                                    eventMarkers = eventMarkers,
                                    selectedChartTimeframe = selectedChartTimeframe,
                                    targetLow = targetLow,
                                    targetHigh = targetHigh,
                                    configuredAlarms = configuredAlarms,
                                    unit = activeUnit,
                                    onSelectTimeframe = { tf ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        selectedChartTimeframe = tf
                                        scrubbedMeasurement = null
                                    },
                                    onScrubChanged = { scrubbedMeasurement = it },
                                    onAddEvent = { timestampMs, type, note ->
                                        selectedPatient?.patientId?.let { patientId ->
                                            scope.launch { preferencesRepository.addGlucoseEventMarker(patientId, timestampMs, type, note) }
                                        }
                                    },
                                    onDeleteEvent = { marker ->
                                        scope.launch { preferencesRepository.removeGlucoseEventMarker(marker.patientId, marker.id) }
                                    }
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(colors.hairlineDivider)
                                )

                                DashboardStatsCard(
                                    selectedPeriod = selectedPeriod,
                                    availableDataDays = availableDataDays,
                                    insufficientDataNotice = calculatedNotice,
                                    tirPercent = tirPercent,
                                    avgVal = avgVal,
                                    minVal = minVal,
                                    maxVal = maxVal,
                                    unit = activeUnit,
                                    onSelectPeriod = { period ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        selectedPeriod = period
                                    }
                                )

                                Spacer(modifier = Modifier.height(24.dp))
                            }
                        }
                    } else {
                        // Layout Columna Unica: Lienzo Unificado
                        LazyColumn(
                            modifier = Modifier
                                .widthIn(max = responsive.contentMaxWidth)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            if (clinicalError !is ClinicalErrorType.None) {
                                item(key = "clinical_error_banner") {
                                    Box(modifier = Modifier.padding(horizontal = responsive.horizontalPadding)) {
                                        DashboardClinicalErrorBanner(
                                            clinicalError = clinicalError,
                                            onReconnect = {
                                                scope.launch {
                                                    GlucoseMonitorForegroundService.stopService(context)
                                                    com.example.opengluco.mobile.service.GlucoseAlarmWorker.cancel(context)
                                                    preferencesRepository.clearSession(clearHistory = false)
                                                    onLogout()
                                                }
                                            },
                                            onRetry = { loadData(silent = false) }
                                        )
                                    }
                                }
                            }

                            // 1. LIENZO UNIFICADO: HERO + GRAFICA CONTINUA CON EJE Y NUMERICO
                            item(key = "unified_hero_chart") {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = responsive.horizontalPadding)) {
                                        DashboardHeroSection(
                                            currentMeasurement = currentMeasurement,
                                            scrubbedMeasurement = scrubbedMeasurement,
                                            unit = activeUnit,
                                            targetLow = targetLow,
                                            targetHigh = targetHigh,
                                            configuredAlarms = configuredAlarms,
                                            sensorModel = sensorModel,
                                            sensorDays = sensorDays,
                                            isSensorActive = isSensorActive,
                                            isStale = isStale,
                                            onSensorClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                activeModal = DetailModalType.SENSOR_INFO
                                            }
                                        )
                                    }

                                    DashboardChartCard(
                                        chartHistory = chartHistory,
                                        eventMarkers = eventMarkers,
                                        selectedChartTimeframe = selectedChartTimeframe,
                                        targetLow = targetLow,
                                        targetHigh = targetHigh,
                                        configuredAlarms = configuredAlarms,
                                        unit = activeUnit,
                                        horizontalPadding = responsive.horizontalPadding,
                                        onSelectTimeframe = { tf ->
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            selectedChartTimeframe = tf
                                            scrubbedMeasurement = null
                                        },
                                        onScrubChanged = { scrubbedMeasurement = it },
                                        onAddEvent = { timestampMs, type, note ->
                                            selectedPatient?.patientId?.let { patientId ->
                                                scope.launch { preferencesRepository.addGlucoseEventMarker(patientId, timestampMs, type, note) }
                                            }
                                        },
                                        onDeleteEvent = { marker ->
                                            scope.launch { preferencesRepository.removeGlucoseEventMarker(marker.patientId, marker.id) }
                                        }
                                    )
                                }
                            }

                            item(key = "divider_stats") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = responsive.horizontalPadding)
                                        .height(1.dp)
                                        .background(colors.hairlineDivider)
                                )
                            }

                            // 2. SECCION DE ESTADISTICAS MINIMALISTA
                            item(key = "stats_card") {
                                Box(modifier = Modifier.padding(horizontal = responsive.horizontalPadding)) {
                                    DashboardStatsCard(
                                        selectedPeriod = selectedPeriod,
                                        availableDataDays = availableDataDays,
                                        insufficientDataNotice = calculatedNotice,
                                        tirPercent = tirPercent,
                                        avgVal = avgVal,
                                        minVal = minVal,
                                        maxVal = maxVal,
                                        unit = activeUnit,
                                        onSelectPeriod = { period ->
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            selectedPeriod = period
                                        }
                                    )
                                }
                            }

                            item(key = "divider_sensor") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = responsive.horizontalPadding)
                                        .height(1.dp)
                                        .background(colors.hairlineDivider)
                                )
                            }

                            // 3. PIE COMPACTO DE INFORMACION DEL SENSOR
                            item(key = "sensor_card") {
                                Box(modifier = Modifier.padding(horizontal = responsive.horizontalPadding)) {
                                    DashboardSensorCard(
                                        sensorModel = sensorModel,
                                        sensorDays = sensorDays,
                                        totalWearDays = sensor?.totalLifetimeDays ?: 15,
                                        isSensorActive = isSensorActive,
                                        sensorSerial = sensorSerial,
                                        sensorState = sensorState,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            activeModal = DetailModalType.SENSOR_INFO
                                        }
                                    )
                                }
                            }

                            item(key = "dashboard_legal_footer") {
                                Text(
                                    text = "Visualizador secundario pasivo. No es un dispositivo médico ni sustituye al lector oficial ni a la consulta profesional.",
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                    color = colors.textMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = responsive.horizontalPadding + 8.dp, vertical = 4.dp)
                                )
                            }

                            item(key = "bottom_spacer") {
                                Spacer(modifier = Modifier.height(24.dp))
                            }
                        }
                    }
                }
            }
        }
    }

        // Modal de Estadísticas Detalladas
        if (activeModal != DetailModalType.NONE) {
            MobileStatDetailModal(
                type = activeModal,
                avgVal = avgVal,
                minVal = minVal,
                maxVal = maxVal,
                tirPercent = tirPercent,
                unit = activeUnit,
                targetLow = targetLow,
                targetHigh = targetHigh,
                sensorDays = sensorDays,
                sensorSerial = sensorSerial,
                sensorModel = sensorModel,
                totalWearDays = sensor?.totalLifetimeDays ?: 15,
                sensorDurationDays = settings?.sensorDurationDays ?: 15,
                warmupMinutes = sensor?.warmupDurationMinutes ?: 60,
                sensorActivationDate = sensor?.getFormattedActivationDate(),
                sensorExpirationDate = sensor?.getFormattedExpirationDate(),
                trendText = currentMeasurement?.trendText ?: "Estable",
                trendSymbol = currentMeasurement?.trendSymbol ?: "→",
                sensorState = sensor?.getLifecycleState() ?: SensorLifecycleState.NoSensor,
                onAdjustDuration = { showSensorDurationDialog = true },
                onDismiss = { activeModal = DetailModalType.NONE }
            )
        }

        // Modal de Selección y Conmutación de Paciente
        if (showPatientSelector && patients.isNotEmpty()) {
            PatientSelectorModal(
                patients = patients,
                selectedPatient = selectedPatient,
                unit = settings?.unit ?: GlucoseUnit.MGDL,
                onSelectPatient = { newPatient ->
                    loadPatientData(newPatient)
                },
                onDismiss = { showPatientSelector = false }
            )
        }

        // Diálogos de Conformidad Legal y Descargos Médicos
        if (activeLegalNotice != LegalNoticeType.NONE) {
            LegalNoticeDialog(
                type = activeLegalNotice,
                onDismiss = { activeLegalNotice = LegalNoticeType.NONE },
                onConfirmDelete = {
                    scope.launch {
                        preferencesRepository.purgeAllLocalData()
                        onLogout()
                    }
                }
            )
        }

        // Diálogo de Actualización In-App OTA
        if (availableReleaseInfo != null) {
            UpdateAvailableDialog(
                releaseInfo = availableReleaseInfo!!,
                onDismiss = { availableReleaseInfo = null }
            )
        }

        // Diálogo de Envío de Actualización OTA al Reloj (Wear OS ChannelClient)
        if (showWearUpdateDialog) {
            WearUpdateDialog(
                onDismiss = { showWearUpdateDialog = false }
            )
        }

        // Bottom Sheet de Detección y Emparejamiento Automático con el Reloj
        if (autoDiscoveredPairingPayload != null) {
            val dismissPairingInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
            val sheetPairingInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
            Dialog(
                onDismissRequest = { autoDiscoveredPairingPayload = null },
                properties = DialogProperties(
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = if (colors.isDark) 0.74f else 0.44f))
                        .clickable(
                            interactionSource = dismissPairingInteraction,
                            indication = null,
                            onClick = { autoDiscoveredPairingPayload = null }
                        ),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Surface(
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        color = colors.background,
                        border = androidx.compose.foundation.BorderStroke(1.dp, colors.hairlineDivider),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = sheetPairingInteraction,
                                indication = null,
                                onClick = {}
                            )
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            AmbientClinicalWash(
                                washColor = colors.mint,
                                isDark = colors.isDark,
                                height = 180.dp
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 22.dp, vertical = 14.dp)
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
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(colors.mint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Watch,
                                        contentDescription = "Reloj Detectado",
                                        tint = colors.mint,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                if (!autoPairingSuccess) {
                                    Text(
                                        text = "Enlace con Wear OS",
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = autoDiscoveredPairingPayload?.deviceName ?: "Galaxy Watch",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.mint
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(colors.surfaceSubtle)
                                            .border(1.dp, colors.hairlineDivider, RoundedCornerShape(16.dp))
                                            .padding(vertical = 12.dp, horizontal = 16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "CÓDIGO DE VERIFICACIÓN",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.9.sp,
                                            color = colors.textMuted
                                        )
                                        Text(
                                            text = autoDiscoveredPairingPayload?.verificationCode?.takeIf { it.isNotBlank() } ?: "--- ---",
                                            fontSize = responsive.clampedSp(30f, maxScale = 1.15f),
                                            fontWeight = FontWeight.Bold,
                                            color = colors.mint,
                                            letterSpacing = 2.sp
                                        )
                                    }
                                    Text(
                                        text = "Comprueba que la clave numérica coincide con la pantalla del reloj antes de autorizar la sincronización cifrada.",
                                        fontSize = 12.sp,
                                        color = colors.textSecondary,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 17.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    ClinicalActionButtonRow(
                                        secondaryText = "Rechazar",
                                        onSecondaryClick = { autoDiscoveredPairingPayload = null },
                                        primaryText = "Autorizar",
                                        onPrimaryClick = {
                                            val payload = autoDiscoveredPairingPayload
                                            if (payload != null && settings != null) {
                                                MobilePairingHelper.transferSessionToDevice(
                                                    context = context,
                                                    payload = payload,
                                                    email = settings!!.email,
                                                    token = settings!!.token,
                                                    userId = settings!!.userId,
                                                    region = settings!!.region.name
                                                ) { ok ->
                                                    if (ok) {
                                                        autoPairingSuccess = true
                                                    } else {
                                                        Toast.makeText(context, "No se pudo completar la transferencia al reloj", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }
                                        }
                                    )
                                } else {
                                    Text(
                                        text = "Dispositivo enlazado",
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Canal cifrado establecido con ${autoDiscoveredPairingPayload?.deviceName}. Las lecturas de glucosa se transmitirán en tiempo real.",
                                        fontSize = 12.5.sp,
                                        color = colors.textSecondary,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 17.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    ClinicalPrimaryButton(
                                        text = "Finalizar",
                                        onClick = { autoDiscoveredPairingPayload = null },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pantalla Completa Edge-to-Edge de Gestión de Alarmas (Lienzo Unificado)
        if (showAlarmsManagementDialog) {
            var createAlarmTrigger by remember { mutableIntStateOf(0) }
            Dialog(
                onDismissRequest = { showAlarmsManagementDialog = false },
                properties = DialogProperties(
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background)
                ) {
                    AmbientClinicalWash(
                        washColor = colors.mint,
                        isDark = colors.isDark,
                        height = 240.dp
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = responsive.settingsMaxWidth)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceSubtle)
                                    .border(1.dp, colors.hairlineDivider, CircleShape)
                                    .clickable { showAlarmsManagementDialog = false },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Alarmas de glucosa",
                                    fontSize = responsive.clampedSp(19f, maxScale = 1.20f),
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Umbrales sincronizados con Wear OS (${activeUnit.label})",
                                    fontSize = 11.5.sp,
                                    color = colors.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (configuredAlarms.size < 10) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(colors.mint)
                                        .clickable { createAlarmTrigger += 1 }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = if (colors.isDark) Color.Black else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Nueva",
                                        fontSize = responsive.clampedSp(12.5f, maxScale = 1.15f),
                                        fontWeight = FontWeight.Bold,
                                        color = if (colors.isDark) Color.Black else Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .widthIn(max = responsive.settingsMaxWidth)
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            com.example.opengluco.mobile.ui.settings.AlarmConfigSection(
                                alarmRepository = alarmRepo,
                                unit = activeUnit,
                                targetLow = targetLow,
                                targetHigh = targetHigh,
                                onConfigureTargetRange = { showTargetRangeDialog = true },
                                createTrigger = createAlarmTrigger
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }

        // Modal de Configuración Interactiva de Rango Objetivo
        if (showTargetRangeDialog) {
            TargetRangeDialog(
                initialLow = targetLow,
                initialHigh = targetHigh,
                unit = settings?.unit ?: GlucoseUnit.MGDL,
                onDismiss = { showTargetRangeDialog = false },
                onSave = { newLow, newHigh ->
                    scope.launch {
                        preferencesRepository.setTargetRange(newLow, newHigh)
                    }
                    showTargetRangeDialog = false
                }
            )
        }

        // Pop-Up Emergente de Diagnósticos y Permisos del Sistema
        if (showDiagnosticsDialog) {
            ConfigurationDiagnosticsDialog(
                diagnostics = diagnosticsState,
                onDismiss = { showDiagnosticsDialog = false },
                onRefreshState = {
                    diagnosticsState = SystemDiagnosticsHelper.checkDiagnostics(context)
                }
            )
        }

        // Modal de Configuración de Duración del Sensor
        if (showSensorDurationDialog) {
            val baseRawSensor = rawSensorState ?: selectedPatient?.sensor?.takeIf { it.isValid }
            SensorDurationDialog(
                currentDurationDays = settings?.sensorDurationDays ?: 15,
                sensor = baseRawSensor,
                onDismiss = { showSensorDurationDialog = false },
                onSave = { newDays ->
                    scope.launch {
                        preferencesRepository.saveSensorDurationDays(newDays)
                        val updatedSensor = if (newDays > 0) baseRawSensor.withCustomDuration(newDays) else baseRawSensor
                        currentSensor = updatedSensor
                        val state = updatedSensor.lifecycleState()
                        if (state is SensorLifecycleState.Active && clinicalError is ClinicalErrorType.SensorExpired) {
                            clinicalError = ClinicalErrorType.None
                        }
                        selectedPatient?.let { p ->
                            loadPatientData(p)
                        }
                    }
                    showSensorDurationDialog = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MobileSettingsScreen(
    selectedPatient: ConnectionItem?,
    fallbackPatientName: String? = null,
    currentMeasurement: GlucoseMeasurement? = null,
    sensor: com.example.opengluco.core.model.SensorInfo?,
    readings: List<GlucoseMeasurement>,
    isDataStale: Boolean,
    lastSuccessfulSyncMs: Long,
    configuredAlarms: List<GlucoseAlarm> = emptyList(),
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    currentUnit: GlucoseUnit,
    onToggleUnit: (GlucoseUnit) -> Unit,
    targetLow: Int,
    targetHigh: Int,
    onOpenTargetRange: () -> Unit,
    sensorDurationDays: Int = 15,
    onOpenSensorDuration: () -> Unit = {},
    alarmsCount: Int,
    onOpenAlarms: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onExportCsv: () -> Unit,
    onRequestDeleteData: () -> Unit,
    isCheckingUpdates: Boolean = false,
    pendingUpdateVersion: String? = null,
    onCheckUpdates: () -> Unit,
    onOpenWearUpdate: () -> Unit = {},
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val context = LocalContext.current
    var activeLegalNotice by remember { mutableStateOf(LegalNoticeType.NONE) }

    val liveValue = currentMeasurement?.numericValue ?: 0.0
    val liveStatusColor = if (!isDataStale && liveValue > 0.0) {
        getGlucoseValueColor(liveValue, targetLow, targetHigh, configuredAlarms, colors)
    } else {
        colors.textMuted
    }
    val washColor by animateColorAsState(
        targetValue = liveStatusColor,
        animationSpec = tween(durationMillis = 320),
        label = "settingsAmbientWashColor"
    )
    val liveBadgeText = if (currentMeasurement != null && liveValue > 0.0) {
        "${currentMeasurement.getFormattedValue(currentUnit == GlucoseUnit.MMOL)} ${currentMeasurement.trendSymbol}"
    } else {
        "--"
    }
    val shortModel = (sensor?.sensorModelName ?: "FreeStyle Libre").replace("FreeStyle ", "")

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        AmbientClinicalWash(
            washColor = washColor,
            isDark = colors.isDark,
            height = 280.dp
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        Box(
                            modifier = Modifier
                                .padding(start = 10.dp)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceElevated.copy(alpha = if (colors.isDark) 0.85f else 0.92f))
                                .clickable(onClick = onBack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver al dashboard",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    },
                    title = {
                        val responsiveTop = ClinicalTheme.responsive
                        Column(modifier = Modifier.padding(start = 6.dp, end = 6.dp)) {
                            Text(
                                text = "Ajustes",
                                fontSize = responsiveTop.clampedSp(18f, maxScale = 1.20f),
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${selectedPatient?.fullName ?: fallbackPatientName ?: "Preferencias Clínicas"} · $shortModel",
                                fontSize = responsiveTop.clampedSp(11.5f, maxScale = 1.18f),
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        val responsiveTop = ClinicalTheme.responsive
                        Box(
                            modifier = Modifier
                                .padding(end = 14.dp)
                                .clip(RoundedCornerShape(50))
                                .background(liveStatusColor.copy(alpha = if (colors.isDark) 0.20f else 0.14f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = liveBadgeText,
                                fontSize = responsiveTop.clampedSp(12f, maxScale = 1.15f),
                                fontWeight = FontWeight.Bold,
                                color = liveStatusColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = colors.textPrimary,
                        navigationIconContentColor = colors.textPrimary
                    )
                )
            }
        ) { padding ->
            val responsive = ClinicalTheme.responsive
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = responsive.settingsMaxWidth)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = responsive.horizontalPadding, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Modulo unificado de Sensor y Calidad CGM
                    UnifiedSensorQualitySection(
                        sensor = sensor,
                        readings = readings,
                        isDataStale = isDataStale,
                        lastSuccessfulSyncMs = lastSuccessfulSyncMs
                    )

                    // 1. PREFERENCIAS CLINICAS
                    SettingsGroupCard(title = "PREFERENCIAS CLÍNICAS") {
                        SettingsSwitchRow(
                            icon = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                            title = "Modo Oscuro OLED",
                            subtitle = if (isDarkMode) "Fondo negro puro #000000" else "Tema claro clínico",
                            checked = isDarkMode,
                            onCheckedChange = onToggleDarkMode
                        )

                        SettingsDivider()

                        // Selector directo inline mg/dL | mmol/L
                        SettingsUnitSegmentedRow(
                            currentUnit = currentUnit,
                            onSelectUnit = onToggleUnit
                        )

                        SettingsDivider()

                        val targetRangeLabel = if (currentUnit == GlucoseUnit.MMOL) {
                            String.format(java.util.Locale.US, "%.1f - %.1f", targetLow / 18.0182, targetHigh / 18.0182)
                        } else {
                            "$targetLow - $targetHigh"
                        }

                        SettingsValueRow(
                            icon = Icons.Default.Tune,
                            title = "Rango Objetivo",
                            subtitle = "Límites de glucosa en rango",
                            value = targetRangeLabel,
                            onClick = onOpenTargetRange
                        )

                        SettingsDivider()

                        val durationLabel = if (sensorDurationDays == 0) {
                            "Auto (${sensor?.totalLifetimeDays ?: 15}d)"
                        } else {
                            "$sensorDurationDays días"
                        }

                        SettingsValueRow(
                            icon = Icons.Default.Sensors,
                            title = "Duración del Sensor",
                            subtitle = "Cálculo de caducidad nominal",
                            value = durationLabel,
                            onClick = onOpenSensorDuration
                        )
                    }

                    // 2. ALARMAS Y DISPOSITIVOS
                    SettingsGroupCard(title = "ALARMAS Y DISPOSITIVOS") {
                        SettingsValueRow(
                            icon = Icons.Default.Notifications,
                            title = "Alarmas de Glucosa",
                            subtitle = "Sincronizadas con Wear OS",
                            value = if (alarmsCount > 0) "$alarmsCount activas" else "Configurar",
                            valueColor = colors.mint,
                            onClick = onOpenAlarms
                        )

                        SettingsDivider()

                        SettingsNavigationRow(
                            icon = Icons.Default.QrCodeScanner,
                            title = "Vincular Reloj / Coche",
                            subtitle = "Emparejamiento mediante código QR",
                            onClick = onOpenQrScanner
                        )

                        SettingsDivider()

                        SettingsNavigationRow(
                            icon = Icons.Default.Assessment,
                            title = "Informes Clínicos",
                            subtitle = "6 informes ATTD / AGP exportables",
                            onClick = onOpenReports
                        )

                        SettingsDivider()

                        SettingsNavigationRow(
                            icon = Icons.Default.Shield,
                            title = "Permisos y Diagnósticos",
                            subtitle = "Batería y notificaciones en segundo plano",
                            onClick = onOpenDiagnostics
                        )
                    }

                    // 3. ACTUALIZACIONES (Seccion dedicada para movil y reloj Wear OS)
                    val currentAppVersion = remember {
                        try {
                            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "--"
                        } catch (_: Exception) { "--" }
                    }

                    SettingsGroupCard(title = "ACTUALIZACIONES") {
                        SettingsNavigationRow(
                            icon = Icons.Default.SystemUpdate,
                            title = "Buscar actualizaciones",
                            subtitle = if (isCheckingUpdates) {
                                "Comprobando última versión en GitHub..."
                            } else {
                                "Versión instalada v$currentAppVersion"
                            },
                            badge = when {
                                isCheckingUpdates -> "Buscando..."
                                !pendingUpdateVersion.isNullOrBlank() -> "Nueva v$pendingUpdateVersion"
                                else -> "Comprobar"
                            },
                            badgeColor = colors.mint,
                            onClick = onCheckUpdates
                        )

                        SettingsDivider()

                        SettingsNavigationRow(
                            icon = Icons.Default.Watch,
                            title = "Actualizar reloj (Wear OS)",
                            subtitle = "Enviar última versión por Bluetooth / Wi-Fi",
                            badge = "OTA",
                            badgeColor = colors.arcticCyan,
                            onClick = onOpenWearUpdate
                        )
                    }

                    // 4. DATOS Y MARCO LEGAL
                    SettingsGroupCard(title = "DATOS Y LEGAL") {
                        SettingsNavigationRow(
                            icon = Icons.Default.Assessment,
                            title = "Exportar Historial (CSV)",
                            subtitle = "Portabilidad clínica Art. 20 RGPD",
                            onClick = onExportCsv
                        )

                        SettingsDivider()

                        // Fila adaptable de 3 chips regulatorios
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Marco regulatorio",
                                fontSize = 11.5.sp,
                                color = colors.textMuted
                            )
                            if (responsive.isLargeFont || responsive.isNarrowPhone) {
                                @OptIn(ExperimentalLayoutApi::class)
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SettingsLegalChip(
                                        label = "Descargo MDR",
                                        onClick = { activeLegalNotice = LegalNoticeType.MEDICAL_DISCLAIMER }
                                    )
                                    SettingsLegalChip(
                                        label = "Marcas",
                                        onClick = { activeLegalNotice = LegalNoticeType.TRADEMARKS }
                                    )
                                    SettingsLegalChip(
                                        label = "RGPD",
                                        onClick = { activeLegalNotice = LegalNoticeType.PRIVACY_GDPR }
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SettingsLegalChip(
                                        label = "Descargo MDR",
                                        onClick = { activeLegalNotice = LegalNoticeType.MEDICAL_DISCLAIMER },
                                        modifier = Modifier.weight(1.25f)
                                    )
                                    SettingsLegalChip(
                                        label = "Marcas",
                                        onClick = { activeLegalNotice = LegalNoticeType.TRADEMARKS },
                                        modifier = Modifier.weight(0.9f)
                                    )
                                    SettingsLegalChip(
                                        label = "RGPD",
                                        onClick = { activeLegalNotice = LegalNoticeType.PRIVACY_GDPR },
                                        modifier = Modifier.weight(0.85f)
                                    )
                                }
                            }
                        }
                    }

                    // 4. SESION Y BORRADO DE DATOS
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.urgentCrimson.copy(alpha = if (colors.isDark) 0.10f else 0.06f))
                                .border(1.dp, colors.urgentCrimson.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                .clickable(onClick = onLogout)
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = null,
                                    tint = colors.urgentCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Cerrar Sesión",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.urgentCrimson
                                )
                            }
                        }

                        TextButton(
                            onClick = { activeLegalNotice = LegalNoticeType.DELETE_CONFIRMATION },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Borrar todos los datos locales (Art. 17 RGPD)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.lowCoral,
                                textAlign = TextAlign.Center
                            )
                        }

                        Text(
                            text = "Visualizador secundario pasivo. No es un dispositivo médico ni sustituye al lector oficial ni a la consulta profesional.",
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            color = colors.textMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                        )

                        Text(
                            text = "OpenGluco v$currentAppVersion",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    // Dialogos Legales y confirmacion de borrado Art. 17 RGPD
    if (activeLegalNotice != LegalNoticeType.NONE) {
        LegalNoticeDialog(
            type = activeLegalNotice,
            onDismiss = { activeLegalNotice = LegalNoticeType.NONE },
            onConfirmDelete = {
                activeLegalNotice = LegalNoticeType.NONE
                onRequestDeleteData()
            }
        )
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ClinicalTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = colors.textMuted,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surfaceSubtle)
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsUnitSegmentedRow(
    currentUnit: GlucoseUnit,
    onSelectUnit: (GlucoseUnit) -> Unit
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    val unitPill = @Composable {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colors.surfaceElevated)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            listOf(GlucoseUnit.MGDL, GlucoseUnit.MMOL).forEach { unitOption ->
                val selected = currentUnit == unitOption
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) colors.mint else Color.Transparent)
                        .clickable { onSelectUnit(unitOption) }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = unitOption.label,
                        fontSize = responsive.clampedSp(11f, maxScale = 1.15f),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        color = if (selected) {
                            if (colors.isDark) Color.Black else Color.White
                        } else {
                            colors.textMuted
                        }
                    )
                }
            }
        }
    }

    if (responsive.isExtraLargeFont || responsive.isNarrowPhone) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Unidad",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (currentUnit == GlucoseUnit.MGDL) "Miligramos por decilitro" else "Milimoles por litro",
                        fontSize = 11.sp,
                        color = colors.textMuted
                    )
                }
            }
            Box(modifier = Modifier.padding(start = 31.dp)) {
                unitPill()
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Unidad",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Text(
                    text = if (currentUnit == GlucoseUnit.MGDL) "Miligramos por decilitro" else "Milimoles por litro",
                    fontSize = 11.sp,
                    color = colors.textMuted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            unitPill()
        }
    }
}

@Composable
private fun SettingsLegalChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceElevated)
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp, horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = responsive.clampedSp(11f, maxScale = 1.15f),
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = ClinicalTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = colors.textMuted
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = if (colors.isDark) Color.Black else Color.White,
                checkedTrackColor = colors.mint,
                uncheckedThumbColor = colors.textSecondary,
                uncheckedTrackColor = colors.surfaceElevated
            )
        )
    }
}

@Composable
private fun SettingsValueRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    value: String,
    valueColor: Color? = null,
    onClick: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val resolvedValueColor = valueColor ?: colors.mint
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = colors.textMuted
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        val responsiveRow = ClinicalTheme.responsive
        Text(
            text = value,
            fontSize = responsiveRow.clampedSp(12f, maxScale = 1.15f),
            fontWeight = FontWeight.Bold,
            color = resolvedValueColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "›",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textMuted
        )
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    badge: String? = null,
    badgeColor: Color? = null,
    titleColor: Color? = null,
    onClick: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val responsiveRow = ClinicalTheme.responsive
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = titleColor ?: colors.textSecondary,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor ?: colors.textPrimary
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = colors.textMuted
                )
            }
        }
        if (badge != null) {
            Spacer(modifier = Modifier.width(8.dp))
            val bg = badgeColor ?: colors.mint
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(bg.copy(alpha = 0.16f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = badge,
                    fontSize = responsiveRow.clampedSp(10.5f, maxScale = 1.15f),
                    fontWeight = FontWeight.Bold,
                    color = bg,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = "›",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textMuted
        )
    }
}

@Composable
private fun SettingsDivider() {
    val colors = ClinicalTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(colors.hairlineDivider)
    )
}

@Composable
fun DailyStatItem(
    title: String,
    value: String,
    unit: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    val isNarrow = responsive.isNarrowPhone

    val titleSp = responsive.clampedSp(if (isNarrow) 9.5f else 11f, maxScale = 1.25f)
    val valueSp = responsive.clampedSp(if (isNarrow) 13.5f else 16f, maxScale = 1.25f)
    val unitSp = responsive.clampedSp(if (isNarrow) 8.5f else 10f, maxScale = 1.25f)

    Box(
        modifier = modifier
            .padding(horizontal = if (isNarrow) 1.5.dp else 3.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceOrb)
            .border(1.dp, colors.surfaceBorder, RoundedCornerShape(12.dp))
            .padding(vertical = if (isNarrow) 8.dp else 10.dp, horizontal = if (isNarrow) 4.dp else 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                fontSize = titleSp,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(if (isNarrow) 2.dp else 4.dp))
            Text(
                text = value,
                fontSize = valueSp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = unit,
                fontSize = unitSp,
                color = colors.textMuted,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

private fun formatChartTime(raw: String?): String {
    if (raw.isNullOrBlank()) return "--:--"
    val epoch = com.example.opengluco.core.model.FastDateParser.parseEpoch(raw)
    if (epoch > 0L) {
        return com.example.opengluco.core.model.FastDateParser.formatDisplayTime(epoch)
    }
    if (raw.contains(":")) {
        val parts = raw.split(" ")
        val timePart = parts.find { it.contains(":") } ?: raw
        val timeTokens = timePart.split(":")
        if (timeTokens.size >= 2) {
            val h = timeTokens[0].padStart(2, '0')
            val m = timeTokens[1].padStart(2, '0')
            return "$h:$m"
        }
    }
    return raw
}

@Composable
fun MobileGlucoseChart(
    history: List<GlucoseMeasurement>,
    timeframe: DashboardTimeframe = DashboardTimeframe.H8,
    targetLow: Int = 70,
    targetHigh: Int = 180,
    alarms: List<GlucoseAlarm> = emptyList(),
    unit: GlucoseUnit = GlucoseUnit.MGDL,
    eventMarkers: List<GlucoseEventMarker> = emptyList(),
    onScrubChanged: (GlucoseMeasurement?) -> Unit = {},
    onAddEvent: (Long, GlucoseEventType, String?) -> Unit = { _, _, _ -> },
    onDeleteEvent: (GlucoseEventMarker) -> Unit = {},
    addNoteRequest: Int = 0,
    viewNotesRequest: Int = 0,
    modifier: Modifier = Modifier
) {
    val colors = ClinicalTheme.colors
    val haptic = LocalHapticFeedback.current

    // Agrupar lecturas en ventanas alineadas de 10 minutos (media aritmetica por ventana,
    // preservando exacta la ultima lectura en vivo) para eliminar dientes de sierra del muestreo 1 min.
    val validMeasurements = remember(history) {
        com.example.opengluco.core.model.CgmCurveSmoother.aggregateByTimeWindow(
            readings = history,
            windowMs = com.example.opengluco.core.model.CgmCurveSmoother.DEFAULT_CHART_WINDOW_MS,
            preserveLatestExact = true
        )
    }

    if (validMeasurements.size < 2) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.surfaceSubtle),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Recibiendo telemetría del sensor...",
                fontSize = 12.sp,
                color = colors.textSecondary
            )
        }
        return
    }

    var isInteracting by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var lastNoteIndex by remember { mutableStateOf<Int?>(null) }
    var activePointXPx by remember { mutableStateOf(0f) }
    var showAddEventDialog by remember { mutableStateOf(false) }
    var showEventListDialog by remember { mutableStateOf(false) }
    var pendingDeleteEvent by remember { mutableStateOf<GlucoseEventMarker?>(null) }
    var selectedEventType by remember { mutableStateOf(GlucoseEventType.MEAL) }
    var eventNote by remember { mutableStateOf("") }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val plotLeftPx = with(density) { 42.dp.toPx() }
    val plotRightPx = with(density) { 12.dp.toPx() }
    val minLabelSpacingPx = with(density) { 14.dp.toPx() }

    val reusableSegmentFill = remember { Path() }
    val reusableSegmentStroke = remember { Path() }

    val axisTextPaint = remember(colors.textMuted, density) {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.textMuted.toArgb()
            textSize = with(density) { 10.5.sp.toPx() }
            textAlign = android.graphics.Paint.Align.LEFT
        }
    }
    val targetLevelPaint = remember(colors.mint, density) {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.mint.toArgb()
            textSize = with(density) { 10.5.sp.toPx() }
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            textAlign = android.graphics.Paint.Align.LEFT
        }
    }

    val splineCache = remember {
        object {
            var lastWidth = 0f
            var lastHeight = 0f
            var lastMeasurements: List<GlucoseMeasurement>? = null
            var points: List<Offset> = emptyList()
            var splineSegments: List<com.example.opengluco.core.model.CgmCurveSmoother.CubicBezierSegment> = emptyList()
        }
    }

    LaunchedEffect(addNoteRequest) {
        if (addNoteRequest > 0) {
            eventNote = ""
            showAddEventDialog = true
        }
    }
    LaunchedEffect(viewNotesRequest) {
        if (viewNotesRequest > 0) showEventListDialog = true
    }

    val activeIndex = selectedIndex?.coerceIn(0, validMeasurements.size - 1) ?: (validMeasurements.size - 1)
    val noteIndex = (selectedIndex ?: lastNoteIndex)?.coerceIn(0, validMeasurements.size - 1) ?: (validMeasurements.size - 1)

    LaunchedEffect(timeframe, validMeasurements.lastOrNull()?.getEpochMillis()) {
        selectedIndex = null
        isInteracting = false
        onScrubChanged(null)
    }

    val activeMeasurement = validMeasurements[activeIndex]
    val noteMeasurement = validMeasurements[noteIndex]
    val activeValue = activeMeasurement.numericValue
    val activeStatusColor = getGlucoseValueColor(activeValue, targetLow, targetHigh, alarms, colors)

    val minVal = remember(validMeasurements, alarms) {
        var min = 60.0
        for (i in validMeasurements.indices) {
            val v = validMeasurements[i].numericValue
            if (v < min) min = v
        }
        for (i in alarms.indices) {
            val a = alarms[i]
            if (a.enabled && a.thresholdMgDl < min) min = a.thresholdMgDl.toDouble()
        }
        min.coerceAtMost(50.0).toFloat()
    }
    val maxVal = remember(validMeasurements, alarms) {
        var max = 200.0
        for (i in validMeasurements.indices) {
            val v = validMeasurements[i].numericValue
            if (v > max) max = v
        }
        for (i in alarms.indices) {
            val a = alarms[i]
            if (a.enabled && a.thresholdMgDl > max) max = a.thresholdMgDl.toDouble()
        }
        max.coerceAtLeast(220.0).toFloat()
    }
    val valRange = remember(minVal, maxVal) {
        (maxVal - minVal).coerceAtLeast(40f)
    }

    val maxTime = remember(validMeasurements) {
        val lastTs = validMeasurements.lastOrNull()?.getEpochMillis() ?: 0L
        if (lastTs > 0) lastTs else System.currentTimeMillis()
    }
    val minTime = remember(maxTime, timeframe) {
        maxTime - (timeframe.hours * 3600 * 1000L)
    }
    val timeSpan = remember(maxTime, minTime) {
        (maxTime - minTime).coerceAtLeast(60_000L)
    }
    val visibleEventMarkers = remember(eventMarkers, minTime, maxTime) {
        eventMarkers.filter { it.timestampMs in minTime..maxTime }.sortedBy { it.timestampMs }
    }

    val formattedTime = remember(activeMeasurement.timestamp, activeMeasurement.factoryTimestamp) {
        val raw = activeMeasurement.timestamp?.takeIf { it.isNotBlank() }
            ?: activeMeasurement.factoryTimestamp?.takeIf { it.isNotBlank() }
        formatChartTime(raw)
    }
    val noteFormattedTime = remember(noteMeasurement.timestamp, noteMeasurement.factoryTimestamp) {
        val raw = noteMeasurement.timestamp?.takeIf { it.isNotBlank() }
            ?: noteMeasurement.factoryTimestamp?.takeIf { it.isNotBlank() }
        formatChartTime(raw)
    }

    val responsive = ClinicalTheme.responsive
    val formattedValue = activeMeasurement.getFormattedValue(isMmol = unit == GlucoseUnit.MMOL) + " " + unit.label
    val noteFormattedValue = noteMeasurement.getFormattedValue(isMmol = unit == GlucoseUnit.MMOL) + " " + unit.label

    val uniqueAxisLevels = remember(minVal, maxVal, valRange, targetLow, targetHigh) {
        val axisStep = if (valRange > 350f) 100f else 50f
        val axisLevels = mutableListOf<Float>()
        var axisValue = kotlin.math.ceil(minVal / axisStep) * axisStep
        while (axisValue <= maxVal && axisLevels.size < 20) {
            axisLevels += axisValue
            axisValue += axisStep
        }
        if (targetLow.toFloat() in minVal..maxVal) axisLevels += targetLow.toFloat()
        if (targetHigh.toFloat() in minVal..maxVal) axisLevels += targetHigh.toFloat()
        axisLevels.distinct().sorted()
    }
    val enabledAlarms = remember(alarms) { alarms.filter { it.enabled } }
    val fillAlpha = if (colors.isDark) 0.28f else 0.18f
    val colorListCache = remember(fillAlpha) { HashMap<Color, List<Color>>(8) }

    val startTimeLabel = remember(minTime) {
        com.example.opengluco.core.model.FastDateParser.formatDisplayTime(minTime)
    }
    val midTimeLabel = remember(minTime, maxTime) {
        com.example.opengluco.core.model.FastDateParser.formatDisplayTime((minTime + maxTime) / 2L)
    }
    val endTimeLabel = remember(maxTime) {
        com.example.opengluco.core.model.FastDateParser.formatDisplayTime(maxTime)
    }

    val canvasHeight = when {
        responsive.heightClass == com.example.opengluco.mobile.ui.theme.WindowHeightClass.COMPACT -> 140.dp
        responsive.widthClass != com.example.opengluco.mobile.ui.theme.WindowWidthClass.COMPACT -> 200.dp
        else -> 192.dp
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Cabecera discreta de unidad sobre el eje Y numerico
            Text(
                text = unit.label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textMuted,
                modifier = Modifier.padding(start = 6.dp, bottom = 2.dp)
            )

            // Contenedor con Canvas y pop-up clinico flotante de scrubbing
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val maxWidthPx = with(density) { maxWidth.toPx() }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(canvasHeight)
                        .padding(top = 18.dp, bottom = 4.dp)
                        .pointerInput(validMeasurements.size, timeframe) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                isInteracting = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val calcIndex = { xPos: Float ->
                                    if (validMeasurements.isNotEmpty()) {
                                        val plotWidth = (size.width.toFloat() - plotLeftPx - plotRightPx).coerceAtLeast(1f)
                                        val targetEpoch = minTime + (((xPos - plotLeftPx) / plotWidth).coerceIn(0f, 1f) * timeSpan).toLong()
                                        var low = 0
                                        var high = validMeasurements.size - 1
                                        while (low <= high) {
                                            val mid = (low + high) ushr 1
                                            val midEpoch = validMeasurements[mid].getEpochMillis()
                                            when {
                                                midEpoch < targetEpoch -> low = mid + 1
                                                midEpoch > targetEpoch -> high = mid - 1
                                                else -> { low = mid; high = mid - 1 }
                                            }
                                        }
                                        val cand1 = (low - 1).coerceIn(0, validMeasurements.size - 1)
                                        val cand2 = low.coerceIn(0, validMeasurements.size - 1)
                                        val diff1 = kotlin.math.abs(validMeasurements[cand1].getEpochMillis() - targetEpoch)
                                        val diff2 = kotlin.math.abs(validMeasurements[cand2].getEpochMillis() - targetEpoch)
                                        if (diff1 <= diff2) cand1 else cand2
                                    } else 0
                                }
                                var lastIdx = calcIndex(down.position.x)
                                selectedIndex = lastIdx
                                lastNoteIndex = lastIdx
                                onScrubChanged(validMeasurements[lastIdx])

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        break
                                    }
                                    change.consume()
                                    val currentIdx = calcIndex(change.position.x)
                                    if (currentIdx != lastIdx) {
                                        lastIdx = currentIdx
                                        selectedIndex = currentIdx
                                        lastNoteIndex = currentIdx
                                        onScrubChanged(validMeasurements[currentIdx])
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                                isInteracting = false
                                selectedIndex = null
                                onScrubChanged(null)
                            }
                        }
                ) {
                    val width = size.width
                    val height = size.height
                    val plotLeft = plotLeftPx.coerceIn(0f, width * 0.28f)
                    val plotRight = (width - plotRightPx).coerceAtLeast(plotLeft + 1f)
                    val plotWidth = (plotRight - plotLeft).coerceAtLeast(1f)
                    val totalPoints = validMeasurements.size
                    val stepX = if (totalPoints > 1) plotWidth / (totalPoints - 1).toFloat() else 1f

                    val yTargetHigh = height - ((targetHigh - minVal) / valRange * height).coerceIn(0f, height)
                    val yTargetLow = height - ((targetLow - minVal) / valRange * height).coerceIn(0f, height)

                    // 1. Banda sombreada sutil de rango objetivo (70 - 180 mg/dL)
                    val bandTop = minOf(yTargetHigh, yTargetLow)
                    val bandHeight = (maxOf(yTargetHigh, yTargetLow) - bandTop).coerceAtLeast(0f)
                    drawRect(
                        color = colors.mint.copy(alpha = if (colors.isDark) 0.055f else 0.075f),
                        topLeft = Offset(plotLeft, bandTop),
                        size = androidx.compose.ui.geometry.Size(plotWidth, bandHeight)
                    )

                    // 2. Numeros de nivel de azucar en el eje Y (priorizando targetLow/targetHigh y evitando solapamientos)
                    val drawnLabelYs = ArrayList<Float>(uniqueAxisLevels.size)
                    val prioritizedLevels = uniqueAxisLevels.sortedByDescending {
                        it == targetLow.toFloat() || it == targetHigh.toFloat()
                    }
                    prioritizedLevels.forEach { level ->
                        val y = height - ((level - minVal) / valRange * height).coerceIn(0f, height)
                        val isTarget = level == targetLow.toFloat() || level == targetHigh.toFloat()
                        if (!isTarget) {
                            drawLine(
                                color = colors.hairlineDivider.copy(alpha = 0.7f),
                                start = Offset(plotLeft, y),
                                end = Offset(plotRight, y),
                                strokeWidth = 0.7.dp.toPx()
                            )
                        }
                        val tooClose = drawnLabelYs.any { kotlin.math.abs(it - y) < minLabelSpacingPx }
                        if (!tooClose) {
                            drawnLabelYs.add(y)
                            val levelPaint = if (isTarget) targetLevelPaint else axisTextPaint
                            val label = if (unit == GlucoseUnit.MMOL) {
                                String.format(Locale.US, "%.1f", level / 18.0182)
                            } else {
                                level.toInt().toString()
                            }
                            val textY = (y + levelPaint.textSize / 3f).coerceIn(levelPaint.textSize, height)
                            drawContext.canvas.nativeCanvas.drawText(label, 6.dp.toPx(), textY, levelPaint)
                        }
                    }

                    // Lineas discontinuas de limites objetivo
                    drawLine(
                        color = colors.mint.copy(alpha = 0.35f),
                        start = Offset(plotLeft, yTargetHigh),
                        end = Offset(plotRight, yTargetHigh),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    )
                    drawLine(
                        color = colors.mint.copy(alpha = 0.35f),
                        start = Offset(plotLeft, yTargetLow),
                        end = Offset(plotRight, yTargetLow),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    )

                    // 3. Lineas de Alarmas Activas Configuradas
                    for (alarm in enabledAlarms) {
                        val threshold = alarm.thresholdMgDl.toFloat()
                        val yAlarm = height - ((threshold - minVal) / valRange * height).coerceIn(0f, height)
                        val alarmColor = when (alarm.severity) {
                            AlarmSeverity.URGENT -> colors.urgentCrimson
                            AlarmSeverity.ALERT -> if (alarm.type == AlarmType.LOW) colors.highAmber else colors.veryHighOrange
                            AlarmSeverity.INFORMATIVE -> colors.arcticCyan
                        }

                        drawLine(
                            color = alarmColor.copy(alpha = 0.78f),
                            start = Offset(plotLeft, yAlarm),
                            end = Offset(plotRight, yAlarm),
                            strokeWidth = 1.3.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )
                    }

                    // Calcular coordenadas proporcionales al tiempo con cache
                    if (splineCache.lastWidth != width || splineCache.lastHeight != height || splineCache.lastMeasurements !== validMeasurements) {
                        splineCache.lastWidth = width
                        splineCache.lastHeight = height
                        splineCache.lastMeasurements = validMeasurements
                        val pts = ArrayList<Offset>(totalPoints)
                        val xs = FloatArray(totalPoints)
                        val ys = FloatArray(totalPoints)
                        for (index in validMeasurements.indices) {
                            val measurement = validMeasurements[index]
                            val mEpoch = measurement.getEpochMillis()
                            val x = if (mEpoch > 0) {
                                val frac = ((mEpoch - minTime).toFloat() / timeSpan.toFloat()).coerceIn(0f, 1f)
                                plotLeft + frac * plotWidth
                            } else {
                                if (totalPoints > 1) (plotLeft + index * stepX) else plotLeft + plotWidth / 2f
                            }
                            val y = height - ((measurement.numericValue.toFloat() - minVal) / valRange * height).coerceIn(0f, height)
                            pts.add(Offset(x, y))
                            xs[index] = x
                            ys[index] = y
                        }
                        splineCache.points = pts
                        splineCache.splineSegments = com.example.opengluco.core.model.CgmCurveSmoother.computeCatmullRomSpline(xs, ys, tension = 0.25f)
                    }
                    val points = splineCache.points
                    val splineSegments = splineCache.splineSegments

                    fun getLevelColor(valMg: Double): Color = getGlucoseValueColor(valMg, targetLow, targetHigh, alarms, colors)

                    // Marcadores de eventos (comidas, actividad, etc.)
                    visibleEventMarkers.forEach { marker ->
                        val x = plotLeft + (((marker.timestampMs - minTime).toFloat() / timeSpan.toFloat()).coerceIn(0f, 1f) * plotWidth)
                        val markerColor = when (marker.type) {
                            GlucoseEventType.MEAL -> colors.arcticCyan
                            GlucoseEventType.ACTIVITY -> colors.mint
                            GlucoseEventType.ILLNESS -> colors.highAmber
                            GlucoseEventType.SENSOR_CHANGE -> colors.textSecondary
                        }
                        drawLine(
                            color = markerColor.copy(alpha = 0.70f),
                            start = Offset(x, 0f),
                            end = Offset(x, height),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 4f), 0f)
                        )
                        drawCircle(color = markerColor, radius = 3.2.dp.toPx(), center = Offset(x, 4.dp.toPx()))
                    }

                    // 4. Sombreado degradado bajo la curva Catmull-Rom
                    for (i in splineSegments.indices) {
                        val seg = splineSegments[i]
                        val v0 = validMeasurements[i].numericValue
                        val v1 = validMeasurements[i + 1].numericValue
                        val midVal = (v0 + v1) / 2.0
                        val segmentColor = getLevelColor(midVal)

                        reusableSegmentFill.reset()
                        reusableSegmentFill.moveTo(seg.startX, height)
                        reusableSegmentFill.lineTo(seg.startX, seg.startY)
                        reusableSegmentFill.cubicTo(seg.cp1X, seg.cp1Y, seg.cp2X, seg.cp2Y, seg.endX, seg.endY)
                        reusableSegmentFill.lineTo(seg.endX, height)
                        reusableSegmentFill.close()

                        val gradColors = colorListCache.getOrPut(segmentColor) {
                            listOf(segmentColor.copy(alpha = fillAlpha), Color.Transparent)
                        }
                        val fillBrush = Brush.verticalGradient(
                            colors = gradColors,
                            startY = minOf(seg.startY, seg.endY),
                            endY = height
                        )

                        drawPath(
                            path = reusableSegmentFill,
                            brush = fillBrush
                        )
                    }

                    // 5. Trazo suave Catmull-Rom coloreado por nivel clinico
                    val curveStrokeStyle = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                    for (i in splineSegments.indices) {
                        val seg = splineSegments[i]
                        val v0 = validMeasurements[i].numericValue
                        val v1 = validMeasurements[i + 1].numericValue
                        val midVal = (v0 + v1) / 2.0
                        val segmentColor = getLevelColor(midVal)

                        reusableSegmentStroke.reset()
                        reusableSegmentStroke.moveTo(seg.startX, seg.startY)
                        reusableSegmentStroke.cubicTo(seg.cp1X, seg.cp1Y, seg.cp2X, seg.cp2Y, seg.endX, seg.endY)

                        drawPath(
                            path = reusableSegmentStroke,
                            color = segmentColor,
                            style = curveStrokeStyle
                        )
                    }

                    // 6. Linea guia vertical discontinua al frotar (scrubbing)
                    val activePoint = points[activeIndex]
                    activePointXPx = activePoint.x
                    if (isInteracting) {
                        drawLine(
                            color = activeStatusColor.copy(alpha = 0.72f),
                            start = Offset(activePoint.x, 0f),
                            end = Offset(activePoint.x, height),
                            strokeWidth = 1.3.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
                        )
                    }

                    // 7. Bolita interactiva (scrubber) con halo clinico
                    drawCircle(
                        color = activeStatusColor.copy(alpha = 0.25f),
                        radius = if (isInteracting) 10.dp.toPx() else 7.5.dp.toPx(),
                        center = activePoint
                    )
                    drawCircle(
                        color = activeStatusColor,
                        radius = 4.6.dp.toPx(),
                        center = activePoint
                    )
                    drawCircle(
                        color = colors.background,
                        radius = 4.6.dp.toPx(),
                        center = activePoint,
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                }

                // Pop-up flotante clinico con valor y hora 24h durante el scrubbing
                if (isInteracting) {
                    val tooltipHalfPx = with(density) { 68.dp.toPx() }
                    val clampedX = activePointXPx.coerceIn(tooltipHalfPx, (maxWidthPx - tooltipHalfPx).coerceAtLeast(tooltipHalfPx))
                    Box(
                        modifier = Modifier
                            .offset { IntOffset((clampedX - tooltipHalfPx).roundToInt(), 0) }
                            .widthIn(min = 128.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surfaceSubtle.copy(alpha = 0.95f))
                            .border(1.dp, activeStatusColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$formattedValue · $formattedTime",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = activeStatusColor,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 8. Eje X en formato 24 horas exacto (HH:mm)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 42.dp, end = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = startTimeLabel,
                    fontSize = 10.sp,
                    color = colors.textMuted
                )
                Text(
                    text = midTimeLabel,
                    fontSize = 10.sp,
                    color = colors.textMuted
                )
                Text(
                    text = endTimeLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary
                )
            }
        }

        if (showAddEventDialog) {
            GlucoseEventEditorDialog(
                measurementTime = noteFormattedTime,
                glucoseValue = noteFormattedValue,
                canSave = noteMeasurement.getEpochMillis() > 0L,
                selectedType = selectedEventType,
                note = eventNote,
                onTypeSelected = { selectedEventType = it },
                onNoteChanged = { eventNote = it },
                onSave = {
                    val epoch = noteMeasurement.getEpochMillis()
                    if (epoch > 0L) onAddEvent(epoch, selectedEventType, eventNote.trim().takeIf { it.isNotBlank() })
                    showAddEventDialog = false
                },
                onDismiss = { showAddEventDialog = false }
            )
        }

        if (showEventListDialog) {
            GlucoseEventListDialog(
                markers = eventMarkers,
                onAddNote = {
                    showEventListDialog = false
                    eventNote = ""
                    showAddEventDialog = true
                },
                onDelete = { pendingDeleteEvent = it },
                onDismiss = { showEventListDialog = false }
            )
        }

        pendingDeleteEvent?.let { marker ->
            GlucoseEventDeleteDialog(
                marker = marker,
                onConfirm = {
                    onDeleteEvent(marker)
                    pendingDeleteEvent = null
                },
                onDismiss = { pendingDeleteEvent = null }
            )
        }
    }
}

// =========================================================================================
// COMPONENTES MODULARES RESPONSIVOS DEL DASHBOARD
// =========================================================================================

@Composable
private fun DashboardClinicalErrorBanner(
    clinicalError: ClinicalErrorType,
    onReconnect: () -> Unit,
    onRetry: () -> Unit
) {
    val colors = ClinicalTheme.colors
    when (clinicalError) {
        is ClinicalErrorType.AuthExpired -> {
            UnifiedBannerStrip(
                accentColor = colors.urgentCrimson,
                icon = Icons.Default.LockReset,
                title = "Sesión caducada",
                subtitle = "Tus credenciales de LibreLinkUp han expirado. Vuelve a iniciar sesión.",
                actionLabel = "Reconectar",
                onAction = onReconnect
            )
        }
        is ClinicalErrorType.NetworkError -> {
            UnifiedBannerStrip(
                accentColor = colors.highAmber,
                icon = Icons.Default.CloudOff,
                title = "Sin conexión",
                subtitle = "Mostrando lecturas locales almacenadas en el dispositivo.",
                actionLabel = "Reintentar",
                onAction = onRetry
            )
        }
        is ClinicalErrorType.NoPatients -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surfaceSubtle)
                    .border(1.dp, colors.hairlineDivider, RoundedCornerShape(20.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.mint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonOff,
                        contentDescription = null,
                        tint = colors.mint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = "Sin pacientes vinculados",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = colors.textPrimary
                )
                Text(
                    text = "Esta cuenta de LibreLinkUp no tiene pacientes asignados. Comparte la glucosa desde la app FreeStyle Libre del paciente a este correo.",
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.mint,
                        contentColor = if (colors.isDark) Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Comprobar de nuevo", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        is ClinicalErrorType.NoSensor -> {
            UnifiedBannerStrip(
                accentColor = colors.mint,
                icon = Icons.Default.Sensors,
                title = "Sin sensor activo",
                subtitle = "No hay un sensor FreeStyle Libre iniciado o vinculado en esta cuenta.",
                actionLabel = "Actualizar",
                onAction = onRetry
            )
        }
        is ClinicalErrorType.SensorExpired -> {
            UnifiedBannerStrip(
                accentColor = colors.urgentCrimson,
                icon = Icons.Default.WarningAmber,
                title = "Sensor expirado",
                subtitle = "El sensor FreeStyle Libre ha finalizado su periodo de vida útil.",
                actionLabel = "Comprobar",
                onAction = onRetry
            )
        }
        is ClinicalErrorType.SensorWarmingUp -> {
            UnifiedBannerStrip(
                accentColor = colors.highAmber,
                icon = Icons.Default.AccessTime,
                title = "Sensor en calentamiento",
                subtitle = "Lecturas disponibles en aprox. ${clinicalError.remainingMinutes} min.",
                actionLabel = "Refrescar",
                onAction = onRetry
            )
        }
        else -> {}
    }
}

@Composable
private fun UnifiedBannerStrip(
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    val colors = ClinicalTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(accentColor.copy(alpha = if (colors.isDark) 0.12f else 0.09f))
            .border(1.dp, accentColor.copy(alpha = 0.36f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = accentColor
            )
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                color = colors.textSecondary,
                lineHeight = 15.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(accentColor)
                .clickable(onClick = onAction)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = actionLabel,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (accentColor == colors.urgentCrimson) Color.White else if (colors.isDark) Color.Black else Color.White
            )
        }
    }
}

@Composable
private fun AmbientClinicalWash(
    washColor: Color,
    isDark: Boolean,
    height: androidx.compose.ui.unit.Dp = 420.dp,
    modifier: Modifier = Modifier
) {
    val topAlpha = if (isDark) 0.28f else 0.20f
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val radius = maxOf(size.width, size.height) * 0.98f
        val brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to washColor.copy(alpha = topAlpha),
                0.38f to washColor.copy(alpha = topAlpha * 0.56f),
                0.72f to washColor.copy(alpha = topAlpha * 0.16f),
                0.96f to Color.Transparent,
                1.0f to Color.Transparent
            ),
            center = Offset(size.width / 2f, size.height * 0.06f),
            radius = radius
        )
        drawRect(brush = brush)
    }
}

private fun clinicalStatusLabel(
    valueMgDl: Double,
    targetLow: Int,
    targetHigh: Int,
    isStale: Boolean,
    isSensorActive: Boolean
): String {
    return when {
        !isSensorActive -> "Sin sensor"
        isStale || valueMgDl <= 0.0 -> "Desactualizado"
        valueMgDl <= 55.0 -> "Urgente bajo"
        valueMgDl < targetLow -> "Bajo"
        valueMgDl >= 250.0 -> "Muy alto"
        valueMgDl > targetHigh -> "Alto"
        else -> "En rango"
    }
}

@Composable
private fun DashboardHeroSection(
    currentMeasurement: GlucoseMeasurement?,
    scrubbedMeasurement: GlucoseMeasurement?,
    unit: GlucoseUnit,
    targetLow: Int,
    targetHigh: Int,
    configuredAlarms: List<GlucoseAlarm>,
    sensorModel: String,
    sensorDays: Int,
    isSensorActive: Boolean = true,
    isStale: Boolean = false,
    onSensorClick: () -> Unit = {}
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    val isScrubbing = scrubbedMeasurement != null
    val activeMeasurement = scrubbedMeasurement ?: currentMeasurement
    val effectiveStale = !isScrubbing && (isStale || !isSensorActive || currentMeasurement == null || currentMeasurement.isStale())

    val activeValue = activeMeasurement?.numericValue ?: 0.0
    val statusColor = if (!effectiveStale && activeValue > 0.0) {
        getGlucoseValueColor(activeValue, targetLow, targetHigh, configuredAlarms, colors)
    } else {
        colors.textMuted
    }

    val formattedVal = activeMeasurement?.getFormattedValue(isMmol = unit == GlucoseUnit.MMOL) ?: "--"
    val trendSymbol = activeMeasurement?.trendSymbol ?: "--"
    val trendLabel = when {
        activeMeasurement == null -> "Sin datos"
        !isSensorActive && !isScrubbing -> "Sin sensor"
        effectiveStale -> "Desactualizado"
        else -> activeMeasurement.trendText ?: "Estable"
    }
    val statusWord = clinicalStatusLabel(
        valueMgDl = activeValue,
        targetLow = targetLow,
        targetHigh = targetHigh,
        isStale = effectiveStale,
        isSensorActive = if (isScrubbing) true else isSensorActive
    )

    val formattedTime = activeMeasurement?.getEpochMillis()?.takeIf { it > 0L }?.let { epoch ->
        com.example.opengluco.core.model.FastDateParser.formatDisplayTime(epoch)
    } ?: formatChartTime(activeMeasurement?.timestamp ?: activeMeasurement?.factoryTimestamp)

    val modeTimeText = when {
        isScrubbing -> "Historial · $formattedTime"
        effectiveStale -> "Última · $formattedTime"
        else -> "En vivo · $formattedTime"
    }

    val shortSensorModel = sensorModel.replace("FreeStyle ", "").ifBlank { "Libre" }
    val sensorPillColor = when {
        !isSensorActive || sensorDays <= 0 -> colors.textSecondary
        sensorDays <= 2 -> colors.highAmber
        else -> colors.mint
    }
    val sensorPillText = if (sensorDays > 0) "$shortSensorModel · ${sensorDays}d" else "Sin sensor"

    val heroValSize = responsive.clampedSp(if (responsive.isNarrowPhone) 46f else 54f, maxScale = 1.20f)
    val arrowSize = responsive.clampedSp(if (responsive.isNarrowPhone) 26f else 30f, maxScale = 1.20f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        // Columna Izquierda: Cifra Hero + Flecha + Estado Clinico
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formattedVal,
                    fontSize = heroValSize,
                    fontWeight = FontWeight.SemiBold,
                    color = when {
                        effectiveStale -> colors.textMuted
                        isScrubbing -> statusColor
                        else -> colors.textPrimary
                    },
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = trendSymbol,
                    fontSize = arrowSize,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = unit.label,
                    fontSize = responsive.clampedSp(12f, maxScale = 1.18f),
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary,
                    maxLines = 1,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusColor.copy(alpha = if (colors.isDark) 0.22f else 0.16f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = trendLabel,
                        fontSize = responsive.clampedSp(11f, maxScale = 1.16f),
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!responsive.isNarrowPhone && !responsive.isExtraLargeFont) {
                    Text(
                        text = statusWord,
                        fontSize = responsive.clampedSp(11.5f, maxScale = 1.16f),
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Columna Derecha: Hora 24h y Pastilla Compacta del Sensor
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .widthIn(max = 165.dp)
                .padding(bottom = 2.dp)
        ) {
            Text(
                text = modeTimeText,
                fontSize = responsive.clampedSp(11.5f, maxScale = 1.16f),
                fontWeight = FontWeight.SemiBold,
                color = if (isScrubbing) statusColor else colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.surfaceElevated.copy(alpha = if (colors.isDark) 0.80f else 0.90f))
                    .border(1.dp, colors.hairlineDivider, RoundedCornerShape(50))
                    .clickable(onClick = onSensorClick)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(sensorPillColor)
                    )
                    Text(
                        text = sensorPillText,
                        fontSize = responsive.clampedSp(11f, maxScale = 1.15f),
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardChartCard(
    chartHistory: List<GlucoseMeasurement>,
    eventMarkers: List<GlucoseEventMarker>,
    selectedChartTimeframe: DashboardTimeframe,
    targetLow: Int,
    targetHigh: Int,
    configuredAlarms: List<GlucoseAlarm>,
    unit: GlucoseUnit,
    horizontalPadding: androidx.compose.ui.unit.Dp = 0.dp,
    onSelectTimeframe: (DashboardTimeframe) -> Unit,
    onScrubChanged: (GlucoseMeasurement?) -> Unit,
    onAddEvent: (Long, GlucoseEventType, String?) -> Unit,
    onDeleteEvent: (GlucoseEventMarker) -> Unit
) {
    val colors = ClinicalTheme.colors
    var addNoteRequest by remember { mutableIntStateOf(0) }
    var viewNotesRequest by remember { mutableIntStateOf(0) }

    val ascendingTimeframes = remember {
        listOf(
            DashboardTimeframe.H1,
            DashboardTimeframe.H2,
            DashboardTimeframe.H6,
            DashboardTimeframe.H8,
            DashboardTimeframe.H12,
            DashboardTimeframe.H24
        )
    }

    val rangeText = remember(targetLow, targetHigh, unit) {
        if (unit == GlucoseUnit.MMOL) {
            String.format(Locale.US, "%.1f–%.1f", targetLow / 18.0182, targetHigh / 18.0182)
        } else {
            "$targetLow–$targetHigh"
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Grafica edge-to-edge con eje Y numerico y scrubbing tactil
        MobileGlucoseChart(
            history = chartHistory,
            timeframe = selectedChartTimeframe,
            targetLow = targetLow,
            targetHigh = targetHigh,
            alarms = configuredAlarms,
            unit = unit,
            eventMarkers = eventMarkers,
            onScrubChanged = onScrubChanged,
            onAddEvent = onAddEvent,
            onDeleteEvent = onDeleteEvent,
            addNoteRequest = addNoteRequest,
            viewNotesRequest = viewNotesRequest,
            modifier = Modifier.padding(horizontal = (horizontalPadding - 6.dp).coerceAtLeast(4.dp))
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Fila adaptable de intervalos directos (1h..24h), notas y rango objetivo
        val responsiveChart = ClinicalTheme.responsive
        val timeframeChipsRow = @Composable { mod: Modifier ->
            Row(
                modifier = mod.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ascendingTimeframes.forEach { tf ->
                    val isSelected = selectedChartTimeframe == tf
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (isSelected) colors.surfaceElevated else Color.Transparent)
                            .clickable { onSelectTimeframe(tf) }
                            .padding(horizontal = 7.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tf.label,
                            fontSize = responsiveChart.clampedSp(11.5f, maxScale = 1.16f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) colors.mint else colors.textMuted,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        if (responsiveChart.isLargeFont || responsiveChart.isNarrowPhone) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                timeframeChipsRow(Modifier.fillMaxWidth())
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlucoseEventNotesMenuButton(
                        markerCount = eventMarkers.size,
                        onAddNote = { addNoteRequest += 1 },
                        onViewNotes = { viewNotesRequest += 1 }
                    )
                    Text(
                        text = rangeText,
                        fontSize = responsiveChart.clampedSp(11f, maxScale = 1.16f),
                        fontWeight = FontWeight.Medium,
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                timeframeChipsRow(Modifier.weight(1f, fill = false))

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlucoseEventNotesMenuButton(
                        markerCount = eventMarkers.size,
                        onAddNote = { addNoteRequest += 1 },
                        onViewNotes = { viewNotesRequest += 1 }
                    )
                    Text(
                        text = rangeText,
                        fontSize = responsiveChart.clampedSp(11f, maxScale = 1.16f),
                        fontWeight = FontWeight.Medium,
                        color = colors.textMuted,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardStatsCard(
    selectedPeriod: MetricPeriod,
    availableDataDays: Int,
    insufficientDataNotice: String?,
    tirPercent: Int,
    avgVal: Double,
    minVal: Double,
    maxVal: Double,
    unit: GlucoseUnit = GlucoseUnit.MGDL,
    onSelectPeriod: (MetricPeriod) -> Unit
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive

    fun formatStatGlucose(mgdl: Double): String {
        if (mgdl <= 0.0) return "--"
        return if (unit == GlucoseUnit.MMOL) {
            String.format(Locale.US, "%.1f", mgdl / 18.0182)
        } else {
            mgdl.roundToInt().toString()
        }
    }

    val hasData = insufficientDataNotice == null && (avgVal > 0.0 || tirPercent > 0)
    val tirDisplay = if (hasData) "$tirPercent%" else "--"
    val avgDisplay = if (hasData) formatStatGlucose(avgVal) else "--"
    val minDisplay = if (hasData) formatStatGlucose(minVal) else "--"
    val maxDisplay = if (hasData) formatStatGlucose(maxVal) else "--"

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cabecera + selector de periodo con indicador inferior minimalista
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MÉTRICAS",
                fontWeight = FontWeight.Bold,
                fontSize = responsive.clampedSp(11.5f, maxScale = 1.18f),
                letterSpacing = 0.8.sp,
                color = colors.textSecondary,
                maxLines = 1
            )

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricPeriod.entries.forEach { period ->
                    val isSelected = selectedPeriod == period
                    val shortLabel = when (period) {
                        MetricPeriod.DAY -> "Día"
                        MetricPeriod.WEEK -> "7d"
                        MetricPeriod.MONTH -> "30d"
                        MetricPeriod.THREE_MONTHS -> "90d"
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onSelectPeriod(period) }
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = shortLabel,
                            fontSize = responsive.clampedSp(12f, maxScale = 1.18f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) colors.textPrimary else colors.textMuted,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(if (isSelected) colors.mint else Color.Transparent)
                        )
                    }
                }
            }
        }

        if (selectedPeriod.days > 1 && availableDataDays in 1 until selectedPeriod.days) {
            val dayWord = if (availableDataDays == 1) "día" else "días"
            Text(
                text = "Basado en $availableDataDays de ${selectedPeriod.days} días disponibles ($availableDataDays $dayWord acumulados)",
                fontSize = 11.sp,
                color = colors.textMuted
            )
        }

        insufficientDataNotice?.let { notice ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceSubtle)
                    .padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Información",
                    tint = colors.highAmber,
                    modifier = Modifier.size(16.dp).padding(top = 1.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Historial insuficiente",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = notice,
                        fontSize = 11.sp,
                        color = colors.textSecondary,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        val useTwoByTwo = responsive.isLargeFont || responsive.isNarrowPhone
        if (useTwoByTwo) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MinimalStatColumn("En Rango", tirDisplay, "TIR", colors.mint, Modifier.weight(1f))
                    MinimalStatColumn("Media", avgDisplay, unit.label, colors.arcticCyan, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MinimalStatColumn("Mín", minDisplay, unit.label, colors.textPrimary, Modifier.weight(1f))
                    MinimalStatColumn("Máx", maxDisplay, unit.label, colors.textPrimary, Modifier.weight(1f))
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MinimalStatColumn("En Rango", tirDisplay, "TIR", colors.mint, Modifier.weight(1f))
                MinimalStatColumn("Media", avgDisplay, unit.label, colors.arcticCyan, Modifier.weight(1f))
                MinimalStatColumn("Mín", minDisplay, unit.label, colors.textPrimary, Modifier.weight(1f))
                MinimalStatColumn("Máx", maxDisplay, unit.label, colors.textPrimary, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MinimalStatColumn(
    label: String,
    value: String,
    unit: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = responsive.clampedSp(11f, maxScale = 1.25f),
            fontWeight = FontWeight.Medium,
            color = colors.textMuted,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = responsive.clampedSp(20f, maxScale = 1.20f),
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1
        )
        Text(
            text = unit,
            fontSize = responsive.clampedSp(10f, maxScale = 1.25f),
            color = colors.textMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun DashboardSensorCard(
    sensorModel: String,
    sensorDays: Int,
    totalWearDays: Int = 15,
    isSensorActive: Boolean,
    sensorSerial: String,
    sensorState: SensorLifecycleState = SensorLifecycleState.NoSensor,
    onClick: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val safeTotalDays = totalWearDays.coerceAtLeast(1)
    val progressFrac = (sensorDays.toFloat() / safeTotalDays.toFloat()).coerceIn(0f, 1f)

    val (statusTitle, statusColor) = when (sensorState) {
        is SensorLifecycleState.Active -> "Activo" to if (sensorDays <= 2) colors.highAmber else colors.mint
        is SensorLifecycleState.WarmingUp -> "Calentando (${sensorState.remainingMinutes} min)" to colors.highAmber
        is SensorLifecycleState.Expired -> "Caducado" to colors.lowCoral
        is SensorLifecycleState.NoSensor -> "Sin sensor" to colors.textSecondary
    }

    val daysSummary = when (sensorState) {
        is SensorLifecycleState.Active -> "$sensorDays de $safeTotalDays días restantes"
        is SensorLifecycleState.WarmingUp -> "Calentamiento activo"
        is SensorLifecycleState.Expired -> "0 días restantes"
        is SensorLifecycleState.NoSensor -> "Sin sensor vinculado"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = sensorModel,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = daysSummary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = statusColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.hairlineDivider)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (isSensorActive) progressFrac else 0f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(statusColor)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "S/N $sensorSerial",
                fontSize = 11.5.sp,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$statusTitle · Ver detalle ›",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = statusColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (!isSensorActive || sensorDays <= 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.lowCoral.copy(alpha = 0.10f))
                    .padding(10.dp)
            ) {
                Text(
                    text = "Sensor finalizado o no detectado. Si acabas de aplicar un sensor nuevo, inicia el escaneo en la aplicación oficial de FreeStyle Libre y aguarda el período de calentamiento de 60 minutos.",
                    fontSize = 11.sp,
                    color = colors.lowCoral,
                    lineHeight = 15.sp
                )
            }
        }
    }
}


