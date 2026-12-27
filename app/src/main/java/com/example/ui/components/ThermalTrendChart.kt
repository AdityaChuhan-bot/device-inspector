package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.device.formatTemperature
import com.example.ui.theme.InspectorTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MonoTabularStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** Thermal classification thresholds in degrees Celsius. */
internal const val THERMAL_WARM_THRESHOLD_C = 36f
internal const val THERMAL_ELEVATED_REF_C = 38f
internal const val THERMAL_HOT_THRESHOLD_C = 42f

internal data class ThermalTrendStats(
    val minC: Float,
    val maxC: Float,
    val avgC: Float,
    val latestC: Float,
    val deltaC: Float,
    val minIndex: Int,
    val maxIndex: Int,
    val rateCPerMin: Float?,
    val status: TelemetryStatus,
    val statusLabel: String,
    val isHighLoadAlert: Boolean
)

internal fun computeThermalTrendStats(
    samplesC: List<Float>,
    sampleIntervalMs: Long
): ThermalTrendStats? {
    val clean = samplesC.filter { it.isFinite() }
    if (clean.isEmpty()) return null

    var minC = Float.POSITIVE_INFINITY
    var maxC = Float.NEGATIVE_INFINITY
    var minIdx = 0
    var maxIdx = 0
    var sum = 0.0

    clean.forEachIndexed { idx, value ->
        sum += value
        if (value < minC) {
            minC = value
            minIdx = idx
        }
        if (value > maxC) {
            maxC = value
            maxIdx = idx
        }
    }

    val avgC = (sum / clean.size).toFloat()
    val firstC = clean.first()
    val latestC = clean.last()
    val deltaC = latestC - firstC

    val elapsedMin = if (clean.size >= 2 && sampleIntervalMs > 0L) {
        ((clean.size - 1) * sampleIntervalMs) / 60_000f
    } else {
        0f
    }
    val rateCPerMin = if (elapsedMin >= 0.05f) deltaC / elapsedMin else null

    val (status, label) = when {
        latestC >= THERMAL_HOT_THRESHOLD_C -> TelemetryStatus.ERROR to "HIGH LOAD"
        latestC >= THERMAL_WARM_THRESHOLD_C -> TelemetryStatus.WARNING to "WARM"
        else -> TelemetryStatus.OPTIMAL to "NOMINAL"
    }

    val highLoadAlert = maxC >= 40f || deltaC >= 2.5f

    return ThermalTrendStats(
        minC = minC,
        maxC = maxC,
        avgC = avgC,
        latestC = latestC,
        deltaC = deltaC,
        minIndex = minIdx,
        maxIndex = maxIdx,
        rateCPerMin = rateCPerMin,
        status = status,
        statusLabel = label,
        isHighLoadAlert = highLoadAlert
    )
}

@Composable
fun ThermalTrendChart(
    samplesC: List<Float>,
    useFahrenheit: Boolean,
    sampleIntervalMs: Long,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 148.dp,
    emptyLabel: String = "Need at least 2 observed temperature samples..."
) {
    val colors = InspectorTheme.colors
    val haptics = LocalHapticFeedback.current
    val stats = remember(samplesC, sampleIntervalMs) {
        computeThermalTrendStats(samplesC, sampleIntervalMs)
    }

    var scrubbedIndex by remember(samplesC.size) { mutableStateOf<Int?>(null) }

    if (samplesC.size < 2 || stats == null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceSecondary.copy(alpha = 0.6f))
                .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp)),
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

    val activeIdx = (scrubbedIndex ?: samplesC.lastIndex).coerceIn(0, samplesC.lastIndex)
    val activeTempC = samplesC[activeIdx]
    val activeColor = thermalZoneColor(activeTempC, colors.success, colors.warning, colors.error)
    val activeDeltaC = activeTempC - samplesC.first()

    // Compute visible Y-axis range with comfortable padding and thermal context
    val dataSpan = (stats.maxC - stats.minC).coerceAtLeast(0f)
    val pad = (dataSpan * 0.22f).coerceAtLeast(1.5f)
    val yMin = (stats.minC - pad)
    val yMax = (stats.maxC + pad)
    val yMid = (yMin + yMax) / 2f
    val yRange = (yMax - yMin).coerceAtLeast(0.5f)

    Column(modifier = modifier.fillMaxWidth()) {
        // Live / Scrub Readout Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(activeColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formatTemperature(activeTempC, useFahrenheit),
                    style = MaterialTheme.typography.titleMedium.merge(MonoTabularStyle).copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                val deltaFormatted = formatTempDelta(activeDeltaC, useFahrenheit)
                Text(
                    text = deltaFormatted,
                    style = MaterialTheme.typography.labelSmall.merge(MonoTabularStyle).copy(
                        fontFamily = JetBrainsMonoFamily
                    ),
                    color = when {
                        activeDeltaC >= 1.0f -> colors.warning
                        activeDeltaC <= -1.0f -> colors.success
                        else -> colors.textSecondary
                    }
                )
            }
            Text(
                text = if (scrubbedIndex != null) {
                    "SAMPLE #${activeIdx + 1}/${samplesC.size}"
                } else {
                    "LATEST · ${samplesC.size} PTS"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp
                ),
                color = if (scrubbedIndex != null) colors.accent else colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Instrument Stat Strip (Min / Avg / Peak / Rate or Δ)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surfaceSecondary.copy(alpha = 0.58f))
                .border(1.dp, colors.borderSubtle, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ThermalStatCell(
                label = "MIN",
                value = formatTemperature(stats.minC, useFahrenheit),
                valueColor = colors.success,
                modifier = Modifier.weight(1f)
            )
            ThermalStatCell(
                label = "AVG",
                value = formatTemperature(stats.avgC, useFahrenheit),
                valueColor = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            ThermalStatCell(
                label = "PEAK",
                value = formatTemperature(stats.maxC, useFahrenheit),
                valueColor = thermalZoneColor(stats.maxC, colors.textPrimary, colors.warning, colors.error),
                modifier = Modifier.weight(1f)
            )
            val trendLabel = if (stats.rateCPerMin != null) "RATE" else "DELTA"
            val trendValue = if (stats.rateCPerMin != null) {
                formatTempRate(stats.rateCPerMin, useFahrenheit)
            } else {
                formatTempDelta(stats.deltaC, useFahrenheit)
            }
            val trendColor = when {
                stats.deltaC >= 1.5f -> colors.warning
                stats.deltaC <= -0.8f -> colors.success
                else -> colors.textSecondary
            }
            ThermalStatCell(
                label = trendLabel,
                value = trendValue,
                valueColor = trendColor,
                modifier = Modifier.weight(1.15f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Canvas + Y-Axis Scale
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceSecondary.copy(alpha = 0.45f))
                .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
                .testTag("thermal_trend_canvas")
        ) {
            val successColor = colors.success
            val warningColor = colors.warning
            val errorColor = colors.error
            val accentColor = colors.accent
            val gridColor = colors.borderSubtle
            val cursorColor = colors.textPrimary.copy(alpha = 0.35f)
            val bgDotRing = colors.surfacePrimary

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 8.dp, end = 52.dp, top = 10.dp, bottom = 10.dp)
                    .pointerInput(samplesC.size) {
                        detectTapGestures(
                            onTap = { offset ->
                                val idx = ((offset.x / size.width.coerceAtLeast(1)) * (samplesC.size - 1))
                                    .roundToInt()
                                    .coerceIn(0, samplesC.lastIndex)
                                scrubbedIndex = if (scrubbedIndex == idx) null else idx
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        )
                    }
                    .pointerInput(samplesC.size) {
                        detectHorizontalDragGestures(
                            onDragEnd = { scrubbedIndex = null },
                            onDragCancel = { scrubbedIndex = null },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val idx = ((change.position.x / size.width.coerceAtLeast(1)) * (samplesC.size - 1))
                                    .roundToInt()
                                    .coerceIn(0, samplesC.lastIndex)
                                if (scrubbedIndex != idx) {
                                    scrubbedIndex = idx
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        )
                    }
            ) {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@Canvas

                fun yFor(tempC: Float): Float {
                    val norm = ((tempC - yMin) / yRange).coerceIn(0f, 1f)
                    return h * (1f - norm)
                }

                val stepX = w / (samplesC.size - 1).coerceAtLeast(1)

                // Subtle horizontal gridlines (max, mid, min)
                val gridDash = PathEffect.dashPathEffect(floatArrayOf(4f, 6f), 0f)
                for (i in 0..2) {
                    val gy = h * (i / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, gy),
                        end = Offset(w, gy),
                        strokeWidth = 1f,
                        pathEffect = if (i == 1) gridDash else null
                    )
                }

                // Subtle vertical time guide lines (quarters)
                for (q in 1..3) {
                    val gx = w * (q / 4f)
                    drawLine(
                        color = gridColor.copy(alpha = 0.45f),
                        start = Offset(gx, 0f),
                        end = Offset(gx, h),
                        strokeWidth = 1f
                    )
                }

                // Thermal reference threshold lines (38°C warm / 42°C hot) when inside visible range
                val refDash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                listOf(
                    THERMAL_ELEVATED_REF_C to warningColor.copy(alpha = 0.55f),
                    THERMAL_HOT_THRESHOLD_C to errorColor.copy(alpha = 0.65f)
                ).forEach { (thresholdC, refColor) ->
                    if (thresholdC in yMin..yMax) {
                        val ty = yFor(thresholdC)
                        drawLine(
                            color = refColor,
                            start = Offset(0f, ty),
                            end = Offset(w, ty),
                            strokeWidth = 1.2.dp.toPx(),
                            pathEffect = refDash
                        )
                    }
                }

                // Smooth cubic Bezier path through observed readings
                val points = samplesC.mapIndexed { idx, value ->
                    Offset(idx * stepX, yFor(value))
                }
                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val curr = points[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, h)
                    lineTo(points.first().x, h)
                    close()
                }

                // Vertical thermal-mapped stroke gradient (cool bottom → warm mid → hot top)
                val topStopColor = thermalZoneColor(yMax, successColor, warningColor, errorColor)
                val midStopColor = thermalZoneColor(yMid, successColor, warningColor, errorColor)
                val bottomStopColor = thermalZoneColor(yMin, successColor, warningColor, errorColor)

                val strokeBrush = Brush.verticalGradient(
                    colors = listOf(topStopColor, midStopColor, bottomStopColor),
                    startY = 0f,
                    endY = h
                )
                val fillBrush = Brush.verticalGradient(
                    colors = listOf(
                        thermalZoneColor(stats.maxC, successColor, warningColor, errorColor).copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    startY = yFor(stats.maxC),
                    endY = h
                )

                drawPath(path = fillPath, brush = fillBrush)
                drawPath(
                    path = linePath,
                    brush = strokeBrush,
                    style = Stroke(
                        width = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // Peak & Min subtle marker rings
                if (stats.maxIndex != activeIdx) {
                    val peakPt = points[stats.maxIndex]
                    val peakColor = thermalZoneColor(stats.maxC, successColor, warningColor, errorColor)
                    drawCircle(color = bgDotRing, radius = 4.dp.toPx(), center = peakPt)
                    drawCircle(color = peakColor, radius = 4.dp.toPx(), center = peakPt, style = Stroke(width = 1.6.dp.toPx()))
                }
                if (stats.minIndex != activeIdx && stats.minIndex != stats.maxIndex) {
                    val minPt = points[stats.minIndex]
                    drawCircle(color = bgDotRing, radius = 3.5.dp.toPx(), center = minPt)
                    drawCircle(color = successColor, radius = 3.5.dp.toPx(), center = minPt, style = Stroke(width = 1.4.dp.toPx()))
                }

                // Active / scrubbed cursor hairline & glowing dot
                val activePt = points[activeIdx]
                if (scrubbedIndex != null) {
                    drawLine(
                        color = cursorColor,
                        start = Offset(activePt.x, 0f),
                        end = Offset(activePt.x, h),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                val dotColor = if (scrubbedIndex != null) accentColor else thermalZoneColor(activeTempC, successColor, warningColor, errorColor)
                drawCircle(color = dotColor.copy(alpha = 0.26f), radius = 9.dp.toPx(), center = activePt)
                drawCircle(color = bgDotRing, radius = 4.8.dp.toPx(), center = activePt)
                drawCircle(color = dotColor, radius = 3.4.dp.toPx(), center = activePt)
            }

            // Right-side Y-axis monospace scale labels
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .height(height)
                    .padding(end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = formatCompactTemp(yMax, useFahrenheit),
                    style = MaterialTheme.typography.labelSmall.merge(MonoTabularStyle).copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp
                    ),
                    color = colors.textMuted
                )
                Text(
                    text = formatCompactTemp(yMid, useFahrenheit),
                    style = MaterialTheme.typography.labelSmall.merge(MonoTabularStyle).copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp
                    ),
                    color = colors.textMuted
                )
                Text(
                    text = formatCompactTemp(yMin, useFahrenheit),
                    style = MaterialTheme.typography.labelSmall.merge(MonoTabularStyle).copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp
                    ),
                    color = colors.textMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Thermal Zone Legend + Window Duration Footer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ZoneLegendDot(
                    color = colors.success,
                    label = if (useFahrenheit) "<97°" else "<36°"
                )
                ZoneLegendDot(
                    color = colors.warning,
                    label = if (useFahrenheit) "97–108°" else "36–42°"
                )
                ZoneLegendDot(
                    color = colors.error,
                    label = if (useFahrenheit) "≥108°" else "≥42°"
                )
            }
            val windowText = formatWindowDuration(samplesC.size, sampleIntervalMs)
            Text(
                text = windowText,
                style = MaterialTheme.typography.labelSmall.merge(MonoTabularStyle).copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp
                ),
                color = colors.textMuted
            )
        }

        // Subtle high-usage advisory ONLY when genuinely triggered
        if (stats.isHighLoadAlert) {
            Spacer(modifier = Modifier.height(8.dp))
            val alertColor = if (stats.maxC >= THERMAL_HOT_THRESHOLD_C) colors.error else colors.warning
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(alertColor.copy(alpha = 0.12f))
                    .border(1.dp, alertColor.copy(alpha = 0.32f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                val message = when {
                    stats.maxC >= THERMAL_HOT_THRESHOLD_C ->
                        "Peak reached ${formatTemperature(stats.maxC, useFahrenheit)}. Sustained heat above ${formatTemperature(THERMAL_HOT_THRESHOLD_C, useFahrenheit)} can accelerate battery wear and trigger throttling."
                    stats.deltaC >= 2.5f ->
                        "Rapid thermal rise detected (${formatTempDelta(stats.deltaC, useFahrenheit)}). Monitor charging load or heavy background tasks."
                    else ->
                        "Elevated thermal peak observed (${formatTemperature(stats.maxC, useFahrenheit)}) during this session."
                }
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textPrimary
                )
            }
        }
    }
}

@Composable
private fun ThermalStatCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = InspectorTheme.colors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                letterSpacing = 0.6.sp
            ),
            color = colors.textMuted,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.merge(MonoTabularStyle).copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ZoneLegendDot(color: Color, label: String) {
    val colors = InspectorTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp
            ),
            color = colors.textMuted
        )
    }
}

private fun thermalZoneColor(
    tempC: Float,
    coolColor: Color,
    warmColor: Color,
    hotColor: Color
): Color = when {
    tempC >= THERMAL_HOT_THRESHOLD_C -> hotColor
    tempC >= THERMAL_WARM_THRESHOLD_C -> warmColor
    else -> coolColor
}

private fun formatCompactTemp(tempC: Float, useFahrenheit: Boolean): String {
    val value = if (useFahrenheit) (tempC * 9f / 5f) + 32f else tempC
    return String.format(Locale.getDefault(), "%.1f°", value)
}

private fun formatTempDelta(deltaC: Float, useFahrenheit: Boolean): String {
    val delta = if (useFahrenheit) deltaC * 9f / 5f else deltaC
    val unit = if (useFahrenheit) "°F" else "°C"
    val sign = if (delta >= 0.05f) "+" else if (delta <= -0.05f) "−" else "±"
    return String.format(Locale.getDefault(), "%s%.1f %s", sign, abs(delta), unit)
}

private fun formatTempRate(rateCPerMin: Float, useFahrenheit: Boolean): String {
    val rate = if (useFahrenheit) rateCPerMin * 9f / 5f else rateCPerMin
    val sign = if (rate >= 0.05f) "+" else if (rate <= -0.05f) "−" else "±"
    return String.format(Locale.getDefault(), "%s%.1f°/m", sign, abs(rate))
}

private fun formatWindowDuration(sampleCount: Int, intervalMs: Long): String {
    if (intervalMs <= 0L) return "PAUSED · $sampleCount pts"
    val totalSec = ((sampleCount - 1).coerceAtLeast(0) * intervalMs) / 1000L
    return when {
        totalSec >= 60L -> "${totalSec / 60L}m ${totalSec % 60L}s window"
        else -> "${totalSec}s window"
    }
}
