package com.example.opengluco.wear.ui.dashboard.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Text
import com.example.opengluco.core.data.GlucoseUnit
import com.example.opengluco.core.model.GlucoseMeasurement
import com.example.opengluco.core.model.SensorInfo
import com.example.opengluco.core.model.SensorLifecycleState
import com.example.opengluco.wear.ui.theme.ClinicalHighAmber
import com.example.opengluco.wear.ui.theme.ClinicalLowCoral
import com.example.opengluco.wear.ui.theme.ClinicalMint
import com.example.opengluco.wear.ui.theme.ClinicalPillSurface
import com.example.opengluco.wear.ui.theme.ClinicalTextMuted
import com.example.opengluco.wear.ui.theme.ClinicalTextPrimary
import com.example.opengluco.wear.ui.theme.ClinicalTextSecondary
import com.example.opengluco.wear.ui.theme.ClinicalUrgentCrimson
import com.example.opengluco.wear.ui.theme.getClinicalStatusColor
import java.util.Locale

@Composable
fun ClinicalSparklineWithSensor(
    history: List<GlucoseMeasurement>,
    sensor: SensorInfo?,
    targetLow: Int = 70,
    targetHigh: Int = 180,
    unit: GlucoseUnit = GlucoseUnit.MGDL,
    onSensorBadgeClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val daysRemaining = sensor?.getRemainingDays() ?: 0
    val sensorLifecycle = sensor?.getLifecycleState() ?: SensorLifecycleState.NoSensor

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // --- 1. SPARKLINE CONTINUA MULTICOLOR CON NUMEROS DE NIVEL EN EJE Y ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            val validPoints = remember(history) {
                val aggregated = com.example.opengluco.core.model.CgmCurveSmoother.aggregateByTimeWindow(
                    readings = history,
                    windowMs = com.example.opengluco.core.model.CgmCurveSmoother.DEFAULT_CHART_WINDOW_MS,
                    preserveLatestExact = true
                )
                val list = ArrayList<Double>(aggregated.size)
                for (i in aggregated.indices) {
                    val v = aggregated[i].numericValue
                    if (v > 0.0) list.add(v)
                }
                list
            }

            if (validPoints.size >= 2) {
                val minVal = remember(validPoints, targetLow) {
                    var min = targetLow.toDouble()
                    for (i in validPoints.indices) {
                        val v = validPoints[i]
                        if (v < min) min = v
                    }
                    min.coerceAtMost(55.0).toFloat()
                }
                val maxVal = remember(validPoints, targetHigh) {
                    var max = targetHigh.toDouble()
                    for (i in validPoints.indices) {
                        val v = validPoints[i]
                        if (v > max) max = v
                    }
                    max.coerceAtLeast(210.0).toFloat()
                }
                val valRange = remember(minVal, maxVal) {
                    (maxVal - minVal).coerceAtLeast(40f)
                }

                val density = LocalDensity.current
                val plotLeftPx = with(density) { 25.dp.toPx() }
                val plotRightPadPx = with(density) { 4.dp.toPx() }
                val padVerticalPx = with(density) { 5.dp.toPx() }
                val minLabelGapPx = with(density) { 10.dp.toPx() }

                val curveStroke = remember(density) {
                    Stroke(width = with(density) { 2.2.dp.toPx() }, cap = StrokeCap.Round)
                }
                val targetDashEffect = remember {
                    PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
                }
                val yAxisTargetPaint = remember(density) {
                    android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = ClinicalMint.copy(alpha = 0.85f).toArgb()
                        textSize = with(density) { 8.5.sp.toPx() }
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                        textAlign = android.graphics.Paint.Align.LEFT
                    }
                }
                val yAxisMutedPaint = remember(density) {
                    android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = ClinicalTextMuted.toArgb()
                        textSize = with(density) { 8.sp.toPx() }
                        textAlign = android.graphics.Paint.Align.LEFT
                    }
                }

                val segmentStrokePath = remember { Path() }
                val segmentFillPath = remember { Path() }
                val gradCache = remember { HashMap<Color, List<Color>>(6) }
                val pointsCache = remember {
                    object {
                        var lastWidth = 0f
                        var lastHeight = 0f
                        var lastValidPoints: List<Double>? = null
                        var points: List<Offset> = emptyList()
                    }
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val plotLeft = plotLeftPx.coerceIn(0f, width * 0.25f)
                    val plotRight = (width - plotRightPadPx).coerceAtLeast(plotLeft + 1f)
                    val plotWidth = (plotRight - plotLeft).coerceAtLeast(1f)
                    val plotTop = padVerticalPx
                    val plotBottom = (height - padVerticalPx).coerceAtLeast(plotTop + 1f)
                    val plotHeight = (plotBottom - plotTop).coerceAtLeast(1f)

                    fun yForValue(v: Float): Float {
                        val frac = ((v - minVal) / valRange).coerceIn(0f, 1f)
                        return plotBottom - (frac * plotHeight)
                    }

                    val yTargetHigh = yForValue(targetHigh.toFloat())
                    val yTargetLow = yForValue(targetLow.toFloat())

                    // Banda sutil de rango objetivo
                    val bandTop = minOf(yTargetHigh, yTargetLow)
                    val bandHeight = (maxOf(yTargetHigh, yTargetLow) - bandTop).coerceAtLeast(0f)
                    drawRect(
                        color = ClinicalMint.copy(alpha = 0.06f),
                        topLeft = Offset(plotLeft, bandTop),
                        size = Size(plotWidth, bandHeight)
                    )

                    // Lineas discontinuas de limites objetivo
                    drawLine(
                        color = ClinicalMint.copy(alpha = 0.30f),
                        start = Offset(plotLeft, yTargetHigh),
                        end = Offset(plotRight, yTargetHigh),
                        strokeWidth = 0.9.dp.toPx(),
                        pathEffect = targetDashEffect
                    )
                    drawLine(
                        color = ClinicalMint.copy(alpha = 0.30f),
                        start = Offset(plotLeft, yTargetLow),
                        end = Offset(plotRight, yTargetLow),
                        strokeWidth = 0.9.dp.toPx(),
                        pathEffect = targetDashEffect
                    )

                    // Numeros de nivel de glucosa en eje Y (cotas objetivo + pico si supera 240)
                    fun formatAxis(mgdl: Int): String {
                        return if (unit == GlucoseUnit.MMOL) {
                            String.format(Locale.US, "%.1f", mgdl / 18.0182)
                        } else {
                            mgdl.toString()
                        }
                    }

                    val drawnYs = ArrayList<Float>(3)
                    listOf(targetHigh to true, targetLow to true).forEach { (lvl, _) ->
                        val y = yForValue(lvl.toFloat())
                        if (drawnYs.none { kotlin.math.abs(it - y) < minLabelGapPx }) {
                            drawnYs.add(y)
                            val textY = (y + yAxisTargetPaint.textSize / 3f).coerceIn(yAxisTargetPaint.textSize, height)
                            drawContext.canvas.nativeCanvas.drawText(formatAxis(lvl), 1.dp.toPx(), textY, yAxisTargetPaint)
                        }
                    }
                    if (maxVal >= 240f) {
                        val topPeak = 250
                        val yPeak = yForValue(topPeak.toFloat())
                        if (drawnYs.none { kotlin.math.abs(it - yPeak) < minLabelGapPx }) {
                            drawnYs.add(yPeak)
                            val textY = (yPeak + yAxisMutedPaint.textSize / 3f).coerceIn(yAxisMutedPaint.textSize, height)
                            drawContext.canvas.nativeCanvas.drawText(formatAxis(topPeak), 1.dp.toPx(), textY, yAxisMutedPaint)
                        }
                    }

                    if (pointsCache.lastWidth != width || pointsCache.lastHeight != height || pointsCache.lastValidPoints !== validPoints) {
                        pointsCache.lastWidth = width
                        pointsCache.lastHeight = height
                        pointsCache.lastValidPoints = validPoints
                        val stepX = plotWidth / (validPoints.size - 1)
                        val pts = ArrayList<Offset>(validPoints.size)
                        for (index in validPoints.indices) {
                            val x = plotLeft + index * stepX
                            val y = yForValue(validPoints[index].toFloat())
                            pts.add(Offset(x, y))
                        }
                        pointsCache.points = pts
                    }
                    val points = pointsCache.points

                    // Segmentos suaves coloreados por estado clinico + degradado
                    for (i in 0 until points.size - 1) {
                        val p0 = points[i]
                        val p1 = points[i + 1]
                        val midVal = (validPoints[i] + validPoints[i + 1]) / 2.0
                        val segColor = getClinicalStatusColor(midVal, targetLow, targetHigh)
                        val controlX = (p0.x + p1.x) / 2f

                        segmentFillPath.reset()
                        segmentFillPath.moveTo(p0.x, plotBottom)
                        segmentFillPath.lineTo(p0.x, p0.y)
                        segmentFillPath.cubicTo(controlX, p0.y, controlX, p1.y, p1.x, p1.y)
                        segmentFillPath.lineTo(p1.x, plotBottom)
                        segmentFillPath.close()

                        val gradColors = gradCache.getOrPut(segColor) {
                            listOf(segColor.copy(alpha = 0.28f), Color.Transparent)
                        }
                        drawPath(
                            path = segmentFillPath,
                            brush = Brush.verticalGradient(
                                colors = gradColors,
                                startY = minOf(p0.y, p1.y),
                                endY = plotBottom
                            )
                        )

                        segmentStrokePath.reset()
                        segmentStrokePath.moveTo(p0.x, p0.y)
                        segmentStrokePath.cubicTo(controlX, p0.y, controlX, p1.y, p1.x, p1.y)
                        drawPath(
                            path = segmentStrokePath,
                            color = segColor,
                            style = curveStroke
                        )
                    }

                    // Punto iluminado de la lectura mas reciente
                    val lastPoint = points.last()
                    val lastColor = getClinicalStatusColor(validPoints.last(), targetLow, targetHigh)
                    drawCircle(
                        color = lastColor.copy(alpha = 0.28f),
                        radius = 5.5.dp.toPx(),
                        center = lastPoint
                    )
                    drawCircle(
                        color = lastColor,
                        radius = 2.8.dp.toPx(),
                        center = lastPoint
                    )
                }
            } else {
                Text(
                    text = "Sincronizando...",
                    fontSize = 10.sp,
                    color = ClinicalTextSecondary,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        // --- 2. PILDORA COMPACTA DE DIAS RESTANTES DE SENSOR (Sensor: Xd) ---
        val sensorLabel = when {
            sensor == null -> "Sensor: --"
            sensorLifecycle is SensorLifecycleState.WarmingUp -> "Sensor: WUp"
            daysRemaining <= 0 -> "Sensor: 0d"
            else -> "Sensor: ${daysRemaining}d"
        }
        val dotColor = when {
            sensor == null || daysRemaining <= 0 -> ClinicalUrgentCrimson
            sensorLifecycle is SensorLifecycleState.WarmingUp -> ClinicalHighAmber
            daysRemaining <= 2 -> ClinicalLowCoral
            else -> ClinicalMint
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(ClinicalPillSurface)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSensorBadgeClick()
                }
                .padding(horizontal = 10.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = sensorLabel,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ClinicalTextPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
