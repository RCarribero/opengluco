package com.example.opengluco.mobile.ui.reports

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opengluco.core.data.ClinicalReportsCalculator
import com.example.opengluco.core.data.GlucoseUnit
import com.example.opengluco.core.data.HealthDataExporter
import com.example.opengluco.core.data.UserPreferencesRepository
import com.example.opengluco.core.model.BlockMetric
import com.example.opengluco.core.model.ConnectionItem
import com.example.opengluco.core.model.GlucoseMeasurement
import com.example.opengluco.core.model.ReportTimeBlock
import com.example.opengluco.core.model.TirCategory
import com.example.opengluco.mobile.ui.theme.ClinicalTheme
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ReportsHubScreen(
    patient: ConnectionItem?,
    historicalReadings: List<GlucoseMeasurement>,
    unit: GlucoseUnit,
    preferencesRepository: UserPreferencesRepository? = null,
    onBack: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    val context = LocalContext.current

    val effectiveHistoricalReadings by produceState(
        initialValue = historicalReadings,
        patient?.patientId, preferencesRepository
    ) {
        if (preferencesRepository != null) {
            val fullList = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                preferencesRepository.getHistoricalReadingsList(90, patient?.patientId)
            }
            if (fullList.isNotEmpty()) {
                value = fullList
            }
        }
    }

    val availableDays by produceState(
        initialValue = ClinicalReportsCalculator.calculateAvailableDays(effectiveHistoricalReadings).coerceAtLeast(1),
        effectiveHistoricalReadings, patient?.patientId
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val repoDays = preferencesRepository?.getAvailableDays(patient?.patientId) ?: 0
            if (repoDays > 0) repoDays else ClinicalReportsCalculator.calculateAvailableDays(effectiveHistoricalReadings).coerceAtLeast(1)
        }
    }

    val daysOptions = remember { listOf(1, 7, 14, 30, 90) }
    var selectedDays by remember { mutableIntStateOf(1) }
    val reportPrefs = remember(context) {
        context.getSharedPreferences("opengluco_report_prefs", android.content.Context.MODE_PRIVATE)
    }
    var useAdagFormula by remember {
        mutableStateOf(reportPrefs.getBoolean("prefer_adag_a1c", true))
    }

    val tirReport by produceState(
        initialValue = remember(selectedDays) { ClinicalReportsCalculator.calculateTimeInRange(effectiveHistoricalReadings, selectedDays) },
        effectiveHistoricalReadings, selectedDays
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            ClinicalReportsCalculator.calculateTimeInRange(effectiveHistoricalReadings, selectedDays)
        }
    }

    val a1cReport by produceState(
        initialValue = remember(selectedDays) { ClinicalReportsCalculator.calculateEstimatedA1c(effectiveHistoricalReadings, selectedDays) },
        effectiveHistoricalReadings, selectedDays
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            ClinicalReportsCalculator.calculateEstimatedA1c(effectiveHistoricalReadings, selectedDays)
        }
    }

    val avgReport by produceState(
        initialValue = remember(selectedDays) { ClinicalReportsCalculator.calculateAverageGlucose(effectiveHistoricalReadings, selectedDays) },
        effectiveHistoricalReadings, selectedDays
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            ClinicalReportsCalculator.calculateAverageGlucose(effectiveHistoricalReadings, selectedDays)
        }
    }

    val dailyPatterns by produceState(
        initialValue = remember(selectedDays) { ClinicalReportsCalculator.calculateDailyPatterns(effectiveHistoricalReadings, selectedDays) },
        effectiveHistoricalReadings, selectedDays
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            ClinicalReportsCalculator.calculateDailyPatterns(effectiveHistoricalReadings, selectedDays)
        }
    }

    val timeBlocks by produceState<List<BlockMetric>>(
        initialValue = emptyList(),
        effectiveHistoricalReadings, selectedDays, patient?.patientId
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            if (preferencesRepository != null) {
                preferencesRepository.getTimeBlockSummary(selectedDays, patient?.patientId)
            } else {
                val avg = ClinicalReportsCalculator.calculateAverageGlucose(effectiveHistoricalReadings, selectedDays)
                val low = ClinicalReportsCalculator.calculateLowGlucoseEvents(effectiveHistoricalReadings, selectedDays)
                ReportTimeBlock.values().map { block ->
                    BlockMetric(
                        block = block,
                        averageGlucose = avg.averageByBlock[block] ?: 0.0,
                        lowEventsCount = low.eventsByBlock[block] ?: 0
                    )
                }
            }
        }
    }

    val patientName = patient?.let { "${it.firstName} ${it.lastName}".trim() }.takeIf { !it.isNullOrBlank() } ?: "Paciente"

    val veryHighBucket = tirReport.buckets.find { it.category == TirCategory.VERY_HIGH }
    val highBucket = tirReport.buckets.find { it.category == TirCategory.HIGH }
    val inRangeBucket = tirReport.buckets.find { it.category == TirCategory.IN_RANGE }
    val lowBucket = tirReport.buckets.find { it.category == TirCategory.LOW }
    val veryLowBucket = tirReport.buckets.find { it.category == TirCategory.VERY_LOW }

    val tirHeroPct = tirReport.inRangePercent.roundToInt()
    val rawWashColor = when {
        tirReport.totalReadings == 0 -> colors.textMuted
        tirHeroPct >= 70 -> colors.mint
        tirHeroPct >= 50 -> colors.highAmber
        else -> colors.lowCoral
    }
    val washColor by animateColorAsState(
        targetValue = rawWashColor,
        animationSpec = tween(320),
        label = "reportsWashColor"
    )

    fun fmtGlucose(mgdl: Double): String {
        if (mgdl <= 0.0) return "--"
        return if (unit == GlucoseUnit.MMOL) {
            String.format(Locale.US, "%.1f %s", mgdl / 18.0182, unit.label)
        } else {
            "${mgdl.roundToInt()} ${unit.label}"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Sombreado clinico radial superior 100% edge-to-edge detras de la barra de estado
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
        ) {
            val centerAlpha = if (colors.isDark) 0.24f else 0.14f
            val midAlpha = if (colors.isDark) 0.08f else 0.04f
            val brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to washColor.copy(alpha = centerAlpha),
                    0.50f to washColor.copy(alpha = midAlpha),
                    1.0f to Color.Transparent
                ),
                center = Offset(size.width * 0.5f, 0f),
                radius = size.width * 0.90f
            )
            drawRect(brush = brush)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Cabecera limpia Lienzo Unificado
            Row(
                modifier = Modifier
                    .widthIn(max = responsive.contentMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceElevated.copy(alpha = if (colors.isDark) 0.85f else 0.92f))
                        .clickable(onClick = onBack),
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
                        text = "Informe clínico",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$patientName · $availableDays días de histórico",
                        fontSize = 11.5.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceSubtle)
                        .border(1.dp, colors.hairlineDivider, CircleShape)
                        .clickable {
                            HealthDataExporter.shareCsv(context, effectiveHistoricalReadings, unit, patientName)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Exportar CSV",
                        tint = colors.mint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Selector de periodo en pildoras limpias
            Row(
                modifier = Modifier
                    .widthIn(max = responsive.contentMaxWidth)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = responsive.horizontalPadding, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                daysOptions.forEach { days ->
                    val isSelected = selectedDays == days
                    val label = when (days) {
                        1 -> "Hoy"
                        7 -> "7d"
                        14 -> "14d"
                        30 -> "30d"
                        90 -> "90d"
                        else -> "${days}d"
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isSelected) colors.mint.copy(alpha = if (colors.isDark) 0.18f else 0.14f)
                                else colors.surfaceSubtle
                            )
                            .border(
                                if (isSelected) 1.2.dp else 1.dp,
                                if (isSelected) colors.mint.copy(alpha = 0.72f) else colors.hairlineDivider,
                                RoundedCornerShape(50)
                            )
                            .clickable { selectedDays = days }
                            .padding(horizontal = 15.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.5.sp,
                            color = if (isSelected) colors.mint else colors.textSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = responsive.contentMaxWidth)
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = responsive.horizontalPadding,
                    end = responsive.horizontalPadding,
                    top = 8.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. Tiempo en Rango (TIR) - Estandar ATTD 70-180 mg/dL
                item {
                    val veryHighPct = veryHighBucket?.percentage?.roundToInt() ?: 0
                    val highPct = highBucket?.percentage?.roundToInt() ?: 0
                    val inRangePct = inRangeBucket?.percentage?.roundToInt() ?: 0
                    val tightRangePct = tirReport.tightRangePercent.roundToInt()
                    val lowPct = lowBucket?.percentage?.roundToInt() ?: 0
                    val veryLowPct = veryLowBucket?.percentage?.roundToInt() ?: 0

                    ReportUnifiedSection(
                        overline = "TIEMPO EN RANGO (ATTD 70–180)",
                        subtitle = "Objetivo clínico internacional: >= 70%",
                        infoTitle = "Criterio Clínico: Tiempo en Rango (TIR)",
                        infoDescription = "Porcentaje de lecturas dentro del intervalo de glucosa estándar (70 - 180 mg/dL). El consenso internacional ATTD recomienda un TIR superior al 70% y menos del 4% por debajo de 70 mg/dL.",
                        trailingHero = {
                            Text(
                                text = "$tirHeroPct%",
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = washColor
                            )
                        }
                    ) {
                        // Barra apilada multicolor de las 5 zonas clinicas
                        val totalPctSum = (veryLowPct + lowPct + inRangePct + highPct + veryHighPct).coerceAtLeast(1)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.hairlineDivider),
                            horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                        ) {
                            if (veryLowPct > 0) Box(modifier = Modifier.weight(veryLowPct.toFloat() / totalPctSum).fillMaxHeight().background(colors.urgentCrimson))
                            if (lowPct > 0) Box(modifier = Modifier.weight(lowPct.toFloat() / totalPctSum).fillMaxHeight().background(colors.lowCoral))
                            if (inRangePct > 0) Box(modifier = Modifier.weight(inRangePct.toFloat() / totalPctSum).fillMaxHeight().background(colors.mint))
                            if (highPct > 0) Box(modifier = Modifier.weight(highPct.toFloat() / totalPctSum).fillMaxHeight().background(colors.highAmber))
                            if (veryHighPct > 0) Box(modifier = Modifier.weight(veryHighPct.toFloat() / totalPctSum).fillMaxHeight().background(colors.veryHighOrange))
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        var renderedBucketsCount = 0
                        if (veryHighPct > 0) {
                            TirCategoryRow("Muy alto (>= 250 mg/dL)", "$veryHighPct%", colors.veryHighOrange)
                            renderedBucketsCount++
                        }
                        if (highPct > 0) {
                            TirCategoryRow("Alto (181 – 249 mg/dL)", "$highPct%", colors.highAmber)
                            renderedBucketsCount++
                        }
                        if (inRangePct > 0) {
                            TirCategoryRow("En rango (70 – 180 mg/dL)", "$inRangePct%", colors.mint)
                            renderedBucketsCount++
                        }
                        if (tightRangePct > 0) {
                            TirCategoryRow("Rango estricto TiTR (70 – 140 mg/dL)", "$tightRangePct%", colors.arcticCyan)
                            renderedBucketsCount++
                        }
                        if (lowPct > 0) {
                            TirCategoryRow("Bajo (56 – 69 mg/dL)", "$lowPct%", colors.lowCoral)
                            renderedBucketsCount++
                        }
                        if (veryLowPct > 0) {
                            TirCategoryRow("Muy bajo (<= 55 mg/dL)", "$veryLowPct%", colors.urgentCrimson)
                            renderedBucketsCount++
                        }

                        if (renderedBucketsCount == 0) {
                            Text(
                                text = "Sin lecturas registradas en este periodo.",
                                fontSize = 12.sp,
                                color = colors.textMuted
                            )
                        }
                    }
                }

                // 2. Indice de Riesgo Glucemico (GRI)
                item {
                    val griColor = when {
                        tirReport.gri <= 40.0 -> colors.mint
                        tirReport.gri <= 60.0 -> colors.highAmber
                        else -> colors.urgentCrimson
                    }
                    ReportUnifiedSection(
                        overline = "ÍNDICE DE RIESGO GLUCÉMICO (GRI)",
                        subtitle = "Calidad global ponderando hipo e hiperglucemia",
                        infoTitle = "Criterio Clínico: Índice de Riesgo Glucémico (GRI)",
                        infoDescription = "Puntuación de 0 a 100 avalada por consenso internacional (Klonoff et al., 2022) que pondera la exposición acumulada dando prioridad a la prevención de hipoglucemias:\n\n• Zona A (0 - 20): Riesgo muy bajo\n• Zona B (21 - 40): Riesgo bajo\n• Zona C (41 - 60): Riesgo moderado\n• Zona D (61 - 80): Riesgo alto\n• Zona E (> 80): Riesgo muy alto"
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1f", tirReport.gri),
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                color = griColor
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(griColor.copy(alpha = 0.14f))
                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = tirReport.griCategory,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = griColor
                                )
                            }
                        }
                    }
                }

                // 3. Promedio y Variabilidad Glucemica
                item {
                    ReportUnifiedSection(
                        overline = "PROMEDIO Y VARIABILIDAD",
                        subtitle = "Estabilidad y dispersión glucémica (CV <= 36%)",
                        infoTitle = "Criterio Clínico: Variabilidad Glucémica",
                        infoDescription = "• Glucosa Media: nivel central del periodo.\n• Desviación Estándar (SD): dispersión respecto a la media.\n• Coeficiente de Variación (CV%): el consenso clínico fija el objetivo en CV <= 36%.\n• MAGE: amplitud media de las excursiones relevantes (> 1 SD)."
                    ) {
                        val useStackedMetrics = responsive.isExtraLargeFont || (responsive.isLargeFont && responsive.isNarrowPhone)
                        val sdDisplay = if (unit == GlucoseUnit.MMOL) {
                            "±${String.format(Locale.US, "%.1f", dailyPatterns.standardDeviation / 18.0182)}"
                        } else {
                            "±${String.format(Locale.US, "%.1f", dailyPatterns.standardDeviation)}"
                        }
                        if (useStackedMetrics) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                MetricColumn("Glucosa media", fmtGlucose(avgReport.overallAverageMgDl), colors.textPrimary)
                                MetricColumn("Desv. estándar (SD)", sdDisplay, colors.textSecondary)
                                MetricColumn(
                                    "Coef. variación (CV)",
                                    "${String.format(Locale.US, "%.1f", dailyPatterns.coefficientOfVariation)}%",
                                    if (dailyPatterns.coefficientOfVariation <= 36.0) colors.mint else colors.highAmber
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MetricColumn("Media", fmtGlucose(avgReport.overallAverageMgDl), colors.textPrimary, Modifier.weight(1f))
                                MetricColumn("SD", sdDisplay, colors.textSecondary, Modifier.weight(1f))
                                MetricColumn(
                                    "CV%",
                                    "${String.format(Locale.US, "%.1f", dailyPatterns.coefficientOfVariation)}%",
                                    if (dailyPatterns.coefficientOfVariation <= 36.0) colors.mint else colors.highAmber,
                                    Modifier.weight(1f)
                                )
                            }
                        }

                        if (dailyPatterns.mage > 0.0) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "MAGE (Amplitud de excursiones)",
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = fmtGlucose(dailyPatterns.mage),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }

                // 4. Desglose por Bloques Horarios Circadianos
                item {
                    ReportUnifiedSection(
                        overline = "BLOQUES HORARIOS (24H)",
                        subtitle = "Ritmo circadiano y recurrencia de eventos bajos",
                        infoTitle = "Criterio Clínico: Bloques Horarios Circadianos",
                        infoDescription = "El análisis en bloques de 6 horas (00:00–06:00, 06:00–12:00, 12:00–18:00, 18:00–24:00) ayuda a detectar hipoglucemias nocturnas inadvertidas y tendencias posprandiales."
                    ) {
                        timeBlocks.forEachIndexed { idx, blockMetric ->
                            val block = blockMetric.block
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = block.displayName,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = block.hourRange,
                                        fontSize = 11.sp,
                                        color = colors.textMuted
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = fmtGlucose(blockMetric.averageGlucose),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = colors.textPrimary
                                    )
                                    val eventsText = if (blockMetric.lowEventsCount == 1) {
                                        "1 evento bajo"
                                    } else {
                                        "${blockMetric.lowEventsCount} eventos bajos"
                                    }
                                    Text(
                                        text = eventsText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (blockMetric.lowEventsCount > 0) colors.lowCoral else colors.mint
                                    )
                                }
                            }
                            if (idx < timeBlocks.lastIndex) {
                                HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                            }
                        }
                    }
                }

                // 5. HbA1c Estimada (Selector GMI Bergenstal / eA1c ADAG)
                item {
                    val primaryPercent = if (useAdagFormula) a1cReport.adagPercent else a1cReport.gmiPercent
                    val primaryMmolMol = if (useAdagFormula) a1cReport.adagMmolMol else a1cReport.gmiMmolMol
                    val secondaryLabel = if (useAdagFormula) "GMI (Bergenstal)" else "eA1c (ADAG)"
                    val secondaryPercent = if (useAdagFormula) a1cReport.gmiPercent else a1cReport.adagPercent
                    val secondaryMmolMol = if (useAdagFormula) a1cReport.gmiMmolMol else a1cReport.adagMmolMol

                    ReportUnifiedSection(
                        overline = if (useAdagFormula) "HBA1C ESTIMADA (ADAG)" else "HBA1C ESTIMADA (GMI)",
                        subtitle = if (useAdagFormula) {
                            "Ecuación clásica ADAG (Nathan et al., 2008)"
                        } else {
                            "Indicador de gestión de glucosa (Bergenstal et al., 2018)"
                        },
                        infoTitle = "Criterio Clínico: GMI vs eA1c (ADAG)",
                        infoDescription = "GMI (Bergenstal, 2018) es el estándar clínico actual para sensores CGM y el informe AGP, aunque tiende a sobreestimar ligeramente por debajo de 6.0%. ADAG (Nathan, 2008) es la ecuación clásica de eA1c con menor sesgo al alza en glucosas medias bajas (100–130 mg/dL). Ninguna sustituye a la HbA1c de laboratorio."
                    ) {
                        // Selector compacto de formula (GMI / eA1c ADAG) persistido en local
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            listOf(
                                true to "eA1c (ADAG)",
                                false to "GMI (Bergenstal)"
                            ).forEach { (isAdagOption, label) ->
                                val isSelected = useAdagFormula == isAdagOption
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (isSelected) colors.mint.copy(alpha = if (colors.isDark) 0.18f else 0.14f)
                                            else colors.surfaceSubtle
                                        )
                                        .border(
                                            if (isSelected) 1.2.dp else 1.dp,
                                            if (isSelected) colors.mint.copy(alpha = 0.72f) else colors.hairlineDivider,
                                            RoundedCornerShape(50)
                                        )
                                        .clickable {
                                            useAdagFormula = isAdagOption
                                            reportPrefs.edit().putBoolean("prefer_adag_a1c", isAdagOption).apply()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.5.sp,
                                        color = if (isSelected) colors.mint else colors.textSecondary
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1f", primaryPercent),
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                color = colors.mint
                            )
                            Text(
                                text = "%",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = "${primaryMmolMol.roundToInt()} mmol/mol (IFCC)",
                                fontSize = 12.5.sp,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }

                        Text(
                            text = "$secondaryLabel: ${String.format(Locale.US, "%.1f", secondaryPercent)}% (${secondaryMmolMol.roundToInt()} mmol/mol)",
                            fontSize = 11.5.sp,
                            color = colors.textMuted,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (a1cReport.isSufficient) {
                                "La muestra cumple la referencia de calidad para interpretar esta estimación."
                            } else {
                                "Muestra parcial; consulta Calidad de datos en Ajustes para más contexto."
                            },
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            color = if (a1cReport.isSufficient) colors.mint else colors.highAmber
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.background)
                                .border(1.dp, colors.hairlineDivider, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Aviso",
                                tint = colors.highAmber,
                                modifier = Modifier
                                    .size(15.dp)
                                    .padding(top = 1.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = ClinicalReportsCalculator.GMI_LEGAL_DISCLAIMER,
                                fontSize = 10.5.sp,
                                color = colors.textSecondary,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }

                // 6. Patrones Diarios (AGP) - compacto con info desplegable
                item {
                    ReportUnifiedSection(
                        overline = "PERFIL AMBULATORIO (AGP)",
                        subtitle = "Superposición modal de las 24 horas en el informe PDF",
                        infoTitle = "Criterio Clínico: Perfil Ambulatorio (AGP)",
                        infoDescription = "La curva modal anidada (AGP) superpone todas las lecturas del periodo en un ciclo diario estándar de 24 horas (00:00 a 23:59) para visualizar excursiones posprandiales y descensos nocturnos recurrentes."
                    ) {
                        Text(
                            text = "Genera el informe PDF para visualizar el resumen completo de patrones diarios y percentiles listo para compartir con tu equipo médico.",
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = colors.textSecondary
                        )
                    }
                }

                // 7. Acciones de exportacion en pildoras limpias
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                HealthDataExporter.shareClinicalReportPdf(
                                    context = context,
                                    readings = effectiveHistoricalReadings,
                                    patientName = patientName,
                                    periodDays = selectedDays,
                                    unit = unit
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.mint,
                                contentColor = if (colors.isDark) Color.Black else Color.White
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "PDF",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Compartir informe PDF", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.surfaceSubtle)
                                .border(1.dp, colors.hairlineDivider, RoundedCornerShape(50))
                                .clickable {
                                    HealthDataExporter.shareCsv(context, effectiveHistoricalReadings, unit, patientName)
                                },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Assessment,
                                contentDescription = "Exportar CSV",
                                tint = colors.mint,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Exportar historial en CSV",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportUnifiedSection(
    overline: String,
    subtitle: String,
    infoTitle: String,
    infoDescription: String,
    trailingHero: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val colors = ClinicalTheme.colors
    var showInfo by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.hairlineDivider, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = overline,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.85.sp,
                        color = colors.textMuted
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(
                                if (showInfo) colors.mint.copy(alpha = 0.16f)
                                else Color.Transparent
                            )
                            .clickable { showInfo = !showInfo },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Ver criterio clínico",
                            tint = if (showInfo) colors.mint else colors.textMuted,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = colors.textSecondary
                )
            }
            if (trailingHero != null) {
                Spacer(modifier = Modifier.width(10.dp))
                trailingHero()
            }
        }

        content()

        AnimatedVisibility(visible = showInfo) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.background)
                    .border(1.dp, colors.hairlineDivider, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = infoTitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.mint
                )
                Text(
                    text = infoDescription,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun TirCategoryRow(label: String, percent: String, dotColor: Color) {
    val colors = ClinicalTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(dotColor, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, fontSize = 12.5.sp, color = colors.textSecondary)
        }
        Text(percent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
    }
}

@Composable
private fun MetricColumn(
    title: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            fontSize = responsive.clampedSp(11f, maxScale = 1.25f),
            color = colors.textMuted,
            maxLines = 1
        )
        Text(
            text = value,
            fontSize = responsive.clampedSp(15.5f, maxScale = 1.25f),
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1
        )
    }
}
