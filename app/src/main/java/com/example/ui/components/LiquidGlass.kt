package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.ui.theme.InspectorTheme

/**
 * Lightweight, zero-dependency Liquid Glass surface adapter for Jetpack Compose.
 *
 * Emulates layered optical glass (translucent fill, directional specular hairline rim,
 * and soft internal top sheen) without expensive per-item RenderEffect blur inside
 * scrolling lists, ensuring smooth 60–120 fps performance on API 29–36 devices.
 */
enum class LiquidGlassVariant {
    /** Subtle translucent instrument card suitable for dense scrolling dashboards. */
    STANDARD,
    /** Elevated hero/active glass surface with stronger specular rim and inner highlight. */
    ELEVATED,
    /** Compact glass control surface for chips, toggles, and segmented selectors. */
    CONTROL,
    /** Chrome surface for NavigationBar / NavigationRail with understated sheen. */
    NAVIGATION
}

data class LiquidGlassTokens(
    val fillBrush: Brush,
    val borderStroke: BorderStroke,
    val innerHighlight: Brush
)

@Composable
fun rememberLiquidGlassTokens(
    variant: LiquidGlassVariant,
    accentHighlight: Color? = null,
    selected: Boolean = false
): LiquidGlassTokens {
    val colors = InspectorTheme.colors
    val effectiveAccent = accentHighlight ?: colors.accent

    return remember(colors, variant, effectiveAccent, selected) {
        if (colors.isDark) {
            val topAlpha = when (variant) {
                LiquidGlassVariant.ELEVATED -> 0.86f
                LiquidGlassVariant.STANDARD -> 0.80f
                LiquidGlassVariant.CONTROL -> if (selected) 0.22f else 0.64f
                LiquidGlassVariant.NAVIGATION -> 0.88f
            }
            val bottomAlpha = when (variant) {
                LiquidGlassVariant.ELEVATED -> 0.74f
                LiquidGlassVariant.STANDARD -> 0.70f
                LiquidGlassVariant.CONTROL -> if (selected) 0.14f else 0.52f
                LiquidGlassVariant.NAVIGATION -> 0.92f
            }
            val baseColor = when (variant) {
                LiquidGlassVariant.ELEVATED -> colors.surfaceElevated
                LiquidGlassVariant.STANDARD -> colors.surfacePrimary
                LiquidGlassVariant.CONTROL -> if (selected) effectiveAccent else colors.surfaceSecondary
                LiquidGlassVariant.NAVIGATION -> colors.surfacePrimary
            }
            val topColor = baseColor.copy(alpha = topAlpha)
            val bottomColor = baseColor.copy(alpha = bottomAlpha)

            val rimTopLeft = when {
                selected -> effectiveAccent.copy(alpha = 0.78f)
                variant == LiquidGlassVariant.ELEVATED -> Color.White.copy(alpha = 0.24f)
                variant == LiquidGlassVariant.STANDARD -> Color.White.copy(alpha = 0.13f)
                variant == LiquidGlassVariant.CONTROL -> Color.White.copy(alpha = 0.15f)
                else -> Color.White.copy(alpha = 0.11f)
            }
            val rimBottomRight = when {
                selected -> effectiveAccent.copy(alpha = 0.36f)
                variant == LiquidGlassVariant.ELEVATED -> effectiveAccent.copy(alpha = 0.24f)
                else -> colors.border.copy(alpha = 0.68f)
            }

            val sheenAlpha = when (variant) {
                LiquidGlassVariant.ELEVATED -> 0.085f
                LiquidGlassVariant.STANDARD -> 0.045f
                LiquidGlassVariant.CONTROL -> if (selected) 0.12f else 0.04f
                LiquidGlassVariant.NAVIGATION -> 0.03f
            }

            LiquidGlassTokens(
                fillBrush = Brush.linearGradient(colors = listOf(topColor, bottomColor)),
                borderStroke = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(colors = listOf(rimTopLeft, rimBottomRight))
                ),
                innerHighlight = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = sheenAlpha),
                        0.38f to Color.White.copy(alpha = sheenAlpha * 0.25f),
                        1.0f to Color.Transparent
                    )
                )
            )
        } else {
            val baseColor = when (variant) {
                LiquidGlassVariant.ELEVATED -> Color.White
                LiquidGlassVariant.STANDARD -> Color.White
                LiquidGlassVariant.CONTROL -> if (selected) effectiveAccent else colors.surfaceSecondary
                LiquidGlassVariant.NAVIGATION -> Color.White
            }
            val topAlpha = when (variant) {
                LiquidGlassVariant.ELEVATED -> 0.94f
                LiquidGlassVariant.STANDARD -> 0.88f
                LiquidGlassVariant.CONTROL -> if (selected) 0.16f else 0.74f
                LiquidGlassVariant.NAVIGATION -> 0.92f
            }
            val bottomAlpha = when (variant) {
                LiquidGlassVariant.ELEVATED -> 0.84f
                LiquidGlassVariant.STANDARD -> 0.80f
                LiquidGlassVariant.CONTROL -> if (selected) 0.10f else 0.64f
                LiquidGlassVariant.NAVIGATION -> 0.88f
            }
            val rimTopLeft = when {
                selected -> effectiveAccent.copy(alpha = 0.72f)
                variant == LiquidGlassVariant.ELEVATED -> Color.White.copy(alpha = 0.96f)
                else -> Color.White.copy(alpha = 0.88f)
            }
            val rimBottomRight = when {
                selected -> effectiveAccent.copy(alpha = 0.30f)
                variant == LiquidGlassVariant.ELEVATED -> colors.border.copy(alpha = 0.85f)
                else -> colors.border.copy(alpha = 0.75f)
            }
            LiquidGlassTokens(
                fillBrush = Brush.linearGradient(
                    colors = listOf(baseColor.copy(alpha = topAlpha), baseColor.copy(alpha = bottomAlpha))
                ),
                borderStroke = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(colors = listOf(rimTopLeft, rimBottomRight))
                ),
                innerHighlight = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = if (variant == LiquidGlassVariant.ELEVATED) 0.55f else 0.35f),
                        0.45f to Color.White.copy(alpha = 0.08f),
                        1.0f to Color.Transparent
                    )
                )
            )
        }
    }
}

/**
 * Applies a layered Liquid Glass background and top specular sheen inside a clipped shape.
 */
fun Modifier.liquidGlassFill(
    shape: Shape,
    tokens: LiquidGlassTokens
): Modifier = this
    .clip(shape)
    .background(brush = tokens.fillBrush, shape = shape)
    .drawBehind {
        drawRect(brush = tokens.innerHighlight)
    }

/**
 * Restrained ambient optical backdrop drawn behind the navigation shell so translucent
 * Liquid Glass cards and chrome reveal subtle depth without sacrificing text legibility.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = InspectorTheme.colors
    val accentGlow = colors.accent.copy(alpha = if (colors.isDark) 0.085f else 0.06f)
    val coolGlow = colors.info.copy(alpha = if (colors.isDark) 0.07f else 0.055f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .drawBehind {
                val maxDim = size.maxDimension
                // Subtle top-left accent atmospheric pool
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentGlow, Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.08f),
                        radius = maxDim * 0.58f
                    ),
                    radius = maxDim * 0.58f,
                    center = Offset(size.width * 0.14f, size.height * 0.08f)
                )
                // Subtle lower-right cool refraction pool
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(coolGlow, Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.82f),
                        radius = maxDim * 0.54f
                    ),
                    radius = maxDim * 0.54f,
                    center = Offset(size.width * 0.88f, size.height * 0.82f)
                )
            },
        content = content
    )
}
