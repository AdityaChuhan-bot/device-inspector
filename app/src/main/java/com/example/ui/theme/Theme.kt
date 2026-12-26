package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalInspectorColors = staticCompositionLocalOf {
    darkInspectorColors(AccentPreset.ELECTRIC_LIME)
}

object InspectorTheme {
    val colors: InspectorColors
        @Composable
        @ReadOnlyComposable
        get() = LocalInspectorColors.current
}

private val InspectorShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentPreset: AccentPreset = AccentPreset.ELECTRIC_LIME,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) {
        darkInspectorColors(accentPreset)
    } else {
        lightInspectorColors(accentPreset)
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = palette.accentContainer,
            onPrimaryContainer = palette.accent,
            secondary = palette.info,
            onSecondary = palette.onAccent,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surfacePrimary,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceSecondary,
            onSurfaceVariant = palette.textSecondary,
            surfaceContainerLowest = palette.background,
            surfaceContainerLow = palette.surfacePrimary,
            surfaceContainer = palette.surfaceSecondary,
            surfaceContainerHigh = palette.surfaceElevated,
            outline = palette.border,
            outlineVariant = palette.borderSubtle,
            error = palette.error,
            onError = palette.onAccent
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = palette.accentContainer,
            onPrimaryContainer = palette.accent,
            secondary = palette.info,
            onSecondary = palette.onAccent,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surfacePrimary,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceSecondary,
            onSurfaceVariant = palette.textSecondary,
            surfaceContainerLowest = palette.background,
            surfaceContainerLow = palette.surfacePrimary,
            surfaceContainer = palette.surfaceSecondary,
            surfaceContainerHigh = palette.surfaceElevated,
            outline = palette.border,
            outlineVariant = palette.borderSubtle,
            error = palette.error,
            onError = palette.onAccent
        )
    }

    CompositionLocalProvider(LocalInspectorColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = InspectorShapes,
            content = content
        )
    }
}
