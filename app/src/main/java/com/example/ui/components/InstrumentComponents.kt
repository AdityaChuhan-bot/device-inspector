package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InspectorTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MonoTabularStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class TelemetryStatus {
    MEASURED,
    CALCULATED,
    OPTIMAL,
    WARNING,
    ERROR,
    UNAVAILABLE
}

@Composable
fun PrecisionCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    glass: Boolean = true,
    glassAccent: Color? = null,
    shimmerEnabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = InspectorTheme.colors
    val shape = RoundedCornerShape(16.dp)
    val elevation = if (elevated) 4.dp else 1.dp
    val effectiveAccent = glassAccent ?: colors.accent
    val glassTokens = rememberLiquidGlassTokens(
        variant = if (elevated) LiquidGlassVariant.ELEVATED else LiquidGlassVariant.STANDARD,
        accentHighlight = glassAccent
    )
    val surfaceColor = if (glass) Color.Transparent else {
        if (elevated) colors.surfaceElevated else colors.surfacePrimary
    }
    val border = if (glass) glassTokens.borderStroke else BorderStroke(1.dp, colors.border)

    val shimmerProgress = if (glass && shimmerEnabled) {
        val phaseOffsetMs = remember(elevated, glassAccent) {
            val base = if (elevated) 0 else 950
            val accentShift = (glassAccent?.hashCode()?.let { abs(it) % 1400 }) ?: 0
            (base + accentShift) % 2400
        }
        val shimmerTransition = rememberInfiniteTransition(label = "liquid_glass_shimmer")
        shimmerTransition.animateFloat(
            initialValue = -0.35f,
            targetValue = 2.45f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 6800,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart,
                initialStartOffset = StartOffset(phaseOffsetMs)
            ),
            label = "liquid_glass_shimmer_progress"
        )
    } else {
        null
    }

    val contentModifier = Modifier
        .let {
            if (glass) {
                it.liquidGlassFill(shape, glassTokens)
            } else {
                it
            }
        }
        .let {
            if (shimmerProgress != null) {
                it.liquidGlassShimmer(
                    progressProvider = { shimmerProgress.value },
                    isDark = colors.isDark,
                    elevated = elevated,
                    accent = effectiveAccent
                )
            } else {
                it
            }
        }
        .padding(contentPadding)

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = surfaceColor,
            tonalElevation = if (glass) 0.dp else elevation,
            shadowElevation = if (colors.isDark && glass) 0.dp else elevation,
            border = border
        ) {
            Column(modifier = contentModifier, content = content)
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = surfaceColor,
            tonalElevation = if (glass) 0.dp else elevation,
            shadowElevation = if (colors.isDark && glass) 0.dp else elevation,
            border = border
        ) {
            Column(modifier = contentModifier, content = content)
        }
    }
}

/**
 * Draws a subtle diagonal optical shimmer and matching top-edge hairline glint across a
 * Liquid Glass surface. Reads [progressProvider] inside [drawBehind] to avoid recompositions
 * during animation frames. The band sweeps across the card during the first portion of its
 * cycle and rests offscreen afterward so it reads as calm specular reflection rather than a
 * busy loading shimmer.
 */
private fun Modifier.liquidGlassShimmer(
    progressProvider: () -> Float,
    isDark: Boolean,
    elevated: Boolean,
    accent: Color
): Modifier = drawBehind {
    val progress = progressProvider()
    if (progress <= -0.30f || progress >= 1.35f) return@drawBehind

    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@drawBehind

    val bandWidth = (w * 0.42f).coerceAtLeast(80.dp.toPx())
    val centerX = progress * (w + bandWidth) - bandWidth * 0.5f

    val peakWhiteAlpha = when {
        isDark && elevated -> 0.068f
        isDark -> 0.042f
        elevated -> 0.38f
        else -> 0.26f
    }
    val peakAccentAlpha = when {
        isDark && elevated -> 0.028f
        isDark -> 0.016f
        else -> 0.045f
    }

    // Soft diagonal specular reflection band
    val diagonalBrush = Brush.linearGradient(
        colorStops = arrayOf(
            0.0f to Color.Transparent,
            0.36f to accent.copy(alpha = peakAccentAlpha * 0.5f),
            0.50f to Color.White.copy(alpha = peakWhiteAlpha),
            0.64f to accent.copy(alpha = peakAccentAlpha),
            1.0f to Color.Transparent
        ),
        start = Offset(centerX - bandWidth * 0.65f, 0f),
        end = Offset(centerX + bandWidth * 0.65f, h * 0.85f)
    )
    drawRect(brush = diagonalBrush)

    // Crisp matching glint along the top optical rim
    val edgeGlintAlpha = if (isDark) {
        if (elevated) 0.24f else 0.14f
    } else {
        if (elevated) 0.72f else 0.50f
    }
    val edgeBrush = Brush.horizontalGradient(
        colorStops = arrayOf(
            0.0f to Color.Transparent,
            0.5f to Color.White.copy(alpha = edgeGlintAlpha),
            1.0f to Color.Transparent
        ),
        startX = centerX - bandWidth * 0.45f,
        endX = centerX + bandWidth * 0.45f
    )
    drawRect(
        brush = edgeBrush,
        topLeft = Offset.Zero,
        size = Size(width = w, height = 1.5.dp.toPx())
    )
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = InspectorTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 1.15.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    status: TelemetryStatus,
    modifier: Modifier = Modifier
) {
    val colors = InspectorTheme.colors
    val tint = when (status) {
        TelemetryStatus.MEASURED -> colors.accent
        TelemetryStatus.CALCULATED -> colors.info
        TelemetryStatus.OPTIMAL -> colors.success
        TelemetryStatus.WARNING -> colors.warning
        TelemetryStatus.ERROR -> colors.error
        TelemetryStatus.UNAVAILABLE -> colors.textMuted
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = tint.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.36f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(tint)
            )
            Text(
                text = label.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MiniMonoStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = InspectorTheme.colors.textPrimary
) {
    val colors = InspectorTheme.colors
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(Locale.getDefault()),
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = value,
            style = MonoTabularStyle.merge(
                MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                )
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SpecRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    copyable: Boolean = true,
    hapticsEnabled: Boolean = true,
    isUnavailable: Boolean = false,
    tag: String? = null,
    showDivider: Boolean = true
) {
    val colors = InspectorTheme.colors
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1400)
            copied = false
        }
    }

    val rowModifier = modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .let { base ->
            if (copyable && !isUnavailable) {
                base.clickable {
                    clipboard.setText(AnnotatedString(value))
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    copied = true
                }
            } else {
                base
            }
        }
        .padding(vertical = 10.dp)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = rowModifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(0.45f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!tag.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colors.surfaceSecondary,
                        border = BorderStroke(1.dp, colors.borderSubtle)
                    ) {
                        Text(
                            text = tag.uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.weight(0.55f),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    style = MonoTabularStyle.merge(
                        MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isUnavailable) FontWeight.Normal else FontWeight.Medium
                        )
                    ),
                    color = if (isUnavailable) colors.textMuted else colors.textPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (copied) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Copied",
                        tint = colors.accent,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        if (showDivider) {
            HorizontalDivider(
                thickness = 1.dp,
                color = colors.borderSubtle
            )
        }
    }
}

@Composable
fun ExpandableHardwareSection(
    title: String,
    summaryValue: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = InspectorTheme.colors
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "chevron"
    )

    PrecisionCard(
        modifier = modifier.let { if (testTag != null) it.testTag(testTag) else it },
        elevated = expanded,
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!badge.isNullOrBlank()) {
                        StatusPill(label = badge, status = TelemetryStatus.MEASURED)
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = summaryValue,
                    style = MonoTabularStyle.merge(MaterialTheme.typography.bodySmall),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                tint = colors.textSecondary,
                modifier = Modifier
                    .size(22.dp)
                    .rotate(rotation)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = tween(220)) + fadeIn(),
            exit = shrinkVertically(animationSpec = tween(180)) + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
            ) {
                HorizontalDivider(thickness = 1.dp, color = colors.border)
                Spacer(modifier = Modifier.height(4.dp))
                content()
            }
        }
    }
}

/**
 * Animated 270° precision arc gauge with smooth power-on entry sweep,
 * subtle perimeter ticks, gradient progress arc, ambient breathing tip glow,
 * and a live sonar pulse effect triggered whenever real-time metrics update.
 */
@Composable
fun ArcGauge(
    progress: Float,
    valueText: String,
    label: String,
    modifier: Modifier = Modifier,
    unitText: String = "",
    size: Dp = 112.dp,
    strokeWidth: Dp = 7.dp,
    accentColor: Color = InspectorTheme.colors.accent,
    entryDelayMs: Int = 0,
    enableLivePulse: Boolean = true
) {
    val colors = InspectorTheme.colors
    val clamped = progress.coerceIn(0f, 1f)

    // Smooth entry and live-update state (read inside draw/graphicsLayer phases to avoid recomposition)
    val progressAnim = remember { Animatable(0f) }
    val entryAlpha = remember { Animatable(0f) }
    val entryScale = remember { Animatable(0.90f) }
    val updatePulse = remember { Animatable(1f) } // 0f = peak pulse, 1f = settled/idle

    var hasEntered by remember { mutableStateOf(false) }
    var lastProgress by remember { mutableStateOf(clamped) }
    var lastValueText by remember { mutableStateOf(valueText) }

    LaunchedEffect(Unit) {
        if (entryDelayMs > 0) delay(entryDelayMs.toLong())
        launch {
            entryAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing)
            )
        }
        launch {
            entryScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
            )
        }
    }

    LaunchedEffect(clamped, valueText) {
        if (!hasEntered) {
            hasEntered = true
            lastProgress = clamped
            lastValueText = valueText
            if (entryDelayMs > 0) delay(entryDelayMs.toLong())
            progressAnim.animateTo(
                targetValue = clamped,
                animationSpec = tween(durationMillis = 880, easing = FastOutSlowInEasing)
            )
        } else {
            val changed = abs(clamped - lastProgress) > 0.002f || valueText != lastValueText
            lastProgress = clamped
            lastValueText = valueText
            if (changed && enableLivePulse) {
                launch {
                    updatePulse.snapTo(0f)
                    updatePulse.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
                    )
                }
            }
            progressAnim.animateTo(
                targetValue = clamped,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
    }

    // Subtle ambient breathing cycle for live instrumentation feel
    val breathTransition = rememberInfiniteTransition(label = "arcHeartbeat")
    val ambientBreath = breathTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arcAmbientBreath"
    )

    val tipHighlight = remember(accentColor, colors.isDark) {
        if (colors.isDark) lerp(accentColor, Color.White, 0.35f) else accentColor
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = entryAlpha.value }
        ) {
            val curProgress = progressAnim.value.coerceIn(0f, 1f)
            val pulseVal = updatePulse.value.coerceIn(0f, 1f)
            val pulseActive = if (enableLivePulse) (1f - pulseVal).coerceIn(0f, 1f) else 0f
            val breath = if (enableLivePulse) ambientBreath.value else 0f

            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f + 7f
            val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
            val topLeft = Offset(inset, inset)
            val startAngle = 135f
            val sweepTotal = 270f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val arcRadius = arcSize.minDimension / 2f

            // Subtle precision tick marks along outer perimeter with tip shimmer during updates
            val tickOuterR = this.size.minDimension / 2f - 1f
            val tickInnerR = tickOuterR - 3.5f
            val tickCount = 24
            for (i in 0..tickCount) {
                val frac = i.toFloat() / tickCount
                val deg = startAngle + (sweepTotal * frac)
                val rad = deg * (PI / 180.0)
                val p1 = Offset(
                    x = center.x + (tickInnerR * cos(rad)).toFloat(),
                    y = center.y + (tickInnerR * sin(rad)).toFloat()
                )
                val p2 = Offset(
                    x = center.x + (tickOuterR * cos(rad)).toFloat(),
                    y = center.y + (tickOuterR * sin(rad)).toFloat()
                )
                val isActiveTick = frac <= curProgress
                val tipProximity = if (pulseActive > 0.01f && curProgress > 0.005f) {
                    (1f - abs(frac - curProgress) / 0.14f).coerceIn(0f, 1f) * pulseActive
                } else {
                    0f
                }
                val tickColor = when {
                    tipProximity > 0.05f -> lerp(
                        if (isActiveTick) accentColor.copy(alpha = 0.72f) else colors.border,
                        tipHighlight,
                        tipProximity * 0.85f
                    )
                    isActiveTick -> accentColor.copy(alpha = 0.68f + 0.12f * breath)
                    else -> colors.border
                }
                val baseStroke = if (i % 6 == 0) 1.6f else 1f
                drawLine(
                    color = tickColor,
                    start = p1,
                    end = p2,
                    strokeWidth = baseStroke + tipProximity * 0.9f
                )
            }

            // Track arc (270°)
            drawArc(
                color = colors.surfaceSecondary,
                startAngle = startAngle,
                sweepAngle = sweepTotal,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Gradient progress arc aligned to startAngle = 135°
            if (curProgress > 0.005f) {
                val progressSweep = sweepTotal * curProgress
                val sweepBrush = Brush.sweepGradient(
                    colorStops = arrayOf(
                        0.0f to accentColor.copy(alpha = 0.45f),
                        0.4f to accentColor.copy(alpha = 0.85f),
                        0.75f to tipHighlight,
                        1.0f to accentColor.copy(alpha = 0.45f)
                    ),
                    center = center
                )
                rotate(degrees = startAngle, pivot = center) {
                    drawArc(
                        brush = sweepBrush,
                        startAngle = 0f,
                        sweepAngle = progressSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }

                // Leading tip coordinate
                val tipAngleRad = (startAngle + progressSweep) * (PI / 180.0)
                val tipCenter = Offset(
                    x = center.x + (arcRadius * cos(tipAngleRad)).toFloat(),
                    y = center.y + (arcRadius * sin(tipAngleRad)).toFloat()
                )

                // Expanding sonar ring emitted on real-time metric updates
                if (pulseActive > 0.01f) {
                    val ringRadius = strokePx * (0.55f + 2.25f * pulseVal)
                    val ringAlpha = pulseActive * (if (colors.isDark) 0.62f else 0.40f)
                    drawCircle(
                        color = accentColor.copy(alpha = ringAlpha),
                        radius = ringRadius,
                        center = tipCenter,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }

                // Ambient breathing glow + transient update halo bloom
                val haloRadius = strokePx * (1.72f + 0.30f * breath + 0.55f * pulseActive)
                val baseHaloAlpha = if (colors.isDark) 0.46f else 0.22f
                val haloAlpha = (baseHaloAlpha + 0.12f * breath + 0.28f * pulseActive).coerceIn(0f, 0.90f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = haloAlpha),
                            Color.Transparent
                        ),
                        center = tipCenter,
                        radius = haloRadius
                    ),
                    radius = haloRadius,
                    center = tipCenter
                )
                drawCircle(
                    color = tipHighlight,
                    radius = strokePx * (0.48f + 0.14f * pulseActive),
                    center = tipCenter
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .graphicsLayer {
                    val pulseVal = updatePulse.value.coerceIn(0f, 1f)
                    val kick = if (enableLivePulse && pulseVal < 0.999f) {
                        sin((1f - pulseVal) * PI).toFloat().coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    val scale = entryScale.value * (1f + 0.045f * kick)
                    alpha = entryAlpha.value
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                maxLines = 1
            )
            if (unitText.isNotEmpty()) {
                Text(
                    text = unitText,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TelemetrySparkline(
    samples: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = InspectorTheme.colors.accent,
    minBound: Float? = null,
    maxBound: Float? = null,
    height: Dp = 64.dp,
    emptyLabel: String = "Collecting samples..."
) {
    val colors = InspectorTheme.colors
    if (samples.size < 2) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surfaceSecondary.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyLabel,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
        }
        return
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val minV = minBound ?: (samples.minOrNull() ?: 0f)
        val maxV = maxBound ?: (samples.maxOrNull() ?: 1f)
        val range = (maxV - minV).let { if (it <= 0.0001f) 1f else it }

        val w = size.width
        val h = size.height
        val padY = 6f
        val drawH = (h - padY * 2f).coerceAtLeast(1f)

        // Subtle horizontal baseline grid
        for (i in 0..2) {
            val gy = padY + drawH * (i / 2f)
            drawLine(
                color = colors.borderSubtle,
                start = Offset(0f, gy),
                end = Offset(w, gy),
                strokeWidth = 1f
            )
        }

        val stepX = w / (samples.size - 1).coerceAtLeast(1)
        val linePath = Path()
        val fillPath = Path()

        samples.forEachIndexed { idx, value ->
            val x = idx * stepX
            val norm = ((value - minV) / range).coerceIn(0f, 1f)
            val y = padY + drawH * (1f - norm)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
            if (idx == samples.lastIndex) {
                fillPath.lineTo(x, h)
                fillPath.close()
            }
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    lineColor.copy(alpha = 0.28f),
                    lineColor.copy(alpha = 0.0f)
                )
            )
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Glowing last sample indicator dot
        val lastNorm = ((samples.last() - minV) / range).coerceIn(0f, 1f)
        val lastY = padY + drawH * (1f - lastNorm)
        drawCircle(
            color = lineColor.copy(alpha = 0.28f),
            radius = 7.dp.toPx(),
            center = Offset(w, lastY)
        )
        drawCircle(
            color = lineColor,
            radius = 3.5.dp.toPx(),
            center = Offset(w, lastY)
        )
    }
}

/**
 * Precision multi-axis real-time oscilloscope graph for multi-channel sensors
 * (accelerometer, gyroscope, magnetometer, gravity, linear acceleration, rotation vector).
 * Supports per-axis trace toggling, auto-scaled bounds, zero-axis baseline, and live/min/max stats.
 */
@Composable
fun MultiAxisOscilloscope(
    samples: List<List<Float>>,
    axisLabels: List<String>,
    unit: String,
    modifier: Modifier = Modifier,
    height: Dp = 156.dp,
    emptyLabel: String = "Waiting for sensor samples..."
) {
    val colors = InspectorTheme.colors
    val axisColors = listOf(colors.accent, colors.info, colors.warning, colors.error)
    val channelCount = (samples.maxOfOrNull { it.size } ?: axisLabels.size).coerceIn(1, 4)

    var visibleAxes by remember(channelCount) {
        mutableStateOf(List(channelCount) { true })
    }

    val effectiveVisible = List(channelCount) { idx ->
        visibleAxes.getOrElse(idx) { true }
    }

    // Gather finite values strictly from visible channels for crisp auto-scaling
    val visibleValues = remember(samples, effectiveVisible) {
        buildList {
            for (frame in samples) {
                for (ch in 0 until channelCount) {
                    if (effectiveVisible[ch]) {
                        frame.getOrNull(ch)?.takeIf { it.isFinite() }?.let { add(it) }
                    }
                }
            }
        }
    }

    val rawMin = visibleValues.minOrNull() ?: -1f
    val rawMax = visibleValues.maxOrNull() ?: 1f
    val pad = ((rawMax - rawMin) * 0.12f).coerceAtLeast(0.05f)
    val minBound = rawMin - pad
    val maxBound = rawMax + pad
    val range = (maxBound - minBound).coerceAtLeast(0.001f)

    Column(modifier = modifier.fillMaxWidth()) {
        // Canvas Oscilloscope Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceSecondary.copy(alpha = 0.72f))
        ) {
            if (samples.size < 2 || visibleValues.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (samples.size >= 2) "Enable at least one axis below" else emptyLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                }
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

                    // Horizontal grid lines (quartiles)
                    for (i in 0..4) {
                        val gy = h * (i / 4f)
                        drawLine(
                            color = colors.borderSubtle,
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1f
                        )
                    }

                    // Highlighted dashed zero-baseline when range spans negative to positive
                    if (minBound < 0f && maxBound > 0f) {
                        val zeroNorm = ((0f - minBound) / range).coerceIn(0f, 1f)
                        val zeroY = h * (1f - zeroNorm)
                        drawLine(
                            color = colors.textMuted.copy(alpha = 0.55f),
                            start = Offset(0f, zeroY),
                            end = Offset(w, zeroY),
                            strokeWidth = 1.4f,
                            pathEffect = dash
                        )
                    }

                    // Vertical sweep guides
                    for (i in 1..3) {
                        val gx = w * (i / 4f)
                        drawLine(
                            color = colors.borderSubtle.copy(alpha = 0.7f),
                            start = Offset(gx, 0f),
                            end = Offset(gx, h),
                            strokeWidth = 1f
                        )
                    }

                    val stepX = w / (samples.size - 1).coerceAtLeast(1)

                    // Draw each visible axis trace
                    for (ch in 0 until channelCount) {
                        if (!effectiveVisible[ch]) continue
                        val lineColor = axisColors[ch % axisColors.size]
                        val path = Path()
                        var started = false
                        var lastX = 0f
                        var lastY = h / 2f

                        samples.forEachIndexed { idx, frame ->
                            val value = frame.getOrNull(ch)?.takeIf { it.isFinite() } ?: return@forEachIndexed
                            val x = idx * stepX
                            val norm = ((value - minBound) / range).coerceIn(0f, 1f)
                            val y = h * (1f - norm)
                            if (!started) {
                                path.moveTo(x, y)
                                started = true
                            } else {
                                path.lineTo(x, y)
                            }
                            lastX = x
                            lastY = y
                        }

                        if (started) {
                            drawPath(
                                path = path,
                                color = lineColor,
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawCircle(
                                color = lineColor.copy(alpha = 0.28f),
                                radius = 6.dp.toPx(),
                                center = Offset(lastX, lastY)
                            )
                            drawCircle(
                                color = lineColor,
                                radius = 3.dp.toPx(),
                                center = Offset(lastX, lastY)
                            )
                        }
                    }
                }

                // Corner scale bounds
                Text(
                    text = String.format(Locale.getDefault(), "%.2f %s", maxBound, unit).trim(),
                    style = MonoTabularStyle.merge(MaterialTheme.typography.labelSmall),
                    color = colors.textMuted,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Text(
                    text = String.format(Locale.getDefault(), "%.2f %s", minBound, unit).trim(),
                    style = MonoTabularStyle.merge(MaterialTheme.typography.labelSmall),
                    color = colors.textMuted,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Axis Toggle Chips (48.dp touch target height)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (ch in 0 until channelCount) {
                val label = axisLabels.getOrElse(ch) { "V$ch" }
                val traceColor = axisColors[ch % axisColors.size]
                val isOn = effectiveVisible[ch]
                val latestVal = samples.lastOrNull()?.getOrNull(ch)?.takeIf { it.isFinite() }

                Surface(
                    onClick = {
                        visibleAxes = effectiveVisible.toMutableList().also { list ->
                            list[ch] = !list[ch]
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("sensor_axis_toggle_$label"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isOn) traceColor.copy(alpha = 0.14f) else colors.surfaceSecondary,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isOn) traceColor.copy(alpha = 0.65f) else colors.border
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isOn) traceColor else colors.textMuted)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isOn) traceColor else colors.textMuted,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = latestVal?.let { String.format(Locale.getDefault(), "%.2f", it) } ?: "—",
                            style = MonoTabularStyle.merge(
                                MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                            ),
                            color = if (isOn) colors.textPrimary else colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickModuleTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    metric: String? = null,
    testTag: String? = null
) {
    val colors = InspectorTheme.colors
    PrecisionCard(
        modifier = modifier.let { if (testTag != null) it.testTag(testTag) else it },
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 42.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.accentContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!metric.isNullOrBlank()) {
                    Text(
                        text = metric,
                        style = MonoTabularStyle.merge(
                            MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                        ),
                        color = colors.accent,
                        maxLines = 1
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open $title",
                    tint = colors.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun SubScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = InspectorTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Navigate back",
                    tint = colors.textPrimary,
                    modifier = Modifier.rotate(180f)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailing != null) {
                trailing()
            }
        }
        HorizontalDivider(thickness = 1.dp, color = colors.border)
    }
}
