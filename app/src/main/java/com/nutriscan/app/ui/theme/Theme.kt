package com.nutriscan.app.ui.theme

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class NutriScanColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceVariant: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val primary: Color,              // Botanical Emerald
    val primaryContainer: Color,
    val onPrimary: Color,
    val secondary: Color,            // Deep Navy Accent
    val secondaryContainer: Color,
    val tertiary: Color,             // Metabolic Terracotta
    val tertiaryContainer: Color,
    val primaryAccent: Color,
    val accentCoral: Color,
    val accentLime: Color,
    val accentEmerald: Color,
    val accentNeon: Color,
    val accentAmber: Color,
    val accentBlue: Color,
    val accentRed: Color,
    val macroProteinBg: Color,
    val macroCarbsBg: Color,
    val macroFatsBg: Color,
    val bottomNavBg: Color,
    val bottomNavBorder: Color,
    val fabBrush: Brush
)

val DarkNutriColors = NutriScanColors(
    isDark = true,
    background = Color(0xFF141A16),
    surface = Color(0xFF141A16),
    surfaceContainerLowest = Color(0xFF1B231D),
    surfaceContainerLow = Color(0xFF171E19),
    surfaceContainer = Color(0xFF202A23),
    surfaceContainerHigh = Color(0xFF28342C),
    surfaceVariant = Color(0xFF243028),
    cardBorder = Color(0xFF2E3E33),
    textPrimary = Color(0xFFF1F5F2),
    textSecondary = Color(0xFF98A69C),
    textMuted = Color(0xFF708075),
    primary = Color(0xFF86DE20),              // Signature FitBite Lime
    primaryContainer = Color(0xFF23440C),
    onPrimary = Color(0xFF0D1E05),
    secondary = Color(0xFF60B5F7),            // Clean Hydration Blue
    secondaryContainer = Color(0xFF133B58),
    tertiary = Color(0xFFF58A38),             // Active Burn Orange
    tertiaryContainer = Color(0xFF4D2406),
    primaryAccent = Color(0xFF86DE20),
    accentCoral = Color(0xFFFF6B4A),
    accentLime = Color(0xFF86DE20),
    accentEmerald = Color(0xFF6EC615),
    accentNeon = Color(0xFF8AE029),
    accentAmber = Color(0xFFFBBF24),
    accentBlue = Color(0xFF60B5F7),
    accentRed = Color(0xFFFF5252),
    macroProteinBg = Color(0xFF1E3215),
    macroCarbsBg = Color(0xFF142938),
    macroFatsBg = Color(0xFF332012),
    bottomNavBg = Color(0xFF171F1A),
    bottomNavBorder = Color(0xFF2E3E33),
    fabBrush = Brush.linearGradient(
        listOf(Color(0xFF8EE224), Color(0xFF6EC615))
    )
)

val LightNutriColors = NutriScanColors(
    isDark = false,
    background = Color(0xFFEAF0E9),           // Soft muted sage/stone canvas for card contrast
    surface = Color(0xFFEAF0E9),
    surfaceContainerLowest = Color(0xFFFFFFFF), // Crisp pure white cards
    surfaceContainerLow = Color(0xFFE0E8DF),    // Subtle soft container tint
    surfaceContainer = Color(0xFFD6E2D4),       // Soft container surface
    surfaceContainerHigh = Color(0xFFCCDAC9),   // Chips & inner surfaces
    surfaceVariant = Color(0xFFC3D2BF),
    cardBorder = Color(0xFFDBE5D9),             // Delicate clean border
    textPrimary = Color(0xFF141A16),            // Deep rich black-graphite
    textSecondary = Color(0xFF556358),          // Smooth clean slate
    textMuted = Color(0xFF839286),              // Crisp muted grey
    primary = Color(0xFF7ECE18),                // Signature FitBite Lime Green
    primaryContainer = Color(0xFFDCF5A6),       // Soft Pastel Lime Hero Accent
    onPrimary = Color(0xFF122409),              // High contrast deep forest text on lime
    secondary = Color(0xFF4BA3E3),              // Fresh clean sky blue
    secondaryContainer = Color(0xFFE2F0FD),
    tertiary = Color(0xFFF27A24),               // Energetic orange (steps & burn)
    tertiaryContainer = Color(0xFFFDE8D7),
    primaryAccent = Color(0xFF7ECE18),
    accentCoral = Color(0xFFFF5E36),
    accentLime = Color(0xFF7ECE18),
    accentEmerald = Color(0xFF6EC615),
    accentNeon = Color(0xFF8AE029),
    accentAmber = Color(0xFFF59E0B),
    accentBlue = Color(0xFF4BA3E3),
    accentRed = Color(0xFFE53E3E),
    macroProteinBg = Color(0xFFE6F8BE),         // Soft pastel lime for protein
    macroCarbsBg = Color(0xFFE1F2FE),           // Soft sky for carbs
    macroFatsBg = Color(0xFFFDF0E2),           // Soft orange for fats
    bottomNavBg = Color(0xFFFFFFFF),            // Clean crisp white bottom bar
    bottomNavBorder = Color(0xFFDBE5D9),
    fabBrush = Brush.linearGradient(
        listOf(Color(0xFF8EE224), Color(0xFF70C612))
    )
)

val LocalNutriColors = compositionLocalOf { LightNutriColors }
