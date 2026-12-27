package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.components.MiniMonoStat
import com.example.ui.components.PrecisionCard
import com.example.ui.components.QuickModuleTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecRow
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetrySparkline
import com.example.ui.components.TelemetryStatus
import com.example.ui.theme.InspectorTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MonoTabularStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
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

    val batteryPct = batteryInfo.percentage
    val batteryRatio = if (batteryPct != null) (batteryPct / 100f).coerceIn(0f, 1f) else 0f
    val batteryGaugeColor = when {
        batteryPct == null -> colors.textMuted
        (batteryInfo.temperatureCelsius ?: 0f) >= 43f -> colors.error
        batteryInfo.isPluggedIn -> colors.accent
        batteryPct <= 20 -> colors.warning
        else -> colors.success
    }

    val batteryIcon = remember { buildBatteryBoltIcon() }
    val isLive = prefs.refreshIntervalMs > 0L
    val liveLabel = if (isLive) "${prefs.refreshIntervalMs / 1000}S LIVE" else "PAUSED"
    val liveStatus = if (isLive) TelemetryStatus.OPTIMAL else TelemetryStatus.UNAVAILABLE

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
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Precision hardware telemetry",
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

        // Hero Device Identity Card
        item {
            PrecisionCard(elevated = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HardwareSilhouette(
                        width = 66.dp,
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
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = deviceSummary.modelNumber,
                            style = MonoTabularStyle.merge(MaterialTheme.typography.bodySmall),
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusPill(
                                label = "${deviceSummary.androidVersion} · API ${deviceSummary.sdkLevel}",
                                status = TelemetryStatus.MEASURED
                            )
                            StatusPill(
                                label = liveLabel,
                                status = liveStatus
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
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

        // Live Telemetry — 2x2 Arc Gauge Grid (CPU / RAM / Battery / Storage)
        item {
            SectionHeader(
                title = "Live Telemetry",
                subtitle = "Genuine observed readings · tap any gauge to inspect"
            )
        }

        item {
            val cpuPct = (cpuInfo.currentLoad * 100f).toInt().coerceIn(0, 100)
            val ramPct = (ramRatio * 100f).toInt().coerceIn(0, 100)
            val storagePct = (storageRatio * 100f).toInt().coerceIn(0, 100)
            val tempText = batteryInfo.temperatureCelsius?.let { formatTemperature(it, prefs.useFahrenheit) } ?: "N/A"
            val cpuSubtitle = "${cpuInfo.onlineCoreCount}/${cpuInfo.coreCount} cores · ${cpuHistory.size} pts"
            val ramSubtitle = "${formatBytes(ramInfo.usedBytes)} / ${formatBytes(ramInfo.totalBytes)}"
            val batSubtitle = "$tempText · ${batteryInfo.powerSource}"
            val storageSubtitle = "${formatBytes(storageInfo.freeBytes)} free"

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GaugeTileCard(
                        title = "CPU",
                        progress = cpuInfo.currentLoad,
                        valueText = "$cpuPct%",
                        unitText = "LOAD",
                        detail = cpuSubtitle,
                        pillLabel = "CALC",
                        pillStatus = TelemetryStatus.CALCULATED,
                        accentColor = colors.accent,
                        entryDelayMs = 0,
                        onClick = { onNavigatePrimary(PrimaryDestination.HARDWARE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gauge_card_cpu")
                    )
                    GaugeTileCard(
                        title = "RAM",
                        progress = ramRatio,
                        valueText = "$ramPct%",
                        unitText = if (ramInfo.isLowMemory) "LOW" else "USED",
                        detail = ramSubtitle,
                        pillLabel = "MEAS",
                        pillStatus = if (ramInfo.isLowMemory) TelemetryStatus.WARNING else TelemetryStatus.MEASURED,
                        accentColor = if (ramInfo.isLowMemory) colors.warning else colors.info,
                        entryDelayMs = 75,
                        onClick = { onNavigatePrimary(PrimaryDestination.HARDWARE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gauge_card_ram")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GaugeTileCard(
                        title = "Battery",
                        progress = batteryRatio,
                        valueText = batteryPct?.let { "$it%" } ?: "N/A",
                        unitText = if (batteryInfo.isPluggedIn) "CHG" else "CELL",
                        detail = batSubtitle,
                        pillLabel = if (batteryPct != null) "MEAS" else "N/A",
                        pillStatus = if (batteryPct != null) TelemetryStatus.MEASURED else TelemetryStatus.UNAVAILABLE,
                        accentColor = batteryGaugeColor,
                        entryDelayMs = 150,
                        onClick = { onNavigateSub(SubDestination.BATTERY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gauge_card_battery")
                    )
                    GaugeTileCard(
                        title = "Storage",
                        progress = storageRatio,
                        valueText = "$storagePct%",
                        unitText = "DATA",
                        detail = storageSubtitle,
                        pillLabel = "MEAS",
                        pillStatus = TelemetryStatus.MEASURED,
                        accentColor = if (storageRatio >= 0.90f) colors.warning else colors.accent,
                        entryDelayMs = 225,
                        onClick = { onNavigateSub(SubDestination.STORAGE_NETWORK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gauge_card_storage")
                    )
                }
            }
        }

        // Network Throughput Sparkline Card
        item {
            PrecisionCard(
                onClick = { onNavigateSub(SubDestination.STORAGE_NETWORK) },
                modifier = Modifier.testTag("network_sparkline_card")
            ) {
                SectionHeader(
                    title = "Network Throughput",
                    subtitle = "Interface ${networkInfo.interfaceName} · IP ${networkInfo.ipAddress}",
                    trailing = {
                        StatusPill(
                            label = networkInfo.networkType,
                            status = if (networkInfo.isInternetAvailable) TelemetryStatus.OPTIMAL else TelemetryStatus.UNAVAILABLE
                        )
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    MiniMonoStat(
                        label = "DOWNLINK",
                        value = String.format(Locale.getDefault(), "%.1f KB/s", networkInfo.downloadSpeedKbps),
                        valueColor = colors.info,
                        modifier = Modifier.weight(1f)
                    )
                    MiniMonoStat(
                        label = "UPLINK",
                        value = String.format(Locale.getDefault(), "%.1f KB/s", networkInfo.uploadSpeedKbps),
                        valueColor = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    MiniMonoStat(
                        label = "SAMPLES",
                        value = "${networkHistory.size}",
                        valueColor = colors.textSecondary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                TelemetrySparkline(
                    samples = networkHistory,
                    lineColor = colors.info,
                    height = 66.dp,
                    emptyLabel = "Collecting samples..."
                )
            }
        }

        // Honest System Health Snapshot
        item {
            PrecisionCard {
                SectionHeader(
                    title = "System Health Summary",
                    subtitle = "Measured OS states vs calculated ratios",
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
                Spacer(modifier = Modifier.height(8.dp))
                SpecRow(
                    label = "Thermal State (OS)",
                    value = thermalZones.osThermalState,
                    tag = "Measured",
                    hapticsEnabled = prefs.hapticsEnabled
                )
                SpecRow(
                    label = "Battery Health",
                    value = "${batteryInfo.healthStatus} · ${batteryInfo.chargingStatus}",
                    tag = "Measured",
                    hapticsEnabled = prefs.hapticsEnabled
                )
                SpecRow(
                    label = "Memory Pressure",
                    value = if (ramInfo.isLowMemory) "Low Memory Warning" else "Normal (${ramHistory.size} samples)",
                    tag = "Measured",
                    hapticsEnabled = prefs.hapticsEnabled
                )
                SpecRow(
                    label = "Battery Temp Samples",
                    value = batteryInfo.temperatureCelsius?.let {
                        "${formatTemperature(it, prefs.useFahrenheit)} (${batteryTempHistory.size} pts)"
                    } ?: "Unavailable",
                    isUnavailable = batteryInfo.temperatureCelsius == null,
                    tag = if (batteryInfo.temperatureCelsius != null) "Measured" else "Unavailable",
                    hapticsEnabled = prefs.hapticsEnabled,
                    showDivider = false
                )
            }
        }

        // Quick Access Tiles (Icon + Title + Subtitle Row Cards)
        item {
            SectionHeader(
                title = "Quick Access",
                subtitle = "Jump straight into subsystem explorers & labs"
            )
        }

        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val twoColumns = maxWidth >= 600.dp
                val tiles = listOf(
                    QuickTileSpec(
                        title = "Hardware Explorer",
                        subtitle = "SoC, GPU, Display & Camera specs",
                        icon = Icons.Outlined.Build,
                        metric = "${cpuInfo.coreCount}C · ${displayInfo.refreshRate.toInt()}Hz",
                        tag = "quick_hardware_tile",
                        onClick = { onNavigatePrimary(PrimaryDestination.HARDWARE) }
                    ),
                    QuickTileSpec(
                        title = "Performance Center",
                        subtitle = "Multi-core CPU, RAM & Storage I/O test",
                        icon = Icons.Outlined.PlayArrow,
                        metric = "Benchmark",
                        tag = "quick_performance_tile",
                        onClick = { onNavigatePrimary(PrimaryDestination.PERFORMANCE) }
                    ),
                    QuickTileSpec(
                        title = "Battery Intelligence",
                        subtitle = batteryInfo.chargingSpeedLabel,
                        icon = batteryIcon,
                        metric = batteryPct?.let { "$it%" } ?: "N/A",
                        tag = "quick_battery_tile",
                        onClick = { onNavigateSub(SubDestination.BATTERY) }
                    ),
                    QuickTileSpec(
                        title = "Storage & Network",
                        subtitle = "${networkInfo.networkType} · ${formatBytes(storageInfo.freeBytes)} free",
                        icon = Icons.Outlined.List,
                        metric = if (networkInfo.isInternetAvailable) "Online" else "Offline",
                        tag = "quick_storage_network_tile",
                        onClick = { onNavigateSub(SubDestination.STORAGE_NETWORK) }
                    ),
                    QuickTileSpec(
                        title = "Sensor Lab",
                        subtitle = "Live waveforms & vendor calibration data",
                        icon = Icons.Outlined.Search,
                        metric = "${sensors.size} sensors",
                        tag = "quick_sensors_tile",
                        onClick = { onNavigateSub(SubDestination.SENSORS) }
                    ),
                    QuickTileSpec(
                        title = "Diagnostics Lab",
                        subtitle = "Interactive display, touch, audio & I/O checks",
                        icon = Icons.Outlined.CheckCircle,
                        metric = "10 tests",
                        tag = "quick_diagnostics_tile",
                        onClick = { onNavigatePrimary(PrimaryDestination.DIAGNOSTICS) }
                    )
                )

                if (twoColumns) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        tiles.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { spec ->
                                    QuickModuleTile(
                                        title = spec.title,
                                        subtitle = spec.subtitle,
                                        icon = spec.icon,
                                        metric = spec.metric,
                                        onClick = spec.onClick,
                                        testTag = spec.tag,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        tiles.forEach { spec ->
                            QuickModuleTile(
                                title = spec.title,
                                subtitle = spec.subtitle,
                                icon = spec.icon,
                                metric = spec.metric,
                                onClick = spec.onClick,
                                testTag = spec.tag
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

private data class QuickTileSpec(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val metric: String?,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
private fun GaugeTileCard(
    title: String,
    progress: Float,
    valueText: String,
    unitText: String,
    detail: String,
    pillLabel: String,
    pillStatus: TelemetryStatus,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    entryDelayMs: Int = 0
) {
    val colors = InspectorTheme.colors
    PrecisionCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            StatusPill(label = pillLabel, status = pillStatus)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ArcGauge(
                progress = progress,
                valueText = valueText,
                unitText = unitText,
                label = title,
                size = 112.dp,
                strokeWidth = 7.dp,
                accentColor = accentColor,
                entryDelayMs = entryDelayMs
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = detail,
                style = MonoTabularStyle.merge(MaterialTheme.typography.labelSmall),
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun buildBatteryBoltIcon(): ImageVector {
    return ImageVector.Builder(
        name = "BatteryBolt",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(13f, 2f)
            lineTo(4f, 14f)
            horizontalLineTo(12f)
            lineTo(11f, 22f)
            lineTo(20f, 10f)
            horizontalLineTo(12f)
            close()
        }
    }.build()
}
