package com.example.device

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.Color
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassVariant
import com.example.ui.components.rememberLiquidGlassTokens
import com.example.ui.screens.BatteryScreen
import com.example.ui.screens.DiagnosticsScreen
import com.example.ui.screens.HardwareScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.PerformanceScreen
import com.example.ui.screens.SensorsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StorageNetworkScreen
import com.example.ui.theme.InspectorTheme

@Composable
fun DeviceInspectorApp(viewModel: DeviceViewModel) {
    val colors = InspectorTheme.colors

    val prefs by viewModel.userPreferences.collectAsStateWithLifecycle()
    val activeTab by viewModel.activePrimaryTab.collectAsStateWithLifecycle()
    val activeSub by viewModel.activeSubScreen.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    val deviceSummary by viewModel.deviceSummary.collectAsStateWithLifecycle()
    val osDetails by viewModel.osDetails.collectAsStateWithLifecycle()
    val cpuInfo by viewModel.cpuInfo.collectAsStateWithLifecycle()
    val ramInfo by viewModel.ramInfo.collectAsStateWithLifecycle()
    val gpuInfo by viewModel.gpuInfo.collectAsStateWithLifecycle()
    val batteryInfo by viewModel.batteryInfo.collectAsStateWithLifecycle()
    val thermalZones by viewModel.thermalZones.collectAsStateWithLifecycle()
    val storageInfo by viewModel.storageInfo.collectAsStateWithLifecycle()
    val networkInfo by viewModel.networkInfo.collectAsStateWithLifecycle()
    val displayInfo by viewModel.displayInfo.collectAsStateWithLifecycle()
    val extDisplayInfo by viewModel.extendedDisplayInfo.collectAsStateWithLifecycle()
    val cameraModules by viewModel.cameraModules.collectAsStateWithLifecycle()
    val cameraSummary by viewModel.cameraSummary.collectAsStateWithLifecycle()
    val sensors by viewModel.sensorList.collectAsStateWithLifecycle()

    val cpuHistory by viewModel.cpuLoadHistory.collectAsStateWithLifecycle()
    val ramHistory by viewModel.ramHistory.collectAsStateWithLifecycle()
    val batteryTempHistory by viewModel.batteryTempHistory.collectAsStateWithLifecycle()
    val batteryCurrentHistory by viewModel.batteryCurrentHistory.collectAsStateWithLifecycle()
    val networkHistory by viewModel.networkThroughputHistory.collectAsStateWithLifecycle()

    val benchmarkState by viewModel.benchmarkState.collectAsStateWithLifecycle()
    val diagnosticItems by viewModel.diagnosticItems.collectAsStateWithLifecycle()

    val activeSensorId by viewModel.activeSensorId.collectAsStateWithLifecycle()
    val isSensorPaused by viewModel.isSensorPaused.collectAsStateWithLifecycle()
    val liveSensorValues by viewModel.liveSensorValues.collectAsStateWithLifecycle()
    val sensorMultiAxisHistory by viewModel.sensorMultiAxisHistory.collectAsStateWithLifecycle()
    val sensorSampleRateHz by viewModel.sensorSampleRateHz.collectAsStateWithLifecycle()
    val sensorFastMode by viewModel.sensorFastMode.collectAsStateWithLifecycle()

    BackHandler(enabled = activeSub != null || activeTab != PrimaryDestination.OVERVIEW) {
        viewModel.navigateBack()
    }

    val navContent: @Composable () -> Unit = {
        val currentKey = activeSub?.route ?: activeTab.route
        Crossfade(
            targetState = currentKey,
            animationSpec = tween(durationMillis = 180),
            label = "screenTransition"
        ) { key ->
            when (key) {
                SubDestination.BATTERY.route -> BatteryScreen(
                    batteryInfo = batteryInfo,
                    thermalZones = thermalZones,
                    tempHistory = batteryTempHistory,
                    currentHistory = batteryCurrentHistory,
                    prefs = prefs,
                    onToggleFahrenheit = { viewModel.setUseFahrenheit(it) },
                    onBack = { viewModel.navigateBack() }
                )
                SubDestination.SENSORS.route -> SensorsScreen(
                    sensors = sensors,
                    activeSensorId = activeSensorId,
                    isPaused = isSensorPaused,
                    liveValues = liveSensorValues,
                    multiAxisHistory = sensorMultiAxisHistory,
                    sampleRateHz = sensorSampleRateHz,
                    isFastMode = sensorFastMode,
                    hapticsEnabled = prefs.hapticsEnabled,
                    onSelectSensor = { viewModel.startSensorLogging(it) },
                    onTogglePause = { viewModel.toggleSensorPause() },
                    onSetFastMode = { viewModel.setSensorFastMode(it) },
                    onClearHistory = { viewModel.clearSensorHistory() },
                    onStopSensor = { viewModel.stopSensorLogging() },
                    onBack = { viewModel.navigateBack() }
                )
                SubDestination.STORAGE_NETWORK.route -> StorageNetworkScreen(
                    storageInfo = storageInfo,
                    networkInfo = networkInfo,
                    networkHistory = networkHistory,
                    prefs = prefs,
                    onBack = { viewModel.navigateBack() }
                )
                PrimaryDestination.HARDWARE.route -> HardwareScreen(
                    cpuInfo = cpuInfo,
                    ramInfo = ramInfo,
                    gpuInfo = gpuInfo,
                    displayInfo = extDisplayInfo,
                    storageInfo = storageInfo,
                    cameraModules = cameraModules,
                    osDetails = osDetails,
                    hapticsEnabled = prefs.hapticsEnabled,
                    cameraSummary = cameraSummary
                )
                PrimaryDestination.PERFORMANCE.route -> PerformanceScreen(
                    benchmarkState = benchmarkState,
                    hapticsEnabled = prefs.hapticsEnabled,
                    onStartBenchmark = { viewModel.startBenchmarkTest() },
                    onResetBenchmark = { viewModel.resetBenchmarkTest() }
                )
                PrimaryDestination.DIAGNOSTICS.route -> DiagnosticsScreen(
                    items = diagnosticItems,
                    onStartDiagnostic = { viewModel.startDiagnostic(it) },
                    onCompleteInteractive = { cat, ok, sum, det ->
                        viewModel.completeInteractiveDiagnostic(cat, ok, sum, det)
                    },
                    onResetDiagnostic = { viewModel.resetDiagnostic(it) },
                    onResetAll = { viewModel.resetAllDiagnostics() }
                )
                PrimaryDestination.SETTINGS.route -> SettingsScreen(
                    prefs = prefs,
                    onSetThemeMode = { viewModel.setThemeMode(it) },
                    onSetAccentPreset = { viewModel.setAccentPreset(it) },
                    onSetRefreshIntervalMs = { viewModel.setRefreshIntervalMs(it) },
                    onSetHapticsEnabled = { viewModel.setHapticsEnabled(it) },
                    onSetUseFahrenheit = { viewModel.setUseFahrenheit(it) }
                )
                else -> OverviewScreen(
                    deviceSummary = deviceSummary,
                    cpuInfo = cpuInfo,
                    ramInfo = ramInfo,
                    batteryInfo = batteryInfo,
                    thermalZones = thermalZones,
                    storageInfo = storageInfo,
                    networkInfo = networkInfo,
                    displayInfo = displayInfo,
                    sensors = sensors,
                    cpuHistory = cpuHistory,
                    ramHistory = ramHistory,
                    batteryTempHistory = batteryTempHistory,
                    networkHistory = networkHistory,
                    prefs = prefs,
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.refreshNow() },
                    onOpenSettings = { viewModel.selectPrimaryTab(PrimaryDestination.SETTINGS) },
                    onNavigatePrimary = { viewModel.selectPrimaryTab(it) },
                    onNavigateSub = { viewModel.openSubScreen(it) }
                )
            }
        }
    }

    val navGlassTokens = rememberLiquidGlassTokens(LiquidGlassVariant.NAVIGATION)

    LiquidGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            if (useRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    if (activeSub == null) {
                        NavigationRail(
                            containerColor = colors.surfacePrimary.copy(alpha = if (colors.isDark) 0.86f else 0.92f),
                            contentColor = colors.textPrimary,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                        PrimaryDestination.entries.forEach { dest ->
                            val selected = activeTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectPrimaryTab(dest) },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.accent,
                                    selectedTextColor = colors.accent,
                                    indicatorColor = colors.accentContainer,
                                    unselectedIconColor = colors.textSecondary,
                                    unselectedTextColor = colors.textSecondary
                                ),
                                modifier = Modifier.testTag("nav_rail_${dest.route}")
                            )
                        }
                    }
                    VerticalDivider(thickness = 1.dp, color = colors.border)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 900.dp)
                            .fillMaxWidth()
                    ) {
                        navContent()
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    if (activeSub == null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(navGlassTokens.fillBrush)
                        ) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = if (colors.isDark) Color.White.copy(alpha = 0.12f) else colors.border
                            )
                            NavigationBar(
                                containerColor = Color.Transparent,
                                tonalElevation = 0.dp
                            ) {
                                PrimaryDestination.entries.forEach { dest ->
                                    val selected = activeTab == dest
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectPrimaryTab(dest) },
                                        icon = {
                                            Icon(
                                                imageVector = destinationIcon(dest, selected),
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = colors.accent,
                                            selectedTextColor = colors.accent,
                                            indicatorColor = colors.accentContainer,
                                            unselectedIconColor = colors.textSecondary,
                                            unselectedTextColor = colors.textSecondary
                                        ),
                                        modifier = Modifier.testTag("nav_bar_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .let { if (activeSub != null) it.navigationBarsPadding() else it }
                ) {
                    navContent()
                }
                }
            }
        }
    }
}

private fun destinationIcon(dest: PrimaryDestination, selected: Boolean): ImageVector {
    return when (dest) {
        PrimaryDestination.OVERVIEW -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        PrimaryDestination.HARDWARE -> if (selected) Icons.Filled.Info else Icons.Outlined.Info
        PrimaryDestination.PERFORMANCE -> if (selected) Icons.Filled.Build else Icons.Outlined.Build
        PrimaryDestination.DIAGNOSTICS -> if (selected) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle
        PrimaryDestination.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
    }
}
