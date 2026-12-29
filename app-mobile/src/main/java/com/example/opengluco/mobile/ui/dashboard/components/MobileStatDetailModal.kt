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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.opengluco.core.data.GlucoseUnit
import com.example.opengluco.mobile.ui.components.ClinicalKeyValueRow
import com.example.opengluco.mobile.ui.components.ClinicalPrimaryButton
import com.example.opengluco.mobile.ui.theme.ClinicalTheme
import java.util.Locale
import kotlin.math.roundToInt

enum class DetailModalType {
    NONE,
    GLUCOSE_STATS,
    TREND_INFO,
    SENSOR_INFO
}

@Composable
fun MobileStatDetailModal(
    type: DetailModalType,
    avgVal: Double,
    minVal: Double,
    maxVal: Double,
    tirPercent: Int = 100,
    unit: GlucoseUnit = GlucoseUnit.MGDL,
    targetLow: Int = 70,
    targetHigh: Int = 180,
    sensorDays: Int = 0,
    sensorSerial: String = "",
    sensorModel: String = "FreeStyle Libre Sensor",
    totalWearDays: Int = 15,
    sensorDurationDays: Int = 15,
    warmupMinutes: Int = 60,
    sensorActivationDate: String? = null,
    sensorExpirationDate: String? = null,
    trendText: String = "Estable",
    trendSymbol: String = "→",
    sensorState: com.example.opengluco.core.model.SensorLifecycleState = com.example.opengluco.core.model.SensorLifecycleState.NoSensor,
    onAdjustDuration: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    if (type == DetailModalType.NONE) return
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    val dismissInteraction = remember { MutableInteractionSource() }
    val sheetInteraction = remember { MutableInteractionSource() }

    val accentColor = when (type) {
        DetailModalType.SENSOR_INFO -> when (sensorState) {
            is com.example.opengluco.core.model.SensorLifecycleState.Expired -> colors.urgentCrimson
            is com.example.opengluco.core.model.SensorLifecycleState.WarmingUp -> colors.highAmber
            else -> if (sensorDays in 1..2) colors.highAmber else colors.mint
        }
        else -> colors.mint
    }

    Dialog(
        onDismissRequest = onDismiss,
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
                    interactionSource = dismissInteraction,
                    indication = null,
                    onClick = onDismiss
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
                                0.0f to accentColor.copy(alpha = centerAlpha),
                                0.50f to accentColor.copy(alpha = midAlpha),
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
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(36.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.hairlineDivider)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val title = when (type) {
                                DetailModalType.GLUCOSE_STATS -> "Estadísticas del periodo"
                                DetailModalType.TREND_INFO -> "Dinámica de glucosa"
                                DetailModalType.SENSOR_INFO -> "Estado del sensor"
                                DetailModalType.NONE -> ""
                            }
                            Text(
                                text = title,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceSubtle)
                                    .border(1.dp, colors.hairlineDivider, CircleShape)
                                    .clickable(onClick = onDismiss),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cerrar",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        when (type) {
                            DetailModalType.GLUCOSE_STATS -> {
                                fun fmtGlucose(mgdl: Double): String {
                                    if (mgdl <= 0.0) return "--"
                                    return if (unit == GlucoseUnit.MMOL) {
                                        String.format(Locale.US, "%.1f %s", mgdl / 18.0182, unit.label)
                                    } else {
                                        "${mgdl.roundToInt()} ${unit.label}"
                                    }
                                }
                                val rangeLabel = if (unit == GlucoseUnit.MMOL) {
                                    String.format(Locale.US, "%.1f – %.1f %s", targetLow / 18.0182, targetHigh / 18.0182, unit.label)
                                } else {
                                    "$targetLow – $targetHigh ${unit.label}"
                                }
                                DetailListContainer {
                                    StatRow("Tiempo en rango (TIR)", "$tirPercent %", highlight = true)
                                    HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                    StatRow("Promedio registrado", fmtGlucose(avgVal))
                                    HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                    StatRow("Mínimo registrado", fmtGlucose(minVal))
                                    HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                    StatRow("Máximo registrado", fmtGlucose(maxVal))
                                    HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                    StatRow("Rango clínico objetivo", rangeLabel)
                                }
                            }

                            DetailModalType.TREND_INFO -> {
                                DetailListContainer {
                                    Text(
                                        text = "$trendSymbol $trendText",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                    )
                                    HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                    StatRow(
                                        "Velocidad de cambio",
                                        when {
                                            trendText.contains("rápido", ignoreCase = true) -> "> 2.0 mg/dL / min"
                                            trendText.contains("Bajando", ignoreCase = true) || trendText.contains("Subiendo", ignoreCase = true) -> "1.0 – 2.0 mg/dL / min"
                                            else -> "< 1.0 mg/dL / min"
                                        }
                                    )
                                    HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                    StatRow("Intervalo de telemetría", "1 minuto continuo")
                                    HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                    StatRow("Sistema", "FreeStyle Libre Continuous")
                                }
                            }

                            DetailModalType.SENSOR_INFO -> {
                                val daysText = if (sensorDays > 0) "$sensorDays días" else "--"
                                val serialText = sensorSerial.ifBlank { "Sin sensor" }
                                val statusText = when (sensorState) {
                                    is com.example.opengluco.core.model.SensorLifecycleState.NoSensor -> "Sin sensor activo"
                                    is com.example.opengluco.core.model.SensorLifecycleState.Expired -> "Caducado / Finalizado"
                                    is com.example.opengluco.core.model.SensorLifecycleState.WarmingUp -> "En calentamiento (${sensorState.remainingMinutes} min)"
                                    is com.example.opengluco.core.model.SensorLifecycleState.Active -> "Activo y calibrado"
                                }
                                DetailListContainer {
                                    StatRow("Días restantes", daysText, highlight = sensorDays > 2)
                                    HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                    StatRow("Número de serie (S/N)", serialText)
                                    HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Duración nominal",
                                            fontSize = responsive.clampedSp(13f, maxScale = 1.22f),
                                            color = colors.textSecondary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "$totalWearDays días" + if (sensorDurationDays == 0) " (Auto)" else "",
                                                fontSize = responsive.clampedSp(13f, maxScale = 1.18f),
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.textPrimary,
                                                maxLines = 1
                                            )
                                            if (onAdjustDuration != null) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(50))
                                                        .background(colors.mint.copy(alpha = 0.16f))
                                                        .clickable { onAdjustDuration() }
                                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                                ) {
                                                    Text(
                                                        text = "Ajustar",
                                                        fontSize = responsive.clampedSp(11f, maxScale = 1.15f),
                                                        fontWeight = FontWeight.Bold,
                                                        color = colors.mint,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                    StatRow("Calentamiento inicial", "$warmupMinutes min (incluido)")
                                    if (sensorActivationDate != null) {
                                        HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                        StatRow("Fecha activación", sensorActivationDate)
                                    }
                                    if (sensorExpirationDate != null) {
                                        HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                        StatRow("Fecha fin estimada", sensorExpirationDate)
                                    }
                                    HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                    StatRow("Estado operativo", statusText)
                                    HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                                    StatRow("Modelo", sensorModel)
                                }
                            }

                            DetailModalType.NONE -> {}
                        }

                        ClinicalPrimaryButton(
                            text = "Cerrar",
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, bottom = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailListContainer(content: @Composable () -> Unit) {
    val colors = ClinicalTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.hairlineDivider, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        content()
    }
}

@Composable
private fun StatRow(label: String, value: String, highlight: Boolean = false) {
    val colors = ClinicalTheme.colors
    ClinicalKeyValueRow(
        label = label,
        value = value,
        valueColor = if (highlight) colors.mint else colors.textPrimary,
        fontSizeSp = 13f
    )
}
