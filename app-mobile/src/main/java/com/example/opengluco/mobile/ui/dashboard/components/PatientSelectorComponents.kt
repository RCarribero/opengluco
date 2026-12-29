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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.opengluco.core.data.GlucoseUnit
import com.example.opengluco.core.model.ConnectionItem
import com.example.opengluco.mobile.ui.theme.ClinicalTheme
import com.example.opengluco.mobile.ui.theme.getClinicalStatusColor

@Composable
fun PatientHeaderChip(
    selectedPatient: ConnectionItem?,
    patientCount: Int,
    unit: GlucoseUnit,
    onClick: () -> Unit,
    fallbackName: String? = null,
    fallbackGlucoseMgDl: Double? = null,
    modifier: Modifier = Modifier
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    val displayName = selectedPatient?.fullName ?: fallbackName?.takeIf { it.isNotBlank() } ?: "Paciente"
    val measurement = selectedPatient?.effectiveMeasurement
    val effectiveGlucose = measurement?.numericValue?.takeIf { it > 0.0 } ?: fallbackGlucoseMgDl?.takeIf { it > 0.0 }
    val statusColor = if (effectiveGlucose != null) getClinicalStatusColor(effectiveGlucose, isDark = colors.isDark) else colors.mint

    val chipMaxWidth = when {
        responsive.isNarrowPhone -> 150.dp
        responsive.widthClass == com.example.opengluco.mobile.ui.theme.WindowWidthClass.COMPACT -> 190.dp
        else -> 320.dp
    }
    val nameFontSize = responsive.clampedSp(13f, maxScale = 1.20f)

    Box(
        modifier = modifier
            .widthIn(max = chipMaxWidth)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceSubtle.copy(alpha = if (colors.isDark) 0.78f else 0.85f))
            .border(1.dp, colors.hairlineDivider, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = if (colors.isDark) 0.22f else 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                val initial = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "P"
                Text(
                    text = initial,
                    fontSize = responsive.clampedSp(11f, maxScale = 1.20f),
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }

            Text(
                text = displayName,
                fontSize = nameFontSize,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )

            if (patientCount > 1) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.mint.copy(alpha = 0.15f))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "$patientCount",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.mint
                    )
                }
            }

            Text(
                text = "▾",
                fontSize = 12.sp,
                color = colors.textSecondary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PatientSelectorModal(
    patients: List<ConnectionItem>,
    selectedPatient: ConnectionItem?,
    unit: GlucoseUnit,
    onSelectPatient: (ConnectionItem) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    val dismissInteraction = remember { MutableInteractionSource() }
    val sheetInteraction = remember { MutableInteractionSource() }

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
                            .height(170.dp)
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Seleccionar paciente",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "${patients.size} ${if (patients.size == 1) "paciente conectado" else "pacientes conectados"}",
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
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

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            patients.forEach { patient ->
                                val isSelected = patient.patientId == selectedPatient?.patientId
                                val measurement = patient.effectiveMeasurement
                                val statusColor = if (measurement != null) {
                                    getClinicalStatusColor(measurement.numericValue, isDark = colors.isDark)
                                } else colors.mint
                                val glucoseStr = measurement?.getFormattedValue(unit == GlucoseUnit.MMOL) ?: "--"
                                val trendStr = measurement?.trendSymbol ?: ""

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (isSelected) colors.mint.copy(alpha = if (colors.isDark) 0.14f else 0.10f)
                                            else colors.surfaceSubtle
                                        )
                                        .border(
                                            if (isSelected) 1.2.dp else 1.dp,
                                            if (isSelected) colors.mint.copy(alpha = 0.70f) else colors.hairlineDivider,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            onSelectPatient(patient)
                                            onDismiss()
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(statusColor.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val initial = patient.fullName.firstOrNull()?.uppercaseChar()?.toString() ?: "P"
                                            Text(
                                                text = initial,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = statusColor
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Text(
                                                text = patient.fullName,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val sensorName = patient.sensor?.sensorModelName ?: "FreeStyle Libre"
                                            val daysLeft = patient.sensor?.getRemainingDays()
                                            val subtext = if (daysLeft != null) "$sensorName · ${daysLeft}d" else sensorName
                                            Text(
                                                text = subtext,
                                                fontSize = 11.sp,
                                                color = colors.textSecondary
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (measurement != null) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(statusColor.copy(alpha = 0.14f))
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "$glucoseStr $trendStr",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = statusColor
                                                )
                                            }
                                        }

                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.mint),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Seleccionado",
                                                    tint = if (colors.isDark) Color.Black else Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = "La telemetría, gráficas e historial de 90 días se adaptan al paciente seleccionado.",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = colors.textMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
