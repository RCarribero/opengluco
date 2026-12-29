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
 * Muestra el nivel de glucosa, la flecha de tendencia y la hora exacta (24h HH:mm), refrescando
 * automaticamente en segundo plano cuando la lectura local supera los 90 segundos.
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
        return when (type) {
            ComplicationType.SHORT_TEXT -> {
                ShortTextComplicationData.Builder(
                    text = PlainComplicationText.Builder("112 →").build(),
                    contentDescription = PlainComplicationText.Builder("Glucosa 112 mg/dL estable").build()
                )
                    .setTitle(PlainComplicationText.Builder("13:05").build())
                    .setMonochromaticImage(icon)
                    .build()
            }
            ComplicationType.RANGED_VALUE -> {
                RangedValueComplicationData.Builder(
                    value = 112f,
                    min = 40f,
                    max = 300f,
                    contentDescription = PlainComplicationText.Builder("Glucosa 112 mg/dL estable").build()
                )
                    .setText(PlainComplicationText.Builder("112 →").build())
                    .setTitle(PlainComplicationText.Builder("13:05").build())
                    .setMonochromaticImage(icon)
                    .setColorRamp(CLINICAL_COLOR_RAMP)
                    .build()
            }
            ComplicationType.LONG_TEXT -> {
                LongTextComplicationData.Builder(
                    text = PlainComplicationText.Builder("112 mg/dL →").build(),
                    contentDescription = PlainComplicationText.Builder("Glucosa 112 mg/dL en rango").build()
                )
                    .setTitle(PlainComplicationText.Builder("En rango · 13:05").build())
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
            val timeFormatted = last?.getDisplayTime()?.takeIf { it.isNotBlank() && it != "--:--" }
            val shortTitle = timeFormatted ?: "GLU"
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

            val longText = if (last != null) {
                val arrowSuffix = if (trendSymbol.isNotEmpty()) " $trendSymbol" else ""
                "$displayVal ${settings.unit.label}$arrowSuffix"
            } else {
                "Sin lectura"
            }
            val longTitle = if (timeFormatted != null) "$statusLabel · $timeFormatted" else statusLabel
            val contentDesc = "Glucosa $longText, $longTitle"
            val icon = buildMonochromaticIcon()

            val complicationData: ComplicationData? = when (request.complicationType) {
                ComplicationType.SHORT_TEXT -> {
                    ShortTextComplicationData.Builder(
                        text = PlainComplicationText.Builder(shortText).build(),
                        contentDescription = PlainComplicationText.Builder(contentDesc).build()
                    )
                        .setTitle(PlainComplicationText.Builder(shortTitle).build())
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
                        .setTitle(PlainComplicationText.Builder(shortTitle).build())
                        .setMonochromaticImage(icon)
                        .setColorRamp(CLINICAL_COLOR_RAMP)
                        .setTapAction(tapIntent)
                        .build()
                }
                ComplicationType.LONG_TEXT -> {
                    LongTextComplicationData.Builder(
                        text = PlainComplicationText.Builder(longText).build(),
                        contentDescription = PlainComplicationText.Builder(contentDesc).build()
                    )
                        .setTitle(PlainComplicationText.Builder(longTitle).build())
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
        private val CLINICAL_COLOR_RAMP = ColorRamp(
            colors = intArrayOf(
                0xFFEF4444.toInt(), // Urgente bajo
                0xFF4ADE80.toInt(), // En rango
                0xFFFBBF24.toInt(), // Alto
                0xFFFB923C.toInt()  // Muy alto
            ),
            interpolated = true
        )
    }
}
