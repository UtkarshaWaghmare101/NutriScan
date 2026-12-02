package com.utkarsha.nutriscan.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = NutriGreenPrimary,
    onPrimary = NutriCardSurface,
    primaryContainer = NutriGreenBgLight,
    onPrimaryContainer = NutriGreenDeep,
    secondary = NutriGreenAccent,
    onSecondary = NutriCardSurface,
    background = NutriBackground,
    onBackground = NutriTextPrimary,
    surface = NutriCardSurface,
    onSurface = NutriTextPrimary,
    surfaceVariant = NutriCardBorder,
    onSurfaceVariant = NutriTextSecondary,
    error = NutriRedAlert,
    onError = NutriCardSurface,
    errorContainer = NutriRedBg,
    onErrorContainer = NutriRedText
)

private val DarkColorScheme = darkColorScheme(
    primary = NutriGreenAccent,
    onPrimary = NutriGreenDeep,
    background = NutriTextPrimary,
    onBackground = NutriBackground,
    surface = Color(0xFF242B24),
    onSurface = NutriBackground
)

@Composable
fun NutriScanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}