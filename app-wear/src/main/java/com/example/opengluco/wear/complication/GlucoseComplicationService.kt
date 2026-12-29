package com.example.opengluco.wear.complication

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ColorRamp
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.RangedValueComplicationData
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceService
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import com.example.opengluco.core.data.GlucoseUnit
import com.example.opengluco.wear.MainActivity
import com.example.opengluco.wear.R
import com.example.opengluco.wear.service.WearSurfaceUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Proveedor de Complicaciones para esferas de reloj Wear OS (SHORT_TEXT, RANGED_VALUE y LONG_TEXT).
 * Muestra el nivel de glucosa, la flecha de tendencia, la etiqueta "OpenGluco" (sin duplicar
 * la hora de la esfera) y una barra de progreso teñida dinámicamente según el rango clínico actual.
 */
class GlucoseComplicationService : ComplicationDataSourceService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onComplicationActivated(complicationInstanceId: Int, type: ComplicationType) {
        super.onComplicationActivated(complicationInstanceId, type)
        WearSurfaceUpdater.ensurePeriodicSyncScheduled(applicationContext)
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        val icon = buildMonochromaticIcon()
        val previewRamp = buildSolidColorRamp(COLOR_MINT)
        return when (type) {
            ComplicationType.SHORT_TEXT -> {
                ShortTextComplicationData.Builder(
                    text = PlainComplicationText.Builder("112 →").build(),
                    contentDescription = PlainComplicationText.Builder("OpenGluco 112 mg/dL estable").build()
                )
                    .setTitle(PlainComplicationText.Builder(COMPLICATION_TITLE).build())
                    .setMonochromaticImage(icon)
                    .build()
            }
            ComplicationType.RANGED_VALUE -> {
                RangedValueComplicationData.Builder(
                    value = 112f,
                    min = 40f,
                    max = 300f,
                    contentDescription = PlainComplicationText.Builder("OpenGluco 112 mg/dL estable").build()
                )
                    .setText(PlainComplicationText.Builder("112 →").build())
                    .setTitle(PlainComplicationText.Builder(COMPLICATION_TITLE).build())
                    .setMonochromaticImage(icon)
                    .setColorRamp(previewRamp)
                    .build()
            }
            ComplicationType.LONG_TEXT -> {
                LongTextComplicationData.Builder(
                    text = PlainComplicationText.Builder("112 mg/dL →").build(),
                    contentDescription = PlainComplicationText.Builder("OpenGluco 112 mg/dL en rango").build()
                )
                    .setTitle(PlainComplicationText.Builder(COMPLICATION_TITLE).build())
                    .setMonochromaticImage(icon)
                    .build()
            }
            else -> null
        }
    }

    override fun onComplicationRequest(
        request: ComplicationRequest,
        listener: ComplicationRequestListener
    ) {
        WearSurfaceUpdater.ensurePeriodicSyncScheduled(applicationContext)

        serviceScope.launch {
            val snapshot = WearSurfaceUpdater.fetchLatestOrCached(
                context = applicationContext,
                forceNetwork = false
            )
            val tapIntent = PendingIntent.getActivity(
                applicationContext,
                request.complicationInstanceId,
                Intent(applicationContext, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val settings = snapshot.settings
            val last = snapshot.measurement
            val isMmol = settings.unit == GlucoseUnit.MMOL
            val isStale = last == null || last.isStale() || !snapshot.isSensorActive
            val displayVal = last?.getFormattedValue(isMmol) ?: "--"
            val trendSymbol = if (last != null && !isStale) last.trendSymbol else ""
            val shortText = when {
                last == null -> "--"
                trendSymbol.isNotEmpty() -> "$displayVal $trendSymbol"
                else -> displayVal
            }
            val mgdl = last?.numericValue ?: 0.0

            val statusLabel = when {
                last == null -> "Sin datos"
                isStale -> "Sin actualizar"
                mgdl <= 55.0 -> "Urgente bajo"
                mgdl < settings.lowThreshold -> "Bajo"
                mgdl >= 250.0 -> "Muy alto"
                mgdl > settings.highThreshold -> "Alto"
                else -> "En rango"
            }

            val barColorArgb = resolveClinicalBarColorArgb(
                mgdl = mgdl,
                lowThreshold = settings.lowThreshold.toDouble(),
                highThreshold = settings.highThreshold.toDouble(),
                hasValidReading = last != null && !isStale && mgdl > 0.0
            )
            val dynamicColorRamp = buildSolidColorRamp(barColorArgb)

            val longText = if (last != null) {
                val arrowSuffix = if (trendSymbol.isNotEmpty()) " $trendSymbol" else ""
                "$displayVal ${settings.unit.label}$arrowSuffix"
            } else {
                "Sin lectura"
            }
            val contentDesc = "$COMPLICATION_TITLE $longText, $statusLabel"
            val icon = buildMonochromaticIcon()

            val complicationData: ComplicationData? = when (request.complicationType) {
                ComplicationType.SHORT_TEXT -> {
                    ShortTextComplicationData.Builder(
                        text = PlainComplicationText.Builder(shortText).build(),
                        contentDescription = PlainComplicationText.Builder(contentDesc).build()
                    )
                        .setTitle(PlainComplicationText.Builder(COMPLICATION_TITLE).build())
                        .setMonochromaticImage(icon)
                        .setTapAction(tapIntent)
                        .build()
                }
                ComplicationType.RANGED_VALUE -> {
                    RangedValueComplicationData.Builder(
                        value = mgdl.toFloat().coerceIn(40f, 300f),
                        min = 40f,
                        max = 300f,
                        contentDescription = PlainComplicationText.Builder(contentDesc).build()
                    )
                        .setText(PlainComplicationText.Builder(shortText).build())
                        .setTitle(PlainComplicationText.Builder(COMPLICATION_TITLE).build())
                        .setMonochromaticImage(icon)
                        .setColorRamp(dynamicColorRamp)
                        .setTapAction(tapIntent)
                        .build()
                }
                ComplicationType.LONG_TEXT -> {
                    LongTextComplicationData.Builder(
                        text = PlainComplicationText.Builder(longText).build(),
                        contentDescription = PlainComplicationText.Builder(contentDesc).build()
                    )
                        .setTitle(PlainComplicationText.Builder(COMPLICATION_TITLE).build())
                        .setMonochromaticImage(icon)
                        .setTapAction(tapIntent)
                        .build()
                }
                else -> null
            }

            listener.onComplicationData(complicationData)
        }
    }

    private fun buildMonochromaticIcon(): MonochromaticImage {
        return MonochromaticImage.Builder(
            Icon.createWithResource(applicationContext, R.drawable.ic_complication_glucose)
        ).build()
    }

    companion object {
        const val COMPLICATION_TITLE = "OpenGluco"

        // Tokens clinicos oficiales de OpenGluco
        val COLOR_MINT = 0xFF4ADE80.toInt()
        val COLOR_LOW = 0xFFF87171.toInt()
        val COLOR_URGENT_LOW = 0xFFEF4444.toInt()
        val COLOR_HIGH = 0xFFFBBF24.toInt()
        val COLOR_VERY_HIGH = 0xFFFB923C.toInt()
        val COLOR_MUTED = 0xFF94A3B8.toInt()

        internal fun resolveClinicalBarColorArgb(
            mgdl: Double,
            lowThreshold: Double = 70.0,
            highThreshold: Double = 180.0,
            hasValidReading: Boolean = true
        ): Int {
            return when {
                !hasValidReading || mgdl <= 0.0 -> COLOR_MUTED
                mgdl <= 55.0 -> COLOR_URGENT_LOW
                mgdl < lowThreshold -> COLOR_LOW
                mgdl >= 250.0 -> COLOR_VERY_HIGH
                mgdl > highThreshold -> COLOR_HIGH
                else -> COLOR_MINT
            }
        }

        private fun buildSolidColorRamp(colorArgb: Int): ColorRamp {
            // Dos entradas iguales con interpolated = false garantizan compatibilidad total
            // en renderizadores de esferas Wear OS que esperan >= 2 stops en el degradado.
            return ColorRamp(
                colors = intArrayOf(colorArgb, colorArgb),
                interpolated = false
            )
        }
    }
}
