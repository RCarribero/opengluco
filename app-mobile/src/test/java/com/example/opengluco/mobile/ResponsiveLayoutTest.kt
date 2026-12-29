package com.example.opengluco.mobile

import androidx.compose.ui.unit.dp
import com.example.opengluco.mobile.ui.theme.MAX_APP_FONT_SCALE
import com.example.opengluco.mobile.ui.theme.MIN_APP_FONT_SCALE
import com.example.opengluco.mobile.ui.theme.WindowHeightClass
import com.example.opengluco.mobile.ui.theme.WindowWidthClass
import com.example.opengluco.mobile.ui.theme.computeResponsiveDimensions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResponsiveLayoutTest {

    @Test
    fun computeResponsiveDimensions_capsExtremeSystemFontScale() {
        val extremeLarge = computeResponsiveDimensions(
            widthDp = 360.dp,
            heightDp = 780.dp,
            systemFontScale = 1.75f
        )
        assertEquals(MAX_APP_FONT_SCALE, extremeLarge.fontScale, 0.0001f)
        assertEquals(1.75f, extremeLarge.systemFontScale, 0.0001f)
        assertTrue(extremeLarge.isLargeFont)
        assertTrue(extremeLarge.isExtraLargeFont)
        assertTrue(extremeLarge.shouldStackActionButtons)

        val extremeSmall = computeResponsiveDimensions(
            widthDp = 412.dp,
            heightDp = 915.dp,
            systemFontScale = 0.60f
        )
        assertEquals(MIN_APP_FONT_SCALE, extremeSmall.fontScale, 0.0001f)
        assertEquals(0.60f, extremeSmall.systemFontScale, 0.0001f)
        assertFalse(extremeSmall.isLargeFont)
        assertFalse(extremeSmall.shouldStackActionButtons)
    }

    @Test
    fun computeResponsiveDimensions_narrowPhoneWithModeratelyLargeFontStacksButtons() {
        val narrowNormal = computeResponsiveDimensions(
            widthDp = 320.dp,
            heightDp = 640.dp,
            systemFontScale = 1.0f
        )
        assertTrue(narrowNormal.isNarrowPhone)
        assertFalse(narrowNormal.shouldStackActionButtons)
        assertEquals(12.dp, narrowNormal.horizontalPadding)
        assertEquals(12.dp, narrowNormal.cardSpacing)

        val narrowEnlarged = computeResponsiveDimensions(
            widthDp = 320.dp,
            heightDp = 640.dp,
            systemFontScale = 1.15f
        )
        assertTrue(narrowEnlarged.isNarrowPhone)
        assertTrue(narrowEnlarged.shouldStackActionButtons)

        val standardPhoneLarge = computeResponsiveDimensions(
            widthDp = 412.dp,
            heightDp = 915.dp,
            systemFontScale = 1.25f
        )
        assertFalse(standardPhoneLarge.isNarrowPhone)
        assertTrue(standardPhoneLarge.isLargeFont)
        assertTrue(standardPhoneLarge.shouldStackActionButtons)
    }

    @Test
    fun computeResponsiveDimensions_sheetMaxHeightScalesAndClamps() {
        val compactLandscape = computeResponsiveDimensions(
            widthDp = 640.dp,
            heightDp = 320.dp,
            systemFontScale = 1.0f
        )
        assertEquals(WindowHeightClass.COMPACT, compactLandscape.heightClass)
        assertEquals(320.dp, compactLandscape.sheetMaxHeight)

        val typicalPhone = computeResponsiveDimensions(
            widthDp = 360.dp,
            heightDp = 700.dp,
            systemFontScale = 1.0f
        )
        assertEquals(616.dp, typicalPhone.sheetMaxHeight)

        val largeTablet = computeResponsiveDimensions(
            widthDp = 900.dp,
            heightDp = 1280.dp,
            systemFontScale = 1.0f
        )
        assertEquals(WindowWidthClass.EXPANDED, largeTablet.widthClass)
        assertTrue(largeTablet.isDualColumn)
        assertEquals(760.dp, largeTablet.sheetMaxHeight)
    }

    @Test
    fun clampedSp_preventsOverscalingPastRequestedCeiling() {
        val dimsAtMax = computeResponsiveDimensions(
            widthDp = 360.dp,
            heightDp = 800.dp,
            systemFontScale = 1.60f
        )
        // Effective density fontScale is capped at 1.35f.
        // Clamping a 14sp label to maxScale = 1.15f must render at 14 * 1.15 = 16.1dp after Compose multiplies by fontScale.
        val clamped = dimsAtMax.clampedSp(14f, maxScale = 1.15f)
        val renderedDpEquivalent = clamped.value * dimsAtMax.fontScale
        assertEquals(14f * 1.15f, renderedDpEquivalent, 0.01f)

        // When fontScale is 1.0f (within [0.85, 1.15]), clampedSp preserves exact baseSp.
        val dimsNormal = computeResponsiveDimensions(
            widthDp = 412.dp,
            heightDp = 915.dp,
            systemFontScale = 1.0f
        )
        assertEquals(14f, dimsNormal.clampedSp(14f, maxScale = 1.15f).value, 0.001f)
    }
}
