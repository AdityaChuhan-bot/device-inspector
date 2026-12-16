package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class ThemeModePreference(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

enum class AccentPreset(
    val label: String,
    val darkColor: Color,
    val darkOnColor: Color,
    val lightColor: Color,
    val lightOnColor: Color
) {
    ELECTRIC_LIME(
        label = "Electric Lime",
        darkColor = Color(0xFFA3F36B),
        darkOnColor = Color(0xFF0B0D10),
        lightColor = Color(0xFF2D7A12),
        lightOnColor = Color(0xFFFFFFFF)
    ),
    EMERALD(
        label = "Emerald",
        darkColor = Color(0xFF34D399),
        darkOnColor = Color(0xFF0B0D10),
        lightColor = Color(0xFF058A5E),
        lightOnColor = Color(0xFFFFFFFF)
    ),
    ICE_BLUE(
        label = "Ice Blue",
        darkColor = Color(0xFF56CCF2),
        darkOnColor = Color(0xFF0B0D10),
        lightColor = Color(0xFF0277BD),
        lightOnColor = Color(0xFFFFFFFF)
    ),
    AMBER(
        label = "Precision Amber",
        darkColor = Color(0xFFF4B860),
        darkOnColor = Color(0xFF0B0D10),
        lightColor = Color(0xFFB45309),
        lightOnColor = Color(0xFFFFFFFF)
    )
}

@Immutable
data class InspectorColors(
    val isDark: Boolean,
    val background: Color,
    val surfacePrimary: Color,
    val surfaceSecondary: Color,
    val surfaceElevated: Color,
    val border: Color,
    val borderSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val info: Color
)

fun darkInspectorColors(accent: AccentPreset): InspectorColors = InspectorColors(
    isDark = true,
    background = Color(0xFF0B0D10),
    surfacePrimary = Color(0xFF12161B),
    surfaceSecondary = Color(0xFF191F26),
    surfaceElevated = Color(0xFF202830),
    border = Color(0xFF252E38),
    borderSubtle = Color(0xFF1A212A),
    textPrimary = Color(0xFFF4F6F8),
    textSecondary = Color(0xFF929BA6),
    textMuted = Color(0xFF66707D),
    accent = accent.darkColor,
    onAccent = accent.darkOnColor,
    accentContainer = accent.darkColor.copy(alpha = 0.14f),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFF4B860),
    error = Color(0xFFFF6868),
    info = Color(0xFF60A5FA)
)

fun lightInspectorColors(accent: AccentPreset): InspectorColors = InspectorColors(
    isDark = false,
    background = Color(0xFFF4F6F9),
    surfacePrimary = Color(0xFFFFFFFF),
    surfaceSecondary = Color(0xFFEBEFF4),
    surfaceElevated = Color(0xFFE1E7EE),
    border = Color(0xFFD0D8E2),
    borderSubtle = Color(0xFFE3E8EF),
    textPrimary = Color(0xFF0E1318),
    textSecondary = Color(0xFF525E6B),
    textMuted = Color(0xFF7B8694),
    accent = accent.lightColor,
    onAccent = accent.lightOnColor,
    accentContainer = accent.lightColor.copy(alpha = 0.12f),
    success = Color(0xFF15803D),
    warning = Color(0xFFB45309),
    error = Color(0xFFDC2626),
    info = Color(0xFF1D4ED8)
)
