package com.example.ui.screens

import android.hardware.Sensor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.device.SensorItem
import com.example.ui.components.MultiAxisOscilloscope
import com.example.ui.components.PrecisionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecRow
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.TelemetryStatus
import com.example.ui.theme.InspectorTheme
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale

@Composable
fun SensorsScreen(
    sensors: List<SensorItem>,
    activeSensorId: Int?,
    isPaused: Boolean,
    liveValues: List<Float>,
    multiAxisHistory: List<List<Float>>,
    sampleRateHz: Float,
    isFastMode: Boolean,
    hapticsEnabled: Boolean,
    onSelectSensor: (SensorItem) -> Unit,
    onTogglePause: () -> Unit,
    onSetFastMode: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onStopSensor: () -> Unit,
    onBack: () -> Unit
) {
    val colors = InspectorTheme.colors
    val activeSensor = sensors.firstOrNull { it.id == activeSensorId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sensors_screen")
    ) {
        SubScreenHeader(
            title = "Sensor Lab",
            subtitle = "${sensors.size} hardware & virtual sensors reported by SensorManager",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (activeSensor != null) {
                item {
                    val axisLabels = sensorAxisLabels(activeSensor.sensorType)
                    val unit = sensorUnit(activeSensor.sensorType)
                    val rateLabel = when {
                        isPaused -> "PAUSED"
                        sampleRateHz > 0f -> String.format(Locale.getDefault(), "%.0f HZ", sampleRateHz)
                        else -> "LIVE"
                    }
                    val rateStatus = if (isPaused) TelemetryStatus.WARNING else TelemetryStatus.OPTIMAL

                    PrecisionCard(elevated = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "MULTI-AXIS OSCILLOSCOPE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.accent
                                )
                                Text(
                                    text = activeSensor.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${activeSensor.vendor} · ${activeSensor.reportingMode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusPill(
                                label = rateLabel,
                                status = rateStatus
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        val readingStr = if (liveValues.isEmpty()) {
                            "Awaiting SensorEvent..."
                        } else {
                            liveValues.take(4).mapIndexed { idx, v ->
                                val axis = axisLabels.getOrElse(idx) { "V$idx" }
                                val suffix = if (unit.isNotEmpty()) " $unit" else ""
                                if (v.isFinite()) {
                                    String.format(Locale.getDefault(), "%s %.3f%s", axis, v, suffix)
                                } else {
                                    "$axis —"
                                }
                            }.joinToString("  ·  ")
                        }
                        Text(
                            text = readingStr,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = colors.textPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        MultiAxisOscilloscope(
                            samples = multiAxisHistory,
                            axisLabels = axisLabels,
                            unit = unit,
                            height = 168.dp,
                            emptyLabel = if (isPaused) "Stream paused" else "Waiting for sensor samples..."
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RateChip(
                                label = "UI ~15 Hz",
                                selected = !isFastMode,
                                onClick = { onSetFastMode(false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sensor_rate_ui")
                            )
                            RateChip(
                                label = "GAME ~50 Hz",
                                selected = isFastMode,
                                onClick = { onSetFastMode(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sensor_rate_game")
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Uses GAME rate (~50 Hz) to stay safely under Android 12+ 200 Hz permission limits. Tap any axis chip to toggle its trace.",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onTogglePause,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("sensor_pause_resume_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.accent,
                                    contentColor = colors.onAccent
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(if (isPaused) "Resume" else "Pause", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = onClearHistory,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sensor_clear_button"),
                                border = BorderStroke(1.dp, colors.border),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Clear", color = colors.textPrimary)
                            }
                            OutlinedButton(
                                onClick = onStopSensor,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sensor_stop_button"),
                                border = BorderStroke(1.dp, colors.border),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Stop", color = colors.textPrimary)
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Detected Sensors",
                    subtitle = "Select any sensor to launch live multi-axis graphing and technical bounds"
                )
            }

            if (sensors.isEmpty()) {
                item {
                    PrecisionCard {
                        Text(
                            text = "No sensors reported by SensorManager in this environment.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                }
            } else {
                items(sensors, key = { it.id }) { sensor ->
                    val isSelected = sensor.id == activeSensorId
                    PrecisionCard(
                        onClick = { onSelectSensor(sensor) },
                        elevated = isSelected,
                        modifier = Modifier.testTag("sensor_item_${sensor.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sensor.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${sensor.typeString} · ${sensor.vendor}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusPill(
                                label = if (isSelected) "ACTIVE" else "${String.format(Locale.getDefault(), "%.2f", sensor.power)} mA",
                                status = if (isSelected) TelemetryStatus.MEASURED else TelemetryStatus.UNAVAILABLE
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        SpecRow(
                            label = "Range / Resolution",
                            value = String.format(Locale.getDefault(), "%.2f / %.4f", sensor.maxRange, sensor.resolution),
                            hapticsEnabled = hapticsEnabled
                        )
                        if (sensor.minDelayUs > 0) {
                            val maxHz = (1_000_000.0 / sensor.minDelayUs.toDouble()).toInt()
                            SpecRow(
                                label = "Hardware Min Delay",
                                value = "${sensor.minDelayUs} µs (up to ~$maxHz Hz)",
                                hapticsEnabled = hapticsEnabled
                            )
                        }
                        SpecRow(
                            label = "Mode / Wake-Up",
                            value = "${sensor.reportingMode} · ${if (sensor.isWakeUp) "Wake-up" else "Non-wakeup"}",
                            hapticsEnabled = hapticsEnabled,
                            showDivider = false
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun RateChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = InspectorTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) colors.accentContainer else colors.surfaceSecondary,
        border = BorderStroke(1.dp, if (selected) colors.accent else colors.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = if (selected) colors.accent else colors.textSecondary,
                maxLines = 1
            )
        }
    }
}

private fun sensorAxisLabels(sensorType: Int): List<String> = when (sensorType) {
    Sensor.TYPE_ACCELEROMETER,
    Sensor.TYPE_ACCELEROMETER_UNCALIBRATED,
    Sensor.TYPE_GYROSCOPE,
    Sensor.TYPE_GYROSCOPE_UNCALIBRATED,
    Sensor.TYPE_MAGNETIC_FIELD,
    Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED,
    Sensor.TYPE_GRAVITY,
    Sensor.TYPE_LINEAR_ACCELERATION -> listOf("X", "Y", "Z")
    Sensor.TYPE_ROTATION_VECTOR,
    Sensor.TYPE_GAME_ROTATION_VECTOR,
    Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> listOf("X", "Y", "Z", "W")
    Sensor.TYPE_LIGHT -> listOf("Light")
    Sensor.TYPE_PROXIMITY -> listOf("Dist")
    Sensor.TYPE_PRESSURE -> listOf("Press")
    Sensor.TYPE_AMBIENT_TEMPERATURE -> listOf("Temp")
    Sensor.TYPE_RELATIVE_HUMIDITY -> listOf("RH")
    Sensor.TYPE_STEP_COUNTER,
    Sensor.TYPE_STEP_DETECTOR -> listOf("Steps")
    @Suppress("DEPRECATION")
    Sensor.TYPE_ORIENTATION -> listOf("Azim", "Pitch", "Roll")
    else -> listOf("X", "Y", "Z", "W")
}

private fun sensorUnit(sensorType: Int): String = when (sensorType) {
    Sensor.TYPE_ACCELEROMETER,
    Sensor.TYPE_ACCELEROMETER_UNCALIBRATED,
    Sensor.TYPE_GRAVITY,
    Sensor.TYPE_LINEAR_ACCELERATION -> "m/s²"
    Sensor.TYPE_GYROSCOPE,
    Sensor.TYPE_GYROSCOPE_UNCALIBRATED -> "rad/s"
    Sensor.TYPE_MAGNETIC_FIELD,
    Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED -> "µT"
    Sensor.TYPE_LIGHT -> "lx"
    Sensor.TYPE_PROXIMITY -> "cm"
    Sensor.TYPE_PRESSURE -> "hPa"
    Sensor.TYPE_AMBIENT_TEMPERATURE -> "°C"
    Sensor.TYPE_RELATIVE_HUMIDITY -> "%"
    @Suppress("DEPRECATION")
    Sensor.TYPE_ORIENTATION -> "°"
    else -> ""
}
