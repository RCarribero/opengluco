package com.example.opengluco.mobile.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Clases de ancho de ventana según las directrices estándar de Material 3.
 */
enum class WindowWidthClass {
    COMPACT,   // < 600dp: Teléfonos en vertical
    MEDIUM,    // 600dp .. 839dp: Plegables desplegados, tablets pequeñas, teléfonos en horizontal
    EXPANDED   // >= 840dp: Tablets grandes, monitores, modo de escritorio / DeX
}

/**
 * Clases de alto de ventana según las directrices estándar de Material 3.
 */
enum class WindowHeightClass {
    COMPACT,   // < 480dp: Teléfonos en horizontal (altura muy reducida)
    MEDIUM,    // 480dp .. 899dp: Pantallas verticales típicas
    EXPANDED   // >= 900dp: Tablets verticales
}

const val MIN_APP_FONT_SCALE: Float = 0.85f
const val MAX_APP_FONT_SCALE: Float = 1.35f

/**
 * Parámetros de dimensiones y tokens de diseño responsivos calculados dinámicamente.
 */
data class ResponsiveDimensions(
    val widthClass: WindowWidthClass = WindowWidthClass.COMPACT,
    val heightClass: WindowHeightClass = WindowHeightClass.MEDIUM,
    val screenWidthDp: Dp = 360.dp,
    val screenHeightDp: Dp = 800.dp,
    val fontScale: Float = 1.0f,
    val systemFontScale: Float = 1.0f,
    val isLandscape: Boolean = false,
    val isDualColumn: Boolean = false,
    val isNarrowPhone: Boolean = false,
    val isLargeFont: Boolean = false,
    val isExtraLargeFont: Boolean = false,
    val shouldStackActionButtons: Boolean = false,
    val contentMaxWidth: Dp = 1140.dp,
    val dialogMaxWidth: Dp = 520.dp,
    val sheetMaxHeight: Dp = 704.dp,
    val formMaxWidth: Dp = 440.dp,
    val settingsMaxWidth: Dp = 760.dp,
    val horizontalPadding: Dp = 16.dp,
    val cardSpacing: Dp = 16.dp,
    val orbSize: Dp = 120.dp,
    val chartHeight: Dp = 220.dp
) {
    /**
     * Calcula un tamaño de texto en sp acotando el escalado de accesibilidad respecto a la
     * densidad efectiva de la app para evitar desbordes en componentes cerrados (chips, badges,
     * botones o cifras hero).
     */
    fun clampedSp(baseSp: Float, maxScale: Float = 1.22f, minScale: Float = MIN_APP_FONT_SCALE): TextUnit {
        val safeFontScale = fontScale.coerceAtLeast(0.5f)
        val effectiveScale = safeFontScale.coerceIn(minScale, maxScale)
        return (baseSp * (effectiveScale / safeFontScale)).sp
    }
}

val LocalResponsiveDimensions = staticCompositionLocalOf { ResponsiveDimensions() }

/**
 * Cálculo puro de dimensiones responsivas (testeable directamente en JVM).
 */
fun computeResponsiveDimensions(
    widthDp: Dp,
    heightDp: Dp,
    systemFontScale: Float
): ResponsiveDimensions {
    val effectiveFontScale = systemFontScale.coerceIn(MIN_APP_FONT_SCALE, MAX_APP_FONT_SCALE)
    val isLandscape = widthDp > heightDp

    val widthClass = when {
        widthDp < 600.dp -> WindowWidthClass.COMPACT
        widthDp < 840.dp -> WindowWidthClass.MEDIUM
        else -> WindowWidthClass.EXPANDED
    }

    val heightClass = when {
        heightDp < 480.dp -> WindowHeightClass.COMPACT
        heightDp < 900.dp -> WindowHeightClass.MEDIUM
        else -> WindowHeightClass.EXPANDED
    }

    val isNarrow = widthDp < 360.dp
    val isLargeFont = effectiveFontScale >= 1.18f || systemFontScale >= 1.18f
    val isExtraLargeFont = effectiveFontScale >= 1.30f || systemFontScale >= 1.35f
    val shouldStackActionButtons = effectiveFontScale >= 1.25f || (isNarrow && effectiveFontScale >= 1.15f)

    // Doble columna habilitada en tablets y también en móviles en apaisado (cockpit clínico)
    val isDualColumn = (widthClass != WindowWidthClass.COMPACT && heightClass != WindowHeightClass.COMPACT) ||
        (isLandscape && widthDp >= 560.dp)

    val orbSize = when {
        heightClass == WindowHeightClass.COMPACT -> 100.dp
        isNarrow -> 102.dp
        widthClass == WindowWidthClass.COMPACT -> if (isLargeFont) 124.dp else 120.dp
        else -> 132.dp
    }

    val horizontalPadding = when {
        isNarrow -> 12.dp
        widthClass == WindowWidthClass.COMPACT -> 16.dp
        widthClass == WindowWidthClass.MEDIUM -> 20.dp
        else -> 24.dp
    }

    val chartHeight = when {
        heightClass == WindowHeightClass.COMPACT -> 160.dp
        widthClass == WindowWidthClass.COMPACT -> 220.dp
        else -> 260.dp
    }

    val cardSpacing = if (isNarrow) 12.dp else 16.dp
    val sheetMaxHeight = (heightDp * 0.88f).coerceIn(320.dp, 760.dp)

    return ResponsiveDimensions(
        widthClass = widthClass,
        heightClass = heightClass,
        screenWidthDp = widthDp,
        screenHeightDp = heightDp,
        fontScale = effectiveFontScale,
        systemFontScale = systemFontScale,
        isLandscape = isLandscape,
        isDualColumn = isDualColumn,
        isNarrowPhone = isNarrow,
        isLargeFont = isLargeFont,
        isExtraLargeFont = isExtraLargeFont,
        shouldStackActionButtons = shouldStackActionButtons,
        contentMaxWidth = if (widthClass == WindowWidthClass.EXPANDED) 1160.dp else 920.dp,
        dialogMaxWidth = 520.dp,
        sheetMaxHeight = sheetMaxHeight,
        formMaxWidth = 440.dp,
        settingsMaxWidth = 760.dp,
        horizontalPadding = horizontalPadding,
        cardSpacing = cardSpacing,
        orbSize = orbSize,
        chartHeight = chartHeight
    )
}

@Composable
fun rememberResponsiveDimensions(
    systemFontScaleOverride: Float? = null
): ResponsiveDimensions {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val systemFontScale = systemFontScaleOverride ?: density.fontScale

    val widthDp = configuration.screenWidthDp.dp
    val heightDp = configuration.screenHeightDp.dp

    return remember(widthDp, heightDp, systemFontScale) {
        computeResponsiveDimensions(
            widthDp = widthDp,
            heightDp = heightDp,
            systemFontScale = systemFontScale
        )
    }
}
