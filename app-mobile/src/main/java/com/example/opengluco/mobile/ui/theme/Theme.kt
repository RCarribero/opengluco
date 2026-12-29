package com.example.opengluco.mobile.ui.theme

import android.app.Activity
import android.graphics.Color as AndroidColor
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat

@Composable
fun LibreMobileTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val clinicalPalette = if (darkTheme) DarkClinicalPalette else LightClinicalPalette

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.setDecorFitsSystemWindows(window, false)
                @Suppress("DEPRECATION")
                window.statusBarColor = AndroidColor.TRANSPARENT
                @Suppress("DEPRECATION")
                window.navigationBarColor = AndroidColor.TRANSPARENT
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isStatusBarContrastEnforced = false
                    window.isNavigationBarContrastEnforced = false
                }
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val systemDensity = LocalDensity.current
    val boundedFontScale = systemDensity.fontScale.coerceIn(MIN_APP_FONT_SCALE, MAX_APP_FONT_SCALE)
    val boundedDensity = remember(systemDensity.density, boundedFontScale) {
        Density(density = systemDensity.density, fontScale = boundedFontScale)
    }
    val responsiveDimensions = rememberResponsiveDimensions(systemFontScaleOverride = systemDensity.fontScale)

    CompositionLocalProvider(
        LocalDensity provides boundedDensity,
        LocalClinicalColors provides clinicalPalette,
        LocalResponsiveDimensions provides responsiveDimensions
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
