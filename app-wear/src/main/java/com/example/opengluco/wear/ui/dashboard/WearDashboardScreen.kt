package com.example.opengluco.wear.ui.dashboard

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.opengluco.wear.updater.WearApkInstaller
import com.example.opengluco.wear.updater.WearUpdatePromptActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import com.example.opengluco.core.data.GlucoseUnit
import com.example.opengluco.core.model.GlucoseMeasurement
import com.example.opengluco.wear.ui.dashboard.components.ClinicalSparklineWithSensor
import com.example.opengluco.wear.ui.dashboard.components.DetailModalType
import com.example.opengluco.wear.ui.dashboard.components.PatientSelectorChip
import com.example.opengluco.wear.ui.dashboard.components.WearStatDetailModal
import com.example.opengluco.wear.ui.settings.WearPassiveLegalFooter
import com.example.opengluco.wear.ui.theme.ClinicalArcticCyan
import com.example.opengluco.wear.ui.theme.ClinicalBackground
import com.example.opengluco.wear.ui.theme.ClinicalMint
import com.example.opengluco.wear.ui.theme.ClinicalPillSurface
import com.example.opengluco.wear.ui.theme.ClinicalSurfaceCard
import com.example.opengluco.wear.ui.theme.ClinicalTextMuted
import com.example.opengluco.wear.ui.theme.ClinicalTextPrimary
import com.example.opengluco.wear.ui.theme.ClinicalTextSecondary
import com.example.opengluco.wear.ui.theme.getClinicalStatusColor
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WearDashboardScreen(
    viewModel: WearDashboardViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScalingLazyListState()
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    var activeModal by remember { mutableStateOf(DetailModalType.NONE) }
    var pendingOtaVersion by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        pendingOtaVersion = withContext(Dispatchers.IO) {
            WearApkInstaller.getPendingUpdateVersion(context)
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is WearDashboardUiState.NeedsLogin) {
            onNavigateToLogin()
        }
    }

    val rawAmbientColor = when (val s = uiState) {
        is WearDashboardUiState.Success -> {
            val isSensorActive = if (s.sensor != null) {
                (s.sensor.getRemainingDays() ?: 0) > 0 && s.sensor.isSensorActive != false
            } else {
                s.currentMeasurement != null
            }
            val effectiveStale = s.currentMeasurement == null || s.currentMeasurement.isStale() || !isSensorActive
            val mgdl = s.currentMeasurement?.numericValue ?: 0.0
            if (!effectiveStale && mgdl > 0.0) {
                getClinicalStatusColor(mgdl, s.lowThreshold, s.highThreshold)
            } else {
                ClinicalTextMuted
            }
        }
        else -> ClinicalMint
    }

    val ambientColor by animateColorAsState(
        targetValue = rawAmbientColor,
        animationSpec = tween(durationMillis = 320),
        label = "wearAmbientWashColor"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ClinicalBackground)
    ) {
        // Sombreado ambiental clinico dinamico en la parte superior del bisel OLED
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension * 0.72f
            val brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to ambientColor.copy(alpha = 0.28f),
                    0.46f to ambientColor.copy(alpha = 0.11f),
                    0.82f to Color.Transparent,
                    1.0f to Color.Transparent
                ),
                center = Offset(size.width / 2f, size.height * 0.04f),
                radius = radius
            )
            drawRect(brush = brush)
        }

        TimeText { time() }

        when (val state = uiState) {
            is WearDashboardUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { 0.75f },
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            is WearDashboardUiState.Error -> {
                ScalingLazyColumn(
                    state = scrollState,
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    item {
                        Text(
                            text = "Error al sincronizar",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF87171),
                            textAlign = TextAlign.Center
                        )
                    }
                    item {
                        Text(
                            text = state.message,
                            fontSize = 10.sp,
                            color = ClinicalTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    item {
                        Button(
                            onClick = { viewModel.refresh() },
                            colors = ButtonDefaults.buttonColors(containerColor = ClinicalSurfaceCard),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text("Reintentar", fontSize = 11.sp)
                        }
                    }
                }
            }

            is WearDashboardUiState.Success -> {
                val validValues: List<Double> = state.graphHistory.map { it.numericValue }.filter { it > 0.0 }
                val avgVal: Double = if (validValues.isNotEmpty()) validValues.average() else 0.0
                val minVal: Double = if (validValues.isNotEmpty()) validValues.minOrNull() ?: 0.0 else 0.0
                val maxVal: Double = if (validValues.isNotEmpty()) validValues.maxOrNull() ?: 0.0 else 0.0

                val isSensorActive = if (state.sensor != null) {
                    (state.sensor.getRemainingDays() ?: 0) > 0 && state.sensor.isSensorActive != false
                } else {
                    state.currentMeasurement != null
                }
                val isStale = state.currentMeasurement == null || state.currentMeasurement.isStale() || !isSensorActive

                ScalingLazyColumn(
                    state = scrollState,
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // 0. PILDORA DE ACTUALIZACION OTA PENDIENTE (si el movil ya envio un APK verificado)
                    pendingOtaVersion?.let { otaVer ->
                        item {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 18.dp, vertical = 2.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(ClinicalMint)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        val promptIntent = Intent(context, WearUpdatePromptActivity::class.java).apply {
                                            putExtra(WearUpdatePromptActivity.EXTRA_VERSION_NAME, otaVer)
                                        }
                                        context.startActivity(promptIntent)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Instalar v$otaVer",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                        }
                    }

                    // 1. HERO LIENZO UNIFICADO: CIFRA PROTAGONISTA + FLECHA + ESTADO
                    item {
                        WearUnifiedGlucoseHero(
                            measurement = state.currentMeasurement,
                            unit = state.unit,
                            targetLow = state.lowThreshold,
                            targetHigh = state.highThreshold,
                            isSensorActive = isSensorActive,
                            isStale = isStale,
                            onGlucoseClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                activeModal = DetailModalType.GLUCOSE_STATS
                            },
                            onTrendClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                activeModal = DetailModalType.TREND_INFO
                            }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // 2. SPARKLINE MULTICOLOR CON NUMEROS EN EJE Y + PILDORA SENSOR
                    item {
                        ClinicalSparklineWithSensor(
                            history = state.graphHistory,
                            sensor = state.sensor,
                            targetLow = state.lowThreshold,
                            targetHigh = state.highThreshold,
                            unit = state.unit,
                            onSensorBadgeClick = { activeModal = DetailModalType.SENSOR_INFO }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // 3. SELECTOR DE PACIENTE (si hay varios)
                    if (state.allPatients.size > 1) {
                        item {
                            PatientSelectorChip(
                                selectedPatient = state.selectedPatient,
                                totalPatients = state.allPatients.size,
                                onSwitchPatient = { viewModel.switchPatient() }
                            )
                        }
                    }

                    // 4. ACCIONES RAPIDAS: REFRESCAR Y AJUSTES (Pills limpias)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 34.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(ClinicalPillSurface)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.refresh()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Refrescar",
                                        tint = ClinicalMint,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Refrescar",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ClinicalTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 34.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(ClinicalPillSurface)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onNavigateToSettings()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Ajustes",
                                        tint = ClinicalArcticCyan,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Ajustes",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ClinicalTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // 5. RESUMEN RAPIDO (MEDIA / MIN / MAX)
                    if (validValues.isNotEmpty()) {
                        item {
                            WearQuickSummaryStrip(
                                avgVal = avgVal,
                                minVal = minVal,
                                maxVal = maxVal,
                                unit = state.unit,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    activeModal = DetailModalType.GLUCOSE_STATS
                                }
                            )
                        }
                    }

                    // 6. PIE DE PAGINA LEGAL PASIVO
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        WearPassiveLegalFooter()
                    }

                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                // Modal interactivo desplegable al tocar componentes
                val sensorLifecycle = state.sensor?.getLifecycleState()
                    ?: com.example.opengluco.core.model.SensorLifecycleState.NoSensor
                WearStatDetailModal(
                    type = activeModal,
                    avgVal = avgVal,
                    minVal = minVal,
                    maxVal = maxVal,
                    unit = state.unit,
                    sensorDays = state.sensor?.getRemainingDays() ?: 0,
                    sensorSerial = state.sensor?.serialNumber ?: "",
                    sensorModel = state.sensor?.sensorModelName ?: "FreeStyle Libre",
                    totalWearDays = state.sensor?.totalLifetimeDays ?: 15,
                    trendText = state.currentMeasurement?.trendText ?: "Estable",
                    sensorState = sensorLifecycle,
                    onDismiss = { activeModal = DetailModalType.NONE }
                )
            }

            else -> {}
        }
    }
}

@Composable
private fun WearUnifiedGlucoseHero(
    measurement: GlucoseMeasurement?,
    unit: GlucoseUnit,
    targetLow: Int,
    targetHigh: Int,
    isSensorActive: Boolean,
    isStale: Boolean,
    onGlucoseClick: () -> Unit,
    onTrendClick: () -> Unit
) {
    val effectiveStale = isStale || !isSensorActive || measurement == null || measurement.isStale()
    val mgdl = measurement?.numericValue ?: 0.0
    val statusColor = if (!effectiveStale && mgdl > 0.0) {
        getClinicalStatusColor(mgdl, targetLow, targetHigh)
    } else {
        ClinicalTextMuted
    }

    val displayValue = measurement?.getFormattedValue(isMmol = unit == GlucoseUnit.MMOL) ?: "--"
    val trendSymbol = measurement?.trendSymbol ?: "--"
    val trendText = when {
        measurement == null -> "Sin datos"
        !isSensorActive -> "Sin sensor"
        effectiveStale -> "Desactualizado"
        else -> measurement.trendText ?: "Estable"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = displayValue,
                fontSize = 40.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (effectiveStale) ClinicalTextSecondary else ClinicalTextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.clickable(onClick = onGlucoseClick)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = trendSymbol,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = statusColor,
                modifier = Modifier.clickable(onClick = onTrendClick)
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .clickable(onClick = onTrendClick)
                .padding(top = 1.dp)
        ) {
            Text(
                text = unit.label,
                fontSize = 10.sp,
                color = ClinicalTextSecondary
            )
            Text(
                text = "·",
                fontSize = 10.sp,
                color = ClinicalTextMuted
            )
            Text(
                text = trendText,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
        }
    }
}

@Composable
private fun WearQuickSummaryStrip(
    avgVal: Double,
    minVal: Double,
    maxVal: Double,
    unit: GlucoseUnit,
    onClick: () -> Unit
) {
    fun fmt(mgdl: Double): String {
        return if (unit == GlucoseUnit.MMOL) {
            String.format(Locale.US, "%.1f", mgdl / 18.0182)
        } else {
            mgdl.roundToInt().toString()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ClinicalPillSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        WearSummaryItem("Media", fmt(avgVal), ClinicalArcticCyan)
        WearSummaryItem("Mín", fmt(minVal), ClinicalTextPrimary)
        WearSummaryItem("Máx", fmt(maxVal), ClinicalTextPrimary)
    }
}

@Composable
private fun WearSummaryItem(
    label: String,
    value: String,
    valueColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 9.sp, color = ClinicalTextSecondary)
        Text(text = value, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}
