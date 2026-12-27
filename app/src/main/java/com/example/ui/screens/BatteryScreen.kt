package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.device.BatteryInfo
import com.example.device.PhoneThermalZones
import com.example.device.UserPreferences
import com.example.device.formatTemperature
import com.example.ui.components.ArcGauge
import com.example.ui.components.PrecisionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecRow
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.TelemetrySparkline
import com.example.ui.components.TelemetryStatus
import com.example.ui.components.ThermalTrendChart
import com.example.ui.components.computeThermalTrendStats
import com.example.ui.theme.InspectorTheme
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale

@Composable
fun BatteryScreen(
    batteryInfo: BatteryInfo,
    thermalZones: PhoneThermalZones,
    tempHistory: List<Float>,
    currentHistory: List<Float>,
    prefs: UserPreferences,
    onToggleFahrenheit: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val colors = InspectorTheme.colors
    val pct = batteryInfo.percentage ?: 0
    val gaugeColor = when {
        (batteryInfo.temperatureCelsius ?: 0f) >= 43f -> colors.error
        batteryInfo.isPluggedIn -> colors.accent
        pct <= 20 -> colors.warning
        else -> colors.success
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("battery_screen")
    ) {
        SubScreenHeader(
            title = "Battery Intelligence",
            subtitle = "BatteryManager electrical & thermal instrumentation",
            onBack = onBack,
            trailing = {
                TextButton(
                    onClick = { onToggleFahrenheit(!prefs.useFahrenheit) },
                    modifier = Modifier.testTag("toggle_temp_unit_button")
                ) {
                    Text(
                        text = if (prefs.useFahrenheit) "°F" else "°C",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accent
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Battery Cell
            item {
                PrecisionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArcGauge(
                            progress = (pct / 100f).coerceIn(0f, 1f),
                            valueText = batteryInfo.percentage?.let { "$it%" } ?: "N/A",
                            unitText = batteryInfo.chargingStatus.uppercase(Locale.getDefault()),
                            label = "CHARGE",
                            size = 118.dp,
                            strokeWidth = 8.dp,
                            accentColor = gaugeColor
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill(
                                label = batteryInfo.chargingSpeedLabel,
                                status = if (batteryInfo.isPluggedIn) TelemetryStatus.MEASURED else TelemetryStatus.CALCULATED
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = batteryInfo.plugTypeDetail,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                maxLines = 2
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Health: ${batteryInfo.healthStatus} · ${batteryInfo.technology}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = batteryInfo.temperatureCelsius?.let {
                                    "Cell Temp: ${formatTemperature(it, prefs.useFahrenheit)}"
                                } ?: "Cell Temp: Unavailable",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Live Electrical Telemetry
            item {
                PrecisionCard {
                    SectionHeader(
                        title = "Electrical Current & Power",
                        subtitle = "Direct values from BatteryManager; restricted fields marked explicitly"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SpecRow(
                        label = "Instantaneous Current",
                        value = batteryInfo.currentAmperageMa?.let { "$it mA" } ?: "Unavailable on this device",
                        isUnavailable = batteryInfo.currentAmperageMa == null,
                        tag = "Measured · BATTERY_PROPERTY_CURRENT_NOW",
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow(
                        label = "Average Current",
                        value = batteryInfo.averageAmperageMa?.let { "$it mA" } ?: "Unavailable on this device",
                        isUnavailable = batteryInfo.averageAmperageMa == null,
                        tag = "Measured · CURRENT_AVERAGE",
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow(
                        label = "Incoming Charge Current",
                        value = batteryInfo.incomingCurrentMa?.let { "$it mA" } ?: "Unavailable",
                        isUnavailable = batteryInfo.incomingCurrentMa == null,
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow(
                        label = "Outgoing Drain Current",
                        value = batteryInfo.outgoingCurrentMa?.let { "$it mA" } ?: "Unavailable",
                        isUnavailable = batteryInfo.outgoingCurrentMa == null,
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow(
                        label = "Cell Voltage",
                        value = if (batteryInfo.voltageVolts != null && batteryInfo.voltageMillivolts != null) {
                            String.format(Locale.getDefault(), "%.3f V (%d mV)", batteryInfo.voltageVolts, batteryInfo.voltageMillivolts)
                        } else "Unavailable",
                        isUnavailable = batteryInfo.voltageVolts == null,
                        tag = "Measured · EXTRA_VOLTAGE",
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow(
                        label = "Estimated Power (V × mA)",
                        value = batteryInfo.wattageWatts?.let { String.format(Locale.getDefault(), "%.2f W", it) } ?: "Unavailable (current not reported)",
                        isUnavailable = batteryInfo.wattageWatts == null,
                        tag = "Calculated from measured V & mA",
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow(
                        label = "Charge Rate",
                        value = batteryInfo.chargePercentPerHour?.let { String.format(Locale.getDefault(), "+%.1f %%/hr", it) } ?: "Unavailable",
                        isUnavailable = batteryInfo.chargePercentPerHour == null,
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow(
                        label = "Drain Rate",
                        value = batteryInfo.drainPercentPerHour?.let { String.format(Locale.getDefault(), "-%.1f %%/hr", it) } ?: "Unavailable",
                        isUnavailable = batteryInfo.drainPercentPerHour == null,
                        hapticsEnabled = prefs.hapticsEnabled,
                        showDivider = false
                    )
                }
            }

            // Battery Wear & Tear (Honest measured kernel data or labeled CHARGE_COUNTER estimate)
            item {
                val healthPct = batteryInfo.estimatedHealthPercent
                val wearPct = batteryInfo.wearPercent
                val wearColor = when {
                    healthPct == null -> colors.textMuted
                    batteryInfo.wearRating.startsWith("Check") -> colors.warning
                    healthPct >= 88f -> colors.success
                    healthPct >= 75f -> colors.warning
                    else -> colors.error
                }
                val wearStatus = when {
                    healthPct == null -> TelemetryStatus.UNAVAILABLE
                    batteryInfo.wearRating.startsWith("Check") -> TelemetryStatus.WARNING
                    healthPct >= 88f -> TelemetryStatus.OPTIMAL
                    healthPct >= 75f -> TelemetryStatus.WARNING
                    else -> TelemetryStatus.ERROR
                }
                val animatedHealthFraction by animateFloatAsState(
                    targetValue = ((healthPct ?: 0f) / 100f).coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
                    label = "batteryHealthBar"
                )
                PrecisionCard(
                    elevated = true,
                    glassAccent = wearColor,
                    modifier = Modifier.testTag("battery_wear_card")
                ) {
                    SectionHeader(
                        title = "Battery Health & Wear Diagnostic",
                        subtitle = batteryInfo.wearSource,
                        trailing = {
                            StatusPill(
                                label = batteryInfo.wearRating,
                                status = wearStatus
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArcGauge(
                            progress = ((healthPct ?: 0f) / 100f).coerceIn(0f, 1f),
                            valueText = healthPct?.let { String.format(Locale.getDefault(), "%.0f%%", it.coerceAtMost(100f)) } ?: "N/A",
                            unitText = if (healthPct != null) "HEALTH" else "OS N/A",
                            label = "CONDITION",
                            size = 112.dp,
                            strokeWidth = 7.dp,
                            accentColor = wearColor
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            SpecRow(
                                label = "Health Percentage",
                                value = healthPct?.let { String.format(Locale.getDefault(), "%.1f%%", it.coerceAtMost(100f)) } ?: "Unavailable",
                                isUnavailable = healthPct == null,
                                tag = when {
                                    healthPct == null -> "Unavailable"
                                    batteryInfo.wearSource.startsWith("Measured") -> "Measured"
                                    else -> "Calculated"
                                },
                                hapticsEnabled = prefs.hapticsEnabled
                            )
                            SpecRow(
                                label = "Estimated Wear",
                                value = wearPct?.let { String.format(Locale.getDefault(), "%.1f%%", it) } ?: "Unavailable",
                                isUnavailable = wearPct == null,
                                hapticsEnabled = prefs.hapticsEnabled
                            )
                            SpecRow(
                                label = "Full vs Design",
                                value = if (batteryInfo.fullChargeCapacityMah != null && batteryInfo.designCapacityMah != null) {
                                    String.format(
                                        Locale.getDefault(),
                                        "%.0f / %.0f mAh",
                                        batteryInfo.fullChargeCapacityMah,
                                        batteryInfo.designCapacityMah
                                    )
                                } else "Unavailable",
                                isUnavailable = batteryInfo.fullChargeCapacityMah == null,
                                hapticsEnabled = prefs.hapticsEnabled
                            )
                            SpecRow(
                                label = "Cycle Count",
                                value = batteryInfo.cycleCount?.let { "$it cycles" } ?: "Unavailable",
                                isUnavailable = batteryInfo.cycleCount == null,
                                tag = if (batteryInfo.cycleCount != null) "Measured" else "OS / API 34+ Only",
                                hapticsEnabled = prefs.hapticsEnabled,
                                showDivider = false
                            )
                        }
                    }

                    // Health Condition Scale Bar (0% -> 60% -> 80% -> 100%)
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(colors.surfaceSecondary)
                    ) {
                        if (healthPct != null && animatedHealthFraction > 0.005f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedHealthFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(wearColor.copy(alpha = 0.65f), wearColor)
                                        )
                                    )
                            )
                        }
                        // Threshold markers at 60% and 80%
                        Row(modifier = Modifier.fillMaxSize()) {
                            Spacer(modifier = Modifier.weight(0.60f))
                            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(colors.border))
                            Spacer(modifier = Modifier.weight(0.20f))
                            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(colors.border))
                            Spacer(modifier = Modifier.weight(0.20f))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0%", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                        Text("60% Wear", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                        Text("80% Good", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                        Text("100%", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                    }

                    if (!batteryInfo.wearNote.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = batteryInfo.wearNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted
                        )
                    }
                }
            }

            // Capacity & Lifecycle (Strict honesty — never fabricate cycle count or health %)
            item {
                PrecisionCard {
                    SectionHeader(
                        title = "Capacity & Lifecycle",
                        subtitle = "Unavailable OS metrics are never guessed or simulated"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SpecRow(
                        label = "Charge Counter",
                        value = batteryInfo.chargeCounterMah?.let { String.format(Locale.getDefault(), "%.0f mAh", it) } ?: "Unavailable",
                        isUnavailable = batteryInfo.chargeCounterMah == null,
                        tag = "Measured · CHARGE_COUNTER",
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow(
                        label = "Energy Counter",
                        value = batteryInfo.energyCounterMwh?.let { String.format(Locale.getDefault(), "%.0f mWh", it) } ?: "Unavailable",
                        isUnavailable = batteryInfo.energyCounterMwh == null,
                        tag = "Measured · ENERGY_COUNTER",
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow(
                        label = "Reported Design Capacity",
                        value = batteryInfo.designCapacityMah?.let { String.format(Locale.getDefault(), "%.0f mAh", it) } ?: "Unavailable from OS",
                        isUnavailable = batteryInfo.designCapacityMah == null,
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow(
                        label = "Battery Cycle Count",
                        value = batteryInfo.cycleCount?.toString() ?: "Unavailable (OS / API 34+ only)",
                        isUnavailable = batteryInfo.cycleCount == null,
                        tag = "Measured · EXTRA_CYCLE_COUNT / sysfs",
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow(
                        label = "Chemistry Technology",
                        value = batteryInfo.technology,
                        isUnavailable = batteryInfo.technology == "Unavailable",
                        hapticsEnabled = prefs.hapticsEnabled,
                        showDivider = false
                    )
                }
            }

            // Detailed Session Thermal Trend Monitor
            item {
                val thermalStats = computeThermalTrendStats(tempHistory, prefs.refreshIntervalMs)
                val thermalAccent = when (thermalStats?.status) {
                    TelemetryStatus.ERROR -> colors.error
                    TelemetryStatus.WARNING -> colors.warning
                    else -> colors.success
                }
                PrecisionCard(
                    elevated = true,
                    glassAccent = thermalAccent,
                    modifier = Modifier.testTag("battery_thermal_trend_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SectionHeader(
                                title = "Session Thermal History",
                                subtitle = "Drag or tap chart to inspect observed battery readings"
                            )
                        }
                        if (thermalStats != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusPill(
                                label = thermalStats.statusLabel,
                                status = thermalStats.status
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    ThermalTrendChart(
                        samplesC = tempHistory,
                        useFahrenheit = prefs.useFahrenheit,
                        sampleIntervalMs = prefs.refreshIntervalMs,
                        hapticsEnabled = prefs.hapticsEnabled,
                        height = 148.dp,
                        emptyLabel = "Need at least 2 observed temperature samples..."
                    )
                }
            }

            if (currentHistory.size >= 2) {
                item {
                    PrecisionCard {
                        SectionHeader(
                            title = "Session Current History (mA)",
                            subtitle = "Measured instantaneous current readings"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        TelemetrySparkline(
                            samples = currentHistory,
                            lineColor = colors.info,
                            height = 84.dp
                        )
                    }
                }
            }

            // Readable Thermal Zones
            item {
                PrecisionCard {
                    SectionHeader(
                        title = "Thermal Zones",
                        subtitle = "OS PowerManager status & readable kernel sensors"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SpecRow(
                        label = "PowerManager Thermal State",
                        value = thermalZones.osThermalState,
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow(
                        label = "Battery Sensor",
                        value = thermalZones.batteryTempC?.let { formatTemperature(it, prefs.useFahrenheit) } ?: "Unavailable",
                        isUnavailable = thermalZones.batteryTempC == null,
                        hapticsEnabled = prefs.hapticsEnabled,
                        showDivider = thermalZones.readableZones.isNotEmpty()
                    )
                    thermalZones.readableZones.forEachIndexed { idx, zone ->
                        SpecRow(
                            label = "Zone: ${zone.name}",
                            value = formatTemperature(zone.tempCelsius, prefs.useFahrenheit),
                            hapticsEnabled = prefs.hapticsEnabled,
                            showDivider = idx < thermalZones.readableZones.lastIndex
                        )
                    }
                    if (thermalZones.readableZones.isEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Kernel /sys/class/thermal nodes are restricted by SELinux on this Android build.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
