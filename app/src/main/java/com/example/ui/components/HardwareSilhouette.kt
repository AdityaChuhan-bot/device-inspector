package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.InspectorTheme

/**
 * Restrained minimalist technical schematic representing the inspected handset chassis,
 * processor die footprint, and battery cell — strictly 2D precision line art.
 */
@Composable
fun HardwareSilhouette(
    modifier: Modifier = Modifier,
    width: Dp = 74.dp,
    height: Dp = 112.dp,
    activeAccent: Boolean = true
) {
    val colors = InspectorTheme.colors
    val strokeColor = colors.border
    val innerStroke = colors.textMuted.copy(alpha = 0.45f)
    val accentColor = if (activeAccent) colors.accent else colors.textSecondary

    Canvas(modifier = modifier.size(width = width, height = height)) {
        val w = size.width
        val h = size.height
        val chassisPad = 4f
        val chassisW = w - chassisPad * 2f
        val chassisH = h - chassisPad * 2f
        val corner = CornerRadius(w * 0.16f, w * 0.16f)

        // Outer chassis outline
        drawRoundRect(
            color = colors.surfaceSecondary,
            topLeft = Offset(chassisPad, chassisPad),
            size = Size(chassisW, chassisH),
            cornerRadius = corner
        )
        drawRoundRect(
            color = strokeColor,
            topLeft = Offset(chassisPad, chassisPad),
            size = Size(chassisW, chassisH),
            cornerRadius = corner,
            style = Stroke(width = 1.5.dp.toPx())
        )

        // Camera island footprint (top-left)
        val camSize = chassisW * 0.34f
        drawRoundRect(
            color = colors.surfaceElevated,
            topLeft = Offset(chassisPad + chassisW * 0.12f, chassisPad + chassisH * 0.08f),
            size = Size(camSize, camSize * 0.65f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = accentColor.copy(alpha = 0.85f),
            radius = camSize * 0.12f,
            center = Offset(chassisPad + chassisW * 0.22f, chassisPad + chassisH * 0.13f)
        )

        // SoC silicon grid footprint (center-upper)
        val socW = chassisW * 0.42f
        val socX = chassisPad + (chassisW - socW) / 2f
        val socY = chassisPad + chassisH * 0.32f
        drawRoundRect(
            color = innerStroke,
            topLeft = Offset(socX, socY),
            size = Size(socW, socW),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
        // Die traces
        val pinStep = socW / 4f
        for (i in 1..3) {
            val px = socX + i * pinStep
            drawLine(innerStroke, Offset(px, socY - 4f), Offset(px, socY), strokeWidth = 1f)
            drawLine(innerStroke, Offset(px, socY + socW), Offset(px, socY + socW + 4f), strokeWidth = 1f)
        }
        drawCircle(
            color = accentColor,
            radius = 2.5.dp.toPx(),
            center = Offset(socX + socW / 2f, socY + socW / 2f)
        )

        // Battery cell footprint (lower)
        val batW = chassisW * 0.56f
        val batH = chassisH * 0.24f
        val batX = chassisPad + (chassisW - batW) / 2f
        val batY = chassisPad + chassisH * 0.65f
        drawRoundRect(
            color = accentColor.copy(alpha = 0.12f),
            topLeft = Offset(batX, batY),
            size = Size(batW, batH),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        drawRoundRect(
            color = accentColor.copy(alpha = 0.55f),
            topLeft = Offset(batX, batY),
            size = Size(batW, batH),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}
