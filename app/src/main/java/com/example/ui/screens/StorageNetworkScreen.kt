package com.example.ui.screens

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.device.NetworkInfo
import com.example.device.StorageInfo
import com.example.device.UserPreferences
import com.example.device.formatBytes
import com.example.ui.components.ArcGauge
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
fun StorageNetworkScreen(
    storageInfo: StorageInfo,
    networkInfo: NetworkInfo,
    networkHistory: List<Float>,
    prefs: UserPreferences,
    onBack: () -> Unit
) {
    val colors = InspectorTheme.colors
    val usedRatio = if (storageInfo.totalBytes > 0L) {
        (storageInfo.usedBytes.toFloat() / storageInfo.totalBytes.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("storage_network_screen")
    ) {
        SubScreenHeader(
            title = "Storage & Network",
            subtitle = "Partition capacity & active ConnectivityManager telemetry",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Storage Capacity Hero
            item {
                PrecisionCard {
                    SectionHeader(
                        title = "Storage Capacity",
                        subtitle = "Measured via StatFs & StorageStatsManager"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArcGauge(
                            progress = usedRatio,
                            valueText = "${(usedRatio * 100).toInt()}%",
                            label = "USED",
                            size = 104.dp,
                            strokeWidth = 7.dp
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${formatBytes(storageInfo.usedBytes)} used",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${formatBytes(storageInfo.freeBytes)} available of ${formatBytes(storageInfo.totalBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            // Segmented Linear Allocation Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(colors.surfaceElevated)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(usedRatio)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(colors.accent)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    SpecRow("Hardware Physical Volume", formatBytes(storageInfo.hardwareTotalBytes), hapticsEnabled = prefs.hapticsEnabled)
                    SpecRow("Internal Data Total", formatBytes(storageInfo.totalBytes), hapticsEnabled = prefs.hapticsEnabled)
                    SpecRow("Internal Data Available", formatBytes(storageInfo.freeBytes), hapticsEnabled = prefs.hapticsEnabled)
                    SpecRow(
                        "System Root Partition",
                        if (storageInfo.systemTotalBytes > 0L) formatBytes(storageInfo.systemTotalBytes) else "Unavailable",
                        isUnavailable = storageInfo.systemTotalBytes <= 0L,
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow("Filesystem Block Size", "${storageInfo.blockSizeBytes} bytes", hapticsEnabled = prefs.hapticsEnabled)
                    SpecRow(
                        "External Media State",
                        storageInfo.externalStorageState,
                        hapticsEnabled = prefs.hapticsEnabled,
                        showDivider = storageInfo.volumes.isNotEmpty()
                    )

                    storageInfo.volumes.forEachIndexed { idx, vol ->
                        SpecRow(
                            label = vol.description,
                            value = "${vol.state} · ${if (vol.totalBytes > 0L) "${formatBytes(vol.freeBytes)} free / ${formatBytes(vol.totalBytes)}" else "Size N/A"}",
                            tag = if (vol.isRemovable) "Removable" else if (vol.isEmulated) "Emulated" else "Physical",
                            hapticsEnabled = prefs.hapticsEnabled,
                            showDivider = idx < storageInfo.volumes.lastIndex
                        )
                    }
                }
            }

            // Network Telemetry
            item {
                PrecisionCard {
                    SectionHeader(
                        title = "Network Interface",
                        subtitle = "Active transport via ConnectivityManager & LinkProperties",
                        trailing = {
                            StatusPill(
                                label = networkInfo.networkType,
                                status = if (networkInfo.isInternetAvailable) TelemetryStatus.OPTIMAL else TelemetryStatus.UNAVAILABLE
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SpecRow("Internet Validated (OS)", if (networkInfo.isValidated) "Validated" else "Unvalidated / Offline", hapticsEnabled = prefs.hapticsEnabled)
                    SpecRow("Active Interface", networkInfo.interfaceName, isUnavailable = networkInfo.interfaceName == "Unavailable", hapticsEnabled = prefs.hapticsEnabled)
                    SpecRow("Local IP Address", networkInfo.ipAddress, isUnavailable = networkInfo.ipAddress == "Unavailable", hapticsEnabled = prefs.hapticsEnabled)
                    SpecRow(
                        "DNS Servers",
                        if (networkInfo.dnsServers.isNotEmpty()) networkInfo.dnsServers.joinToString(", ") else "Unavailable",
                        isUnavailable = networkInfo.dnsServers.isEmpty(),
                        hapticsEnabled = prefs.hapticsEnabled
                    )
                    SpecRow("VPN Tunnel", if (networkInfo.isVpnActive) "Active" else "Inactive", hapticsEnabled = prefs.hapticsEnabled)
                    SpecRow("Wi-Fi Status", networkInfo.wifiStatus, hapticsEnabled = prefs.hapticsEnabled)
                    if (networkInfo.isWifiConnected) {
                        SpecRow("Wi-Fi SSID", networkInfo.wifiSsid, isUnavailable = networkInfo.wifiSsid.contains("Restricted", true), hapticsEnabled = prefs.hapticsEnabled)
                        SpecRow("Wi-Fi BSSID", networkInfo.wifiBssid, isUnavailable = networkInfo.wifiBssid.contains("Restricted", true), hapticsEnabled = prefs.hapticsEnabled)
                        SpecRow(
                            "Signal Strength",
                            networkInfo.wifiRssiDbm?.let { "$it dBm (${networkInfo.wifiSignalPercent ?: 0}%)" } ?: "Unavailable",
                            isUnavailable = networkInfo.wifiRssiDbm == null,
                            hapticsEnabled = prefs.hapticsEnabled
                        )
                        SpecRow(
                            "Link Speed",
                            networkInfo.wifiLinkSpeedMbps?.let { "$it Mbps" } ?: "Unavailable",
                            isUnavailable = networkInfo.wifiLinkSpeedMbps == null,
                            hapticsEnabled = prefs.hapticsEnabled
                        )
                        SpecRow("Frequency Band", networkInfo.wifiFrequencyGhz, isUnavailable = networkInfo.wifiFrequencyGhz == "Unavailable", hapticsEnabled = prefs.hapticsEnabled)
                    }
                    SpecRow("Cellular Carrier", networkInfo.cellularCarrier, isUnavailable = networkInfo.cellularCarrier == "Unavailable", hapticsEnabled = prefs.hapticsEnabled)
                    SpecRow("Device RX Since Boot", formatBytes(networkInfo.totalRxBytes), hapticsEnabled = prefs.hapticsEnabled)
                    SpecRow("Device TX Since Boot", formatBytes(networkInfo.totalTxBytes), hapticsEnabled = prefs.hapticsEnabled, showDivider = false)
                }
            }

            // Observed Traffic Rate Sparkline
            item {
                PrecisionCard {
                    SectionHeader(
                        title = "Observed Interface Throughput",
                        subtitle = String.format(
                            Locale.getDefault(),
                            "RX %.1f KB/s · TX %.1f KB/s (TrafficStats delta)",
                            networkInfo.downloadSpeedKbps,
                            networkInfo.uploadSpeedKbps
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TelemetrySparkline(
                        samples = networkHistory,
                        lineColor = colors.info,
                        height = 76.dp,
                        emptyLabel = "Collecting interface traffic deltas..."
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Note: For live external reachability and TCP latency verification, use the Network test in the Diagnostics tab.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
