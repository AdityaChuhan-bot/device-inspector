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
        darkColor = Color(0xFF9BFF2E),
        darkOnColor = Color(0xFF07090C),
        lightColor = Color(0xFF2A7A00),
        lightOnColor = Color(0xFFFFFFFF)
    ),
    EMERALD(
        label = "Emerald",
        darkColor = Color(0xFF34D399),
        darkOnColor = Color(0xFF07090C),
        lightColor = Color(0xFF047857),
        lightOnColor = Color(0xFFFFFFFF)
    ),
    ICE_BLUE(
        label = "Ice Blue",
        darkColor = Color(0xFF60A5FA),
        darkOnColor = Color(0xFF07090C),
        lightColor = Color(0xFF1D4ED8),
        lightOnColor = Color(0xFFFFFFFF)
    ),
    AMBER(
        label = "Amber",
        darkColor = Color(0xFFFBBF24),
        darkOnColor = Color(0xFF07090C),
        lightColor = Color(0xFFB45309),
        lightOnColor = Color(0xFFFFFFFF)
    )
}

@Immutable
data class InspectorColors(
    val isDark: Boolean,
    val background: Color,
    val surfacePrimary: Color,
    val surfaceElevated: Color,
    val surfaceSecondary: Color,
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
    background = Color(0xFF07090C),
    surfacePrimary = Color(0xFF0E1218),
    surfaceElevated = Color(0xFF161B24),
    surfaceSecondary = Color(0xFF1C222E),
    border = Color(0xFF262E3A),
    borderSubtle = Color(0xFF1A2029),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFFB4BEC9),
    textMuted = Color(0xFF6B7585),
    accent = accent.darkColor,
    onAccent = accent.darkOnColor,
    accentContainer = accent.darkColor.copy(alpha = 0.14f),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    error = Color(0xFFF87171),
    info = Color(0xFF60A5FA)
)

fun lightInspectorColors(accent: AccentPreset): InspectorColors = InspectorColors(
    isDark = false,
    background = Color(0xFFF5F7FA),
    surfacePrimary = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFEEF2F6),
    surfaceSecondary = Color(0xFFE4E9F0),
    border = Color(0xFFD0D7E2),
    borderSubtle = Color(0xFFE5EAF0),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    textMuted = Color(0xFF94A3B8),
    accent = accent.lightColor,
    onAccent = accent.lightOnColor,
    accentContainer = accent.lightColor.copy(alpha = 0.12f),
    success = Color(0xFF16A34A),
    warning = Color(0xFFD97706),
    error = Color(0xFFDC2626),
    info = Color(0xFF2563EB)
)
