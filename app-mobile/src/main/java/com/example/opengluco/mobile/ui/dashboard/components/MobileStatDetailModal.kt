package com.example.opengluco.mobile.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.opengluco.core.data.GlucoseUnit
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
    totalWearDays: Int = 14,
    sensorDurationDays: Int = 0,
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

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceOrb),
            border = androidx.compose.foundation.BorderStroke(1.dp, colors.surfaceBorder),
            modifier = Modifier
                .widthIn(max = responsive.dialogMaxWidth)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header with title and close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val title = when (type) {
                        DetailModalType.GLUCOSE_STATS -> "Estadísticas del Período"
                        DetailModalType.TREND_INFO -> "Dinámica de Glucosa"
                        DetailModalType.SENSOR_INFO -> "Estado del Sensor"
                        DetailModalType.NONE -> ""
                    }
                    Text(
                        text = title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.mint
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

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
                            String.format(Locale.US, "%.1f - %.1f %s", targetLow / 18.0182, targetHigh / 18.0182, unit.label)
                        } else {
                            "$targetLow - $targetHigh ${unit.label}"
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surfaceCard)
                                .border(1.dp, colors.surfaceBorder, RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatRow("Tiempo en Rango (TIR):", "$tirPercent %", highlight = true)
                                StatRow("Promedio Registrado:", fmtGlucose(avgVal))
                                StatRow("Mínimo Registrado:", fmtGlucose(minVal))
                                StatRow("Máximo Registrado:", fmtGlucose(maxVal))
                                StatRow("Rango Clínico Objetivo:", rangeLabel)
                            }
                        }
                    }

                    DetailModalType.TREND_INFO -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surfaceCard)
                                .border(1.dp, colors.surfaceBorder, RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "$trendSymbol $trendText",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                StatRow("Velocidad de cambio:", when {
                                    trendText.contains("rápido", ignoreCase = true) -> "> 2.0 mg/dL / min"
                                    trendText.contains("Bajando", ignoreCase = true) || trendText.contains("Subiendo", ignoreCase = true) -> "1.0 - 2.0 mg/dL / min"
                                    else -> "< 1.0 mg/dL / min"
                                })
                                StatRow("Intervalo de telemetría:", "1 minuto continuo")
                                StatRow("Algoritmo de predicción:", "FreeStyle Libre Continuous")
                            }
                        }
                    }

                    DetailModalType.SENSOR_INFO -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surfaceCard)
                                .border(1.dp, colors.surfaceBorder, RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            val daysText = if (sensorDays > 0) "$sensorDays días" else "--"
                            val serialText = sensorSerial.ifBlank { "Sin sensor" }
                            val statusText = when (sensorState) {
                                is com.example.opengluco.core.model.SensorLifecycleState.NoSensor -> "Sin sensor activo"
                                is com.example.opengluco.core.model.SensorLifecycleState.Expired -> "Caducado / Finalizado"
                                is com.example.opengluco.core.model.SensorLifecycleState.WarmingUp -> "En calentamiento (${sensorState.remainingMinutes} min)"
                                is com.example.opengluco.core.model.SensorLifecycleState.Active -> "Activo y Calibrado"
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatRow("Días restantes:", daysText, highlight = sensorDays > 2)
                                StatRow("Número de Serie (S/N):", serialText)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Duración Nominal:", fontSize = 13.sp, color = colors.textSecondary)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "$totalWearDays días" + if (sensorDurationDays == 0) " (Auto)" else " (Fijo)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary
                                        )
                                        if (onAdjustDuration != null) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(colors.mint.copy(alpha = 0.15f))
                                                    .clickable { onAdjustDuration() }
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "Ajustar",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = colors.mint
                                                )
                                            }
                                        }
                                    }
                                }
                                StatRow("Calentamiento Inicial:", "$warmupMinutes min (incluido)")
                                if (sensorActivationDate != null) {
                                    StatRow("Fecha Activación:", sensorActivationDate)
                                }
                                if (sensorExpirationDate != null) {
                                    StatRow("Fecha Fin Estimada:", sensorExpirationDate)
                                }
                                StatRow("Estado Operativo:", statusText)
                                StatRow("Tipo de Dispositivo:", sensorModel)
                            }
                        }
                    }

                    DetailModalType.NONE -> {}
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.mint,
                        contentColor = if (colors.isDark) Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text("Cerrar", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String, highlight: Boolean = false) {
    val colors = ClinicalTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 13.sp, color = colors.textSecondary)
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (highlight) colors.mint else colors.textPrimary
        )
    }
}
