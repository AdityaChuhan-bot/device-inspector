package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.device.BatteryInfo
import com.example.device.CpuInfo
import com.example.device.DeviceSummary
import com.example.device.DisplayInfo
import com.example.device.NetworkInfo
import com.example.device.PhoneThermalZones
import com.example.device.PrimaryDestination
import com.example.device.RamInfo
import com.example.device.SensorItem
import com.example.device.StorageInfo
import com.example.device.SubDestination
import com.example.device.UserPreferences
import com.example.device.formatBytes
import com.example.device.formatTemperature
import com.example.ui.components.ArcGauge
import com.example.ui.components.HardwareSilhouette
import com.example.ui.components.PrecisionCard
import com.example.ui.components.QuickModuleTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecRow
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetrySparkline
import com.example.ui.components.TelemetryStatus
import com.example.ui.theme.InspectorTheme
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale

@Composable
fun OverviewScreen(
    deviceSummary: DeviceSummary,
    cpuInfo: CpuInfo,
    ramInfo: RamInfo,
    batteryInfo: BatteryInfo,
    thermalZones: PhoneThermalZones,
    storageInfo: StorageInfo,
    networkInfo: NetworkInfo,
    displayInfo: DisplayInfo,
    sensors: List<SensorItem>,
    cpuHistory: List<Float>,
    ramHistory: List<Float>,
    batteryTempHistory: List<Float>,
    networkHistory: List<Float>,
    prefs: UserPreferences,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigatePrimary: (PrimaryDestination) -> Unit,
    onNavigateSub: (SubDestination) -> Unit
) {
    val colors = InspectorTheme.colors

    val ramRatio = if (ramInfo.totalBytes > 0L) {
        (ramInfo.usedBytes.toFloat() / ramInfo.totalBytes.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val storageRatio = if (storageInfo.totalBytes > 0L) {
        (storageInfo.usedBytes.toFloat() / storageInfo.totalBytes.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val batteryPct = batteryInfo.percentage ?: 0
    val batteryRatio = (batteryPct / 100f).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("overview_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Command Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "DEVICE INSPECTOR",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        StatusPill(
                            label = if (prefs.refreshIntervalMs > 0L) {
                                "${prefs.refreshIntervalMs / 1000}S LIVE"
                            } else {
                                "PAUSED"
                            },
                            status = if (prefs.refreshIntervalMs > 0L) TelemetryStatus.OPTIMAL else TelemetryStatus.UNAVAILABLE
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Hardware Intelligence & Diagnostics",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("refresh_overview_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh telemetry",
                            tint = if (isRefreshing) colors.accent else colors.textSecondary
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("overview_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Open Settings",
                            tint = colors.textSecondary
                        )
                    }
                }
            }
        }

        // Device Identity Card with Abstract Silhouette
        item {
            PrecisionCard(elevated = false) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HardwareSilhouette(
                        width = 68.dp,
                        height = 104.dp,
                        activeAccent = batteryInfo.isPluggedIn || cpuInfo.currentLoad > 0.25f
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = deviceSummary.manufacturer.uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = deviceSummary.deviceName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${deviceSummary.modelNumber} · ${deviceSummary.androidVersion} (API ${deviceSummary.sdkLevel})",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFamily
                            ),
                            color = colors.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            MiniMonoStat(
                                label = "UPTIME",
                                value = deviceSummary.uptime,
                                modifier = Modifier.weight(1f)
                            )
                            MiniMonoStat(
                                label = "PATCH",
                                value = deviceSummary.securityPatch,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Honest System Health Summary (Measured vs Calculated — NO fabricated overall score)
        item {
            PrecisionCard {
                SectionHeader(
                    title = "System Health Summary",
                    subtitle = "Direct OS telemetry vs calculated runtime ratios",
                    trailing = {
                        StatusPill(
                            label = thermalZones.osThermalState,
                            status = when {
                                thermalZones.osThermalState.contains("Nominal", true) -> TelemetryStatus.OPTIMAL
                                thermalZones.osThermalState.contains("Throttling", true) -> TelemetryStatus.WARNING
                                thermalZones.osThermalState.contains("Critical", true) -> TelemetryStatus.ERROR
                                else -> TelemetryStatus.UNAVAILABLE
                            }
                        )
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                SpecRow(
                    label = "Thermal Status (OS)",
                    value = thermalZones.osThermalState,
                    tag = "Measured · PowerManager",
                    hapticsEnabled = prefs.hapticsEnabled
                )
                SpecRow(
                    label = "Memory Pressure",
                    value = if (ramInfo.isLowMemory) "Low Memory Warning" else "Normal (${(ramRatio * 100).toInt()}% used)",
                    tag = "Measured + Calculated · ActivityManager",
                    hapticsEnabled = prefs.hapticsEnabled
                )
                SpecRow(
                    label = "Battery Health State",
                    value = "${batteryInfo.healthStatus} (${batteryInfo.chargingStatus})",
                    tag = "Measured · BatteryManager",
                    hapticsEnabled = prefs.hapticsEnabled
                )
                SpecRow(
                    label = "Data Partition Headroom",
                    value = "${formatBytes(storageInfo.freeBytes)} free",
                    tag = "Measured · StatFs",
                    hapticsEnabled = prefs.hapticsEnabled,
                    showDivider = false
                )
            }
        }

        // Live Telemetry Gauges & Sparklines
        item {
            SectionHeader(
                title = "Live Telemetry",
                subtitle = "Genuine observed samples only"
            )
        }

        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val twoColumns = maxWidth >= 560.dp
                if (twoColumns) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CpuTelemetryCard(
                                cpuInfo = cpuInfo,
                                cpuHistory = cpuHistory,
                                onClick = { onNavigatePrimary(PrimaryDestination.HARDWARE) },
                                modifier = Modifier.weight(1f)
                            )
                            RamTelemetryCard(
                                ramInfo = ramInfo,
                                ramRatio = ramRatio,
                                ramHistory = ramHistory,
                                onClick = { onNavigatePrimary(PrimaryDestination.HARDWARE) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BatteryTelemetryCard(
                                batteryInfo = batteryInfo,
                                batteryRatio = batteryRatio,
                                tempHistory = batteryTempHistory,
                                useFahrenheit = prefs.useFahrenheit,
                                onClick = { onNavigateSub(SubDestination.BATTERY) },
                                modifier = Modifier.weight(1f)
                            )
                            StorageNetworkTelemetryCard(
                                storageInfo = storageInfo,
                                storageRatio = storageRatio,
                                networkInfo = networkInfo,
                                networkHistory = networkHistory,
                                onClick = { onNavigateSub(SubDestination.STORAGE_NETWORK) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CpuTelemetryCard(
                            cpuInfo = cpuInfo,
                            cpuHistory = cpuHistory,
                            onClick = { onNavigatePrimary(PrimaryDestination.HARDWARE) }
                        )
                        RamTelemetryCard(
                            ramInfo = ramInfo,
                            ramRatio = ramRatio,
                            ramHistory = ramHistory,
                            onClick = { onNavigatePrimary(PrimaryDestination.HARDWARE) }
                        )
                        BatteryTelemetryCard(
                            batteryInfo = batteryInfo,
                            batteryRatio = batteryRatio,
                            tempHistory = batteryTempHistory,
                            useFahrenheit = prefs.useFahrenheit,
                            onClick = { onNavigateSub(SubDestination.BATTERY) }
                        )
                        StorageNetworkTelemetryCard(
                            storageInfo = storageInfo,
                            storageRatio = storageRatio,
                            networkInfo = networkInfo,
                            networkHistory = networkHistory,
                            onClick = { onNavigateSub(SubDestination.STORAGE_NETWORK) }
                        )
                    }
                }
            }
        }

        // Quick-Access Instrument Modules
        item {
            SectionHeader(
                title = "Instrument Modules",
                subtitle = "Direct access to subsystem labs"
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickModuleTile(
                        title = "Hardware Explorer",
                        metric = "${cpuInfo.coreCount} Cores · ${displayInfo.refreshRate.toInt()}Hz",
                        subtitle = "SoC, GPU, Display & Camera",
                        onClick = { onNavigatePrimary(PrimaryDestination.HARDWARE) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_hardware_tile"
                    )
                    QuickModuleTile(
                        title = "Battery Intelligence",
                        metric = batteryInfo.percentage?.let { "$it%" } ?: "N/A",
                        subtitle = batteryInfo.chargingSpeedLabel,
                        onClick = { onNavigateSub(SubDestination.BATTERY) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_battery_tile"
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickModuleTile(
                        title = "Storage & Network",
                        metric = "${formatBytes(storageInfo.freeBytes)} Free",
                        subtitle = "${networkInfo.networkType} · ${networkInfo.ipAddress}",
                        onClick = { onNavigateSub(SubDestination.STORAGE_NETWORK) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_storage_network_tile"
                    )
                    QuickModuleTile(
                        title = "Sensor Lab",
                        metric = "${sensors.size} Sensors",
                        subtitle = "Live waveforms & vendor specs",
                        onClick = { onNavigateSub(SubDestination.SENSORS) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_sensors_tile"
                    )
                }
                QuickModuleTile(
                    title = "Diagnostics Lab",
                    metric = "10 Subsystem Tests",
                    subtitle = "Display, Touch, Sensors, Camera, Audio, Haptics & I/O",
                    onClick = { onNavigatePrimary(PrimaryDestination.DIAGNOSTICS) },
                    testTag = "quick_diagnostics_tile"
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MiniMonoStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = InspectorTheme.colors
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Medium
            ),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CpuTelemetryCard(
    cpuInfo: CpuInfo,
    cpuHistory: List<Float>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = InspectorTheme.colors
    val loadPct = (cpuInfo.currentLoad * 100f).toInt().coerceIn(0, 100)
    PrecisionCard(modifier = modifier, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArcGauge(
                progress = cpuInfo.currentLoad,
                valueText = "$loadPct%",
                label = "CPU",
                size = 94.dp,
                strokeWidth = 6.dp,
                accentColor = colors.accent
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Processor",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1
                    )
                    StatusPill(label = "CALCULATED", status = TelemetryStatus.CALCULATED)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${cpuInfo.model} · ${cpuInfo.onlineCoreCount}/${cpuInfo.coreCount} online",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                TelemetrySparkline(
                    samples = cpuHistory,
                    minBound = 0f,
                    maxBound = 1f,
                    height = 44.dp,
                    emptyLabel = "Sampling CPU delta..."
                )
            }
        }
    }
}

@Composable
private fun RamTelemetryCard(
    ramInfo: RamInfo,
    ramRatio: Float,
    ramHistory: List<Float>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = InspectorTheme.colors
    val usedPct = (ramRatio * 100f).toInt().coerceIn(0, 100)
    PrecisionCard(modifier = modifier, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArcGauge(
                progress = ramRatio,
                valueText = "$usedPct%",
                label = "RAM",
                size = 94.dp,
                strokeWidth = 6.dp,
                accentColor = if (ramInfo.isLowMemory) colors.warning else colors.info
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Memory",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1
                    )
                    StatusPill(label = "MEASURED", status = TelemetryStatus.MEASURED)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${formatBytes(ramInfo.usedBytes)} / ${formatBytes(ramInfo.totalBytes)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                TelemetrySparkline(
                    samples = ramHistory,
                    lineColor = if (ramInfo.isLowMemory) colors.warning else colors.info,
                    minBound = 0f,
                    maxBound = 1f,
                    height = 44.dp,
                    emptyLabel = "Sampling MemoryInfo..."
                )
            }
        }
    }
}

@Composable
private fun BatteryTelemetryCard(
    batteryInfo: BatteryInfo,
    batteryRatio: Float,
    tempHistory: List<Float>,
    useFahrenheit: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = InspectorTheme.colors
    val tempDisplay = batteryInfo.temperatureCelsius?.let { formatTemperature(it, useFahrenheit) } ?: "Temp N/A"
    val maText = batteryInfo.currentAmperageMa?.let { "${it} mA" } ?: "Current N/A"
    val pctLabel = batteryInfo.percentage?.let { "$it%" } ?: "N/A"
    val gaugeColor = when {
        (batteryInfo.temperatureCelsius ?: 0f) >= 43f -> colors.error
        batteryInfo.isPluggedIn -> colors.accent
        (batteryInfo.percentage ?: 100) <= 20 -> colors.warning
        else -> colors.success
    }

    PrecisionCard(modifier = modifier, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArcGauge(
                progress = batteryRatio,
                valueText = pctLabel,
                label = "CELL",
                size = 94.dp,
                strokeWidth = 6.dp,
                accentColor = gaugeColor
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Battery & Thermal",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1
                    )
                    StatusPill(label = "MEASURED", status = TelemetryStatus.MEASURED)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$tempDisplay · $maText · ${batteryInfo.powerSource}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                TelemetrySparkline(
                    samples = tempHistory,
                    lineColor = gaugeColor,
                    height = 44.dp,
                    emptyLabel = "Collecting battery thermal samples..."
                )
            }
        }
    }
}

@Composable
private fun StorageNetworkTelemetryCard(
    storageInfo: StorageInfo,
    storageRatio: Float,
    networkInfo: NetworkInfo,
    networkHistory: List<Float>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = InspectorTheme.colors
    val usedPct = (storageRatio * 100f).toInt().coerceIn(0, 100)
    PrecisionCard(modifier = modifier, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArcGauge(
                progress = storageRatio,
                valueText = "$usedPct%",
                label = "DISK",
                size = 94.dp,
                strokeWidth = 6.dp,
                accentColor = colors.accent
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Storage & Network",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1
                    )
                    StatusPill(
                        label = networkInfo.networkType,
                        status = if (networkInfo.isInternetAvailable) TelemetryStatus.OPTIMAL else TelemetryStatus.UNAVAILABLE
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${formatBytes(storageInfo.freeBytes)} free · IP ${networkInfo.ipAddress}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                TelemetrySparkline(
                    samples = networkHistory,
                    lineColor = colors.info,
                    height = 44.dp,
                    emptyLabel = "Sampling interface traffic..."
                )
            }
        }
    }
}
