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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.opengluco.core.data.GlucoseUnit
import com.example.opengluco.mobile.ui.theme.ClinicalTheme
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun TargetRangeDialog(
    initialLow: Int,
    initialHigh: Int,
    unit: GlucoseUnit,
    onDismiss: () -> Unit,
    onSave: (low: Int, high: Int) -> Unit
) {
    val colors = ClinicalTheme.colors
    val haptic = LocalHapticFeedback.current
    val isMmol = unit == GlucoseUnit.MMOL

    var lowMg by remember { mutableFloatStateOf(initialLow.toFloat().coerceIn(55f, 110f)) }
    var highMg by remember { mutableFloatStateOf(initialHigh.toFloat().coerceIn(130f, 280f)) }

    val lowDisplay = if (isMmol) {
        String.format(Locale.US, "%.1f", lowMg / 18.0182)
    } else {
        lowMg.roundToInt().toString()
    }

    val highDisplay = if (isMmol) {
        String.format(Locale.US, "%.1f", highMg / 18.0182)
    } else {
        highMg.roundToInt().toString()
    }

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
                    .fillMaxWidth()
                    .heightIn(max = 720.dp)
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
                    // Halo radial superior Lienzo Unificado
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    ) {
                        val centerAlpha = if (colors.isDark) 0.20f else 0.13f
                        val midAlpha = if (colors.isDark) 0.06f else 0.04f
                        val brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to colors.mint.copy(alpha = centerAlpha),
                                0.52f to colors.mint.copy(alpha = midAlpha),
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
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Indicador superior minimalista
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(36.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.hairlineDivider)
                        )

                        // Cabecera limpia
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Rango objetivo",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Límites de glucosa en rango (${unit.label})",
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceSubtle)
                                    .border(1.dp, colors.hairlineDivider, CircleShape)
                                    .clickable(onClick = onDismiss),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.material3.Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cerrar",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        // Hero de rango seleccionado + barra clinica oficial de 5 zonas
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(colors.surfaceSubtle)
                                .border(1.dp, colors.hairlineDivider, RoundedCornerShape(18.dp))
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "INTERVALO EN RANGO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp,
                                color = colors.textMuted
                            )
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "$lowDisplay – $highDisplay",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.mint
                                )
                                Text(
                                    text = unit.label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Box(modifier = Modifier.weight(0.14f).fillMaxHeight().background(colors.urgentCrimson))
                                Box(modifier = Modifier.weight(0.14f).fillMaxHeight().background(colors.lowCoral))
                                Box(modifier = Modifier.weight(0.44f).fillMaxHeight().background(colors.mint))
                                Box(modifier = Modifier.weight(0.14f).fillMaxHeight().background(colors.highAmber))
                                Box(modifier = Modifier.weight(0.14f).fillMaxHeight().background(colors.veryHighOrange))
                            }
                        }

                        // Control Limite Inferior
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Límite inferior",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Por debajo se marca glucosa baja",
                                        fontSize = 11.sp,
                                        color = colors.textSecondary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(colors.lowCoral.copy(alpha = 0.14f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "$lowDisplay ${unit.label}",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.lowCoral
                                    )
                                }
                            }

                            if (isMmol) {
                                val lowMmol = lowMg / 18.0182f
                                Slider(
                                    value = lowMmol.coerceIn(3.0f, 6.1f),
                                    onValueChange = {
                                        val rounded = (it * 10).roundToInt() / 10f
                                        lowMg = (rounded * 18.0182f).coerceIn(55f, 110f)
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    valueRange = 3.0f..6.1f,
                                    steps = 30,
                                    colors = SliderDefaults.colors(
                                        thumbColor = colors.lowCoral,
                                        activeTrackColor = colors.lowCoral,
                                        inactiveTrackColor = colors.hairlineDivider
                                    )
                                )
                            } else {
                                Slider(
                                    value = lowMg.coerceIn(55f, 110f),
                                    onValueChange = {
                                        lowMg = it.roundToInt().toFloat()
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    valueRange = 55f..110f,
                                    steps = 54,
                                    colors = SliderDefaults.colors(
                                        thumbColor = colors.lowCoral,
                                        activeTrackColor = colors.lowCoral,
                                        inactiveTrackColor = colors.hairlineDivider
                                    )
                                )
                            }
                        }

                        // Control Limite Superior
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Límite superior",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Por encima se marca glucosa alta",
                                        fontSize = 11.sp,
                                        color = colors.textSecondary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(colors.highAmber.copy(alpha = 0.14f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "$highDisplay ${unit.label}",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.highAmber
                                    )
                                }
                            }

                            if (isMmol) {
                                val highMmol = highMg / 18.0182f
                                Slider(
                                    value = highMmol.coerceIn(7.2f, 15.5f),
                                    onValueChange = {
                                        val rounded = (it * 10).roundToInt() / 10f
                                        highMg = (rounded * 18.0182f).coerceIn(130f, 280f)
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    valueRange = 7.2f..15.5f,
                                    steps = 82,
                                    colors = SliderDefaults.colors(
                                        thumbColor = colors.highAmber,
                                        activeTrackColor = colors.highAmber,
                                        inactiveTrackColor = colors.hairlineDivider
                                    )
                                )
                            } else {
                                Slider(
                                    value = highMg.coerceIn(130f, 280f),
                                    onValueChange = {
                                        highMg = it.roundToInt().toFloat()
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    valueRange = 130f..280f,
                                    steps = 149,
                                    colors = SliderDefaults.colors(
                                        thumbColor = colors.highAmber,
                                        activeTrackColor = colors.highAmber,
                                        inactiveTrackColor = colors.hairlineDivider
                                    )
                                )
                            }
                        }

                        // Preajustes clinicos rapidos
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "PREAJUSTES CLÍNICOS",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp,
                                color = colors.textMuted
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val presets = listOf(
                                    Triple("Estándar", 70f, 180f),
                                    Triple("Estricto", 70f, 140f),
                                    Triple("Gestacional", 63f, 140f)
                                )
                                presets.forEach { (label, l, h) ->
                                    val isSelected = lowMg.roundToInt() == l.roundToInt() && highMg.roundToInt() == h.roundToInt()
                                    val pStr = if (isMmol) {
                                        String.format(Locale.US, "%.1f–%.1f", l / 18.0182, h / 18.0182)
                                    } else {
                                        "${l.roundToInt()}–${h.roundToInt()}"
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isSelected) colors.mint.copy(alpha = if (colors.isDark) 0.16f else 0.12f)
                                                else colors.surfaceSubtle
                                            )
                                            .border(
                                                if (isSelected) 1.2.dp else 1.dp,
                                                if (isSelected) colors.mint.copy(alpha = 0.70f) else colors.hairlineDivider,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                lowMg = l
                                                highMg = h
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            }
                                            .padding(vertical = 10.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) colors.mint else colors.textPrimary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = pStr,
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Botonera inferior en pildoras
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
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
                                Text(
                                    text = "Cancelar",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textSecondary
                                )
                            }

                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSave(lowMg.roundToInt(), highMg.roundToInt())
                                },
                                modifier = Modifier
                                    .weight(1.35f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.mint,
                                    contentColor = if (colors.isDark) Color.Black else Color.White
                                )
                            ) {
                                Text(
                                    text = "Aplicar rango",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
