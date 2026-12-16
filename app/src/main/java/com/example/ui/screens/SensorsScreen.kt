package com.example.ui.screens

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.device.SensorItem
import com.example.ui.components.PrecisionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecRow
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.TelemetrySparkline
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
    waveHistory: List<Float>,
    hapticsEnabled: Boolean,
    onSelectSensor: (SensorItem) -> Unit,
    onTogglePause: () -> Unit,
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
                    PrecisionCard(elevated = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ACTIVE STREAM",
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
                            StatusPill(
                                label = if (isPaused) "PAUSED" else "LIVE",
                                status = if (isPaused) TelemetryStatus.WARNING else TelemetryStatus.OPTIMAL
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        val readingStr = if (liveValues.isEmpty()) {
                            "Awaiting SensorEvent..."
                        } else {
                            liveValues.mapIndexed { idx, v ->
                                val axis = when (idx) { 0 -> "X"; 1 -> "Y"; 2 -> "Z"; else -> "V$idx" }
                                String.format(Locale.getDefault(), "%s: %.3f", axis, v)
                            }.joinToString("   ")
                        }
                        Text(
                            text = readingStr,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = colors.textPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        TelemetrySparkline(
                            samples = waveHistory,
                            height = 76.dp,
                            emptyLabel = if (isPaused) "Stream paused" else "Waiting for sensor samples..."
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
                    subtitle = "Select any sensor to inspect live readings and technical bounds"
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
