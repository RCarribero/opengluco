package com.example.opengluco.wear.tile

import android.content.Context
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.DimensionBuilders.sp
import androidx.wear.protolayout.DimensionBuilders.wrap
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.LayoutElementBuilders.Box
import androidx.wear.protolayout.LayoutElementBuilders.Column
import androidx.wear.protolayout.LayoutElementBuilders.FONT_WEIGHT_BOLD
import androidx.wear.protolayout.LayoutElementBuilders.FONT_WEIGHT_MEDIUM
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER
import androidx.wear.protolayout.LayoutElementBuilders.Layout
import androidx.wear.protolayout.LayoutElementBuilders.Row
import androidx.wear.protolayout.LayoutElementBuilders.Spacer
import androidx.wear.protolayout.LayoutElementBuilders.Text
import androidx.wear.protolayout.LayoutElementBuilders.VERTICAL_ALIGN_CENTER
import androidx.wear.protolayout.ModifiersBuilders.Background
import androidx.wear.protolayout.ModifiersBuilders.Border
import androidx.wear.protolayout.ModifiersBuilders.Clickable
import androidx.wear.protolayout.ModifiersBuilders.Corner
import androidx.wear.protolayout.ModifiersBuilders.Modifiers
import androidx.wear.protolayout.ModifiersBuilders.Padding
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders.Timeline
import androidx.wear.protolayout.TimelineBuilders.TimelineEntry
import androidx.wear.tiles.EventBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import com.example.opengluco.core.data.GlucoseUnit
import com.example.opengluco.wear.MainActivity
import com.example.opengluco.wear.service.WearLiveSnapshot
import com.example.opengluco.wear.service.WearSurfaceUpdater
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Mosaico (Tile) OLED #000000 para Wear OS con nivel de glucosa, flecha de tendencia,
 * hora exacta (24h HH:mm), estado clinico y refresco directo en un toque.
 */
class GlucoseTileService : TileService() {

    private val tileScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onDestroy() {
        tileScope.cancel()
        super.onDestroy()
    }

    override fun onTileEnterEvent(requestParams: EventBuilders.TileEnterEvent) {
        super.onTileEnterEvent(requestParams)
        WearSurfaceUpdater.ensurePeriodicSyncScheduled(applicationContext)
    }

    override fun onTileRequest(requestParams: RequestBuilders.TileRequest): ListenableFuture<TileBuilders.Tile> {
        val future = SettableFuture.create<TileBuilders.Tile>()
        val isManualRefresh = requestParams.currentState.lastClickableId == CLICK_ID_REFRESH

        tileScope.launch {
            try {
                WearSurfaceUpdater.ensurePeriodicSyncScheduled(applicationContext)
                val snapshot = WearSurfaceUpdater.fetchLatestOrCached(
                    context = applicationContext,
                    forceNetwork = isManualRefresh
                )
                if (isManualRefresh) {
                    WearSurfaceUpdater.requestAllSurfaceUpdates(applicationContext)
                }

                val tile = TileBuilders.Tile.Builder()
                    .setResourcesVersion(RESOURCES_VERSION)
                    .setFreshnessIntervalMillis(TILE_FRESHNESS_MS)
                    .setTileTimeline(
                        Timeline.Builder()
                            .addTimelineEntry(
                                TimelineEntry.Builder()
                                    .setLayout(
                                        Layout.Builder()
                                            .setRoot(buildTileLayout(applicationContext, snapshot))
                                            .build()
                                    )
                                    .build()
                            )
                            .build()
                    )
                    .build()
                future.set(tile)
            } catch (e: Exception) {
                future.setException(e)
            }
        }
        return future
    }

    override fun onTileResourcesRequest(requestParams: RequestBuilders.ResourcesRequest): ListenableFuture<ResourceBuilders.Resources> {
        val resources = ResourceBuilders.Resources.Builder()
            .setVersion(RESOURCES_VERSION)
            .build()
        return Futures.immediateFuture(resources)
    }

    private fun buildTileLayout(
        context: Context,
        snapshot: WearLiveSnapshot
    ): LayoutElementBuilders.LayoutElement {
        val settings = snapshot.settings
        val last = snapshot.measurement
        val isMmol = settings.unit == GlucoseUnit.MMOL
        val isStale = last == null || last.isStale() || !snapshot.isSensorActive
        val displayVal = last?.getFormattedValue(isMmol) ?: "--"
        val trendSymbol = if (last != null && !isStale) last.trendSymbol else "--"
        val mgdl = last?.numericValue ?: 0.0
        val timeText = last?.getDisplayTime()?.takeIf { it.isNotBlank() && it != "--:--" }

        val (statusText, statusColorArgb) = when {
            last == null -> "Sin datos" to COLOR_MUTED
            isStale -> "Desactualizado" to COLOR_MUTED
            mgdl <= 55.0 -> "Urgente bajo" to COLOR_URGENT_LOW
            mgdl < settings.lowThreshold -> "Bajo" to COLOR_LOW
            mgdl >= 250.0 -> "Muy alto" to COLOR_VERY_HIGH
            mgdl > settings.highThreshold -> "Alto" to COLOR_HIGH
            mgdl > 0.0 -> "En rango" to COLOR_MINT
            else -> "Sin datos" to COLOR_MUTED
        }

        val headerText = if (timeText != null) "OpenGluco · $timeText" else "OpenGluco"

        val openAppClickable = Clickable.Builder()
            .setId(CLICK_ID_OPEN_APP)
            .setOnClick(
                ActionBuilders.LaunchAction.Builder()
                    .setAndroidActivity(
                        ActionBuilders.AndroidActivity.Builder()
                            .setPackageName(context.packageName)
                            .setClassName(MainActivity::class.java.name)
                            .build()
                    )
                    .build()
            )
            .build()

        val refreshClickable = Clickable.Builder()
            .setId(CLICK_ID_REFRESH)
            .setOnClick(ActionBuilders.LoadAction.Builder().build())
            .build()

        val refreshPill = Box.Builder()
            .setWidth(wrap())
            .setHeight(wrap())
            .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
            .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
            .setModifiers(
                Modifiers.Builder()
                    .setBackground(
                        Background.Builder()
                            .setColor(argb(COLOR_PILL_BG))
                            .setCorner(Corner.Builder().setRadius(dp(16f)).build())
                            .build()
                    )
                    .setBorder(
                        Border.Builder()
                            .setWidth(dp(1f))
                            .setColor(argb(COLOR_PILL_BORDER))
                            .build()
                    )
                    .setPadding(
                        Padding.Builder()
                            .setStart(dp(14f))
                            .setEnd(dp(14f))
                            .setTop(dp(6f))
                            .setBottom(dp(6f))
                            .build()
                    )
                    .setClickable(refreshClickable)
                    .build()
            )
            .addContent(
                Text.Builder()
                    .setText("Actualizar")
                    .setFontStyle(
                        LayoutElementBuilders.FontStyle.Builder()
                            .setSize(sp(11f))
                            .setWeight(FONT_WEIGHT_MEDIUM)
                            .setColor(argb(COLOR_TEXT_PRIMARY))
                            .build()
                    )
                    .build()
            )
            .build()

        return Box.Builder()
            .setWidth(expand())
            .setHeight(expand())
            .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
            .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
            .setModifiers(
                Modifiers.Builder()
                    .setBackground(
                        Background.Builder()
                            .setColor(argb(COLOR_OLED_BLACK))
                            .build()
                    )
                    .setClickable(openAppClickable)
                    .build()
            )
            .addContent(
                Column.Builder()
                    .setWidth(expand())
                    .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
                    .addContent(
                        Text.Builder()
                            .setText(headerText)
                            .setFontStyle(
                                LayoutElementBuilders.FontStyle.Builder()
                                    .setSize(sp(11.5f))
                                    .setWeight(FONT_WEIGHT_MEDIUM)
                                    .setColor(argb(COLOR_MUTED))
                                    .build()
                            )
                            .build()
                    )
                    .addContent(Spacer.Builder().setHeight(dp(4f)).build())
                    .addContent(
                        Row.Builder()
                            .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
                            .addContent(
                                Text.Builder()
                                    .setText(displayVal)
                                    .setFontStyle(
                                        LayoutElementBuilders.FontStyle.Builder()
                                            .setSize(sp(42f))
                                            .setWeight(FONT_WEIGHT_BOLD)
                                            .setColor(argb(statusColorArgb))
                                            .build()
                                    )
                                    .build()
                            )
                            .addContent(Spacer.Builder().setWidth(dp(6f)).build())
                            .addContent(
                                Text.Builder()
                                    .setText(trendSymbol)
                                    .setFontStyle(
                                        LayoutElementBuilders.FontStyle.Builder()
                                            .setSize(sp(26f))
                                            .setWeight(FONT_WEIGHT_BOLD)
                                            .setColor(argb(statusColorArgb))
                                            .build()
                                    )
                                    .build()
                            )
                            .build()
                    )
                    .addContent(Spacer.Builder().setHeight(dp(2f)).build())
                    .addContent(
                        Text.Builder()
                            .setText("${settings.unit.label} · $statusText")
                            .setFontStyle(
                                LayoutElementBuilders.FontStyle.Builder()
                                    .setSize(sp(12f))
                                    .setWeight(FONT_WEIGHT_MEDIUM)
                                    .setColor(argb(COLOR_TEXT_SECONDARY))
                                    .build()
                            )
                            .build()
                    )
                    .addContent(Spacer.Builder().setHeight(dp(12f)).build())
                    .addContent(refreshPill)
                    .build()
            )
            .build()
    }

    companion object {
        private const val RESOURCES_VERSION = "2"
        private const val TILE_FRESHNESS_MS = 120_000L // Refresco automatico cada 2 min
        private const val CLICK_ID_OPEN_APP = "open_app"
        private const val CLICK_ID_REFRESH = "refresh_tile"

        private val COLOR_OLED_BLACK = 0xFF000000.toInt()
        private val COLOR_PILL_BG = 0xFF161B24.toInt()
        private val COLOR_PILL_BORDER = 0xFF263042.toInt()
        private val COLOR_TEXT_PRIMARY = 0xFFF8FAFC.toInt()
        private val COLOR_TEXT_SECONDARY = 0xFFCBD5E1.toInt()
        private val COLOR_MUTED = 0xFF94A3B8.toInt()

        // Tokens clinicos oficiales de OpenGluco
        private val COLOR_MINT = 0xFF4ADE80.toInt()
        private val COLOR_LOW = 0xFFF87171.toInt()
        private val COLOR_URGENT_LOW = 0xFFEF4444.toInt()
        private val COLOR_HIGH = 0xFFFBBF24.toInt()
        private val COLOR_VERY_HIGH = 0xFFFB923C.toInt()
    }
}
