package com.example

import android.hardware.Sensor
import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import com.example.device.BatteryInfo
import com.example.device.BenchmarkRunRecord
import com.example.device.BenchmarkState
import com.example.device.BenchmarkStatus
import com.example.device.CameraEnumerationSummary
import com.example.device.CameraLensInfo
import com.example.device.CpuInfo
import com.example.device.DeviceSummary
import com.example.device.DiagnosticCategory
import com.example.device.DiagnosticItemState
import com.example.device.DiagnosticItemStatus
import com.example.device.DisplayInfo
import com.example.device.ExtendedDisplayInfo
import com.example.device.GpuInfo
import com.example.device.NetworkInfo
import com.example.device.OsDetails
import com.example.device.PhoneThermalZones
import com.example.device.PrimaryDestination
import com.example.device.RamInfo
import com.example.device.SensorItem
import com.example.device.StorageInfo
import com.example.device.StorageVolumeSnapshot
import com.example.device.ThermalZoneEntry
import com.example.device.UserPreferences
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
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.InspectorTheme
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ThemeModePreference
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlin.math.cos
import kotlin.math.sin
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class DocsScreenshotsTest {

    @get:Rule val composeTestRule = createComposeRule()

    private val defaultPrefs = UserPreferences(
        themeMode = ThemeModePreference.DARK,
        accentPreset = AccentPreset.ELECTRIC_LIME,
        refreshIntervalMs = 2000L,
        hapticsEnabled = true,
        useFahrenheit = false
    )

    private val deviceSummary = DeviceSummary(
        deviceName = "motorola moto g85 5G",
        androidVersion = "15",
        securityPatch = "2025-11-01",
        manufacturer = "Motorola",
        modelNumber = "XT2427-3",
        uptime = "3d 14h 22m",
        sdkLevel = 35,
        kernelVersion = "5.4.274-qgki"
    )

    private val cpuInfo = CpuInfo(
        model = "Qualcomm SM6375 (Snapdragon 6s Gen 3)",
        architecture = "arm64-v8a",
        coreCount = 8,
        coreFrequencies = listOf("2.30 GHz", "2.30 GHz", "2.02 GHz", "2.02 GHz", "1.80 GHz", "1.80 GHz", "1.80 GHz", "1.80 GHz"),
        currentLoad = 0.34f,
        temperatureCelsius = 36.8f,
        temperatureDisplay = "36.8 °C",
        socManufacturer = "Qualcomm",
        supportedAbis = listOf("arm64-v8a", "armeabi-v7a"),
        is64Bit = true,
        onlineCoreCount = 8,
        governor = "schedutil",
        minFrequencyMhz = 300L,
        maxFrequencyMhz = 2304L,
        thermalStatus = "Normal",
        processCpuTimeMs = 14820L
    )

    private val ramInfo = RamInfo(
        totalBytes = 8L * 1024 * 1024 * 1024,
        usedBytes = (4.8 * 1024 * 1024 * 1024).toLong(),
        freeBytes = (3.2 * 1024 * 1024 * 1024).toLong(),
        isLowMemory = false,
        thresholdBytes = 256L * 1024 * 1024,
        memoryClassMb = 256,
        largeMemoryClassMb = 512,
        appHeapUsedBytes = 42L * 1024 * 1024,
        appHeapMaxBytes = 512L * 1024 * 1024,
        nativeHeapAllocatedBytes = 68L * 1024 * 1024,
        swapTotalBytes = 4L * 1024 * 1024 * 1024,
        swapFreeBytes = 2800L * 1024 * 1024
    )

    private val batteryInfo = BatteryInfo(
        percentage = 82,
        voltageVolts = 4.18f,
        voltageMillivolts = 4180,
        temperatureCelsius = 31.4f,
        temperatureFahrenheit = 88.5f,
        chargingStatus = "Discharging",
        isPluggedIn = false,
        plugTypeDetail = "On Battery",
        powerSource = "Battery",
        healthStatus = "Good",
        technology = "Li-ion",
        designCapacityMah = 5000.0,
        chargeCounterMah = 3810.0,
        currentAmperageMa = -310,
        averageAmperageMa = -285,
        wattageWatts = -1.30f,
        energyCounterMwh = 15820.0,
        cycleCount = 148,
        incomingCurrentMa = null,
        outgoingCurrentMa = 310,
        incomingWatts = null,
        outgoingWatts = 1.30f,
        chargePercentPerHour = null,
        drainPercentPerHour = 6.2f,
        chargingSpeedLabel = "Idle",
        fullChargeCapacityMah = 4646.0,
        estimatedHealthPercent = 92.9f,
        wearPercent = 7.1f,
        wearSource = "Charge Counter / Design",
        wearRating = "Excellent",
        wearNote = "Health estimated from charge counter ÷ current level relative to reported design capacity."
    )

    private val thermalZones = PhoneThermalZones(
        batteryTempC = 31.4f,
        cpuTempC = 36.8f,
        osThermalState = "NONE",
        readableZones = listOf(
            ThermalZoneEntry("battery", 31.4f),
            ThermalZoneEntry("cpu-0-0", 36.8f),
            ThermalZoneEntry("skin", 33.2f)
        )
    )

    private val storageInfo = StorageInfo(
        totalBytes = 128L * 1000 * 1000 * 1000,
        usedBytes = 58L * 1000 * 1000 * 1000,
        freeBytes = 70L * 1000 * 1000 * 1000,
        hardwareTotalBytes = 128L * 1000 * 1000 * 1000,
        hardwareFreeBytes = 70L * 1000 * 1000 * 1000,
        systemTotalBytes = 12L * 1000 * 1000 * 1000,
        systemFreeBytes = 1L * 1000 * 1000 * 1000,
        blockSizeBytes = 4096L,
        totalBlocks = 31250000L,
        availableBlocks = 17089843L,
        externalStorageState = Environment.MEDIA_MOUNTED,
        volumes = listOf(
            StorageVolumeSnapshot(
                description = "Internal shared storage",
                state = Environment.MEDIA_MOUNTED,
                isPrimary = true,
                isRemovable = false,
                isEmulated = true,
                path = "/storage/emulated/0",
                uuid = null,
                totalBytes = 128L * 1000 * 1000 * 1000,
                freeBytes = 70L * 1000 * 1000 * 1000
            )
        )
    )

    private val networkInfo = NetworkInfo(
        wifiStatus = "Connected",
        mobileDataStatus = "Standby (5G NR)",
        ipAddress = "192.168.1.42",
        dnsServers = listOf("192.168.1.1", "8.8.8.8"),
        interfaceName = "wlan0",
        signalStrength = "-54 dBm (Excellent)",
        networkType = "Wi-Fi 5 (5 GHz)",
        wifiSsid = "StudioLab_5G",
        wifiRssiDbm = -54,
        wifiSignalPercent = 88,
        wifiSignalBars = 4,
        wifiLinkSpeedMbps = 433,
        wifiFrequencyGhz = "5.18 GHz",
        isWifiConnected = true,
        isCellularConnected = false,
        isVpnActive = false,
        isValidated = true,
        cellularCarrier = "Jio 5G",
        isInternetAvailable = true,
        downloadSpeedKbps = 4820f,
        uploadSpeedKbps = 640f,
        totalRxBytes = 2420L * 1024 * 1024,
        totalTxBytes = 318L * 1024 * 1024
    )

    private val displayInfo = DisplayInfo(
        resolution = "1080 × 2400",
        refreshRate = 120f,
        dpi = 400,
        screenSizeInches = 6.67
    )

    private val extDisplayInfo = ExtendedDisplayInfo(
        resolution = "1080 × 2400",
        widthPx = 1080,
        heightPx = 2400,
        densityDpi = 400,
        xdpi = 395f,
        ydpi = 395f,
        refreshRateHz = 120f,
        supportedRefreshRatesHz = listOf(60f, 90f, 120f),
        diagonalInches = 6.67,
        hdrTypes = listOf("HDR10", "HLG"),
        maxLuminanceNits = 1600f,
        minLuminanceNits = 2f,
        isWideColorGamut = true
    )

    private val gpuInfo = GpuInfo(
        renderer = "Adreno (TM) 619",
        vendor = "Qualcomm",
        version = "OpenGL ES 3.2 V@0530.0",
        glEsVersion = "3.2",
        extensionCount = 194,
        isAvailable = true
    )

    private val osDetails = OsDetails(
        androidVersion = "15",
        codeName = "VanillaIceCream",
        sdkInt = 35,
        buildId = "V1UO35H.74-16-4",
        securityPatch = "2025-11-01",
        buildTags = "release-keys",
        fingerprint = "motorola/malmo_g/malmo:15/V1UO35H.74-16-4/release-keys",
        bootloader = "MBM-3.0-malmo-a1c2e",
        radioVersion = "M6375_HI434_03.562",
        kernelVersion = "5.4.274-qgki",
        javaVmVersion = "2.1.0",
        osArch = "aarch64",
        brand = "motorola",
        productBoard = "malmo / holi",
        buildType = "user",
        localeTimezone = "en-US / IST"
    )

    private val cameraModules = listOf(
        CameraLensInfo(
            id = "0",
            facing = "Rear Camera",
            megapixels = "12.7 MP",
            pixelArray = "4096 × 3096",
            physicalSizeMm = "6.56 × 4.92 mm",
            apertures = "f/1.79",
            focalLengthsMm = "4.82 mm",
            hasFlash = true,
            hardwareLevel = "FULL",
            capabilities = listOf("RAW", "Manual Sensor", "Manual ISP"),
            equivalentFocalLength35mm = "~25 mm (35mm eq.)",
            lensRole = "Wide Main",
            zoomRatioRange = "1.0× – 8.0×",
            maxJpegResolution = "12.7 MP (4096 × 3096)",
            activeArraySize = "4096 × 3096",
            hasOis = true,
            focusInfo = "Auto Focus (min ~10 cm)",
            sensorOrientationDeg = 90
        ),
        CameraLensInfo(
            id = "2",
            facing = "Rear Camera",
            megapixels = "8.1 MP",
            pixelArray = "3264 × 2488",
            physicalSizeMm = "3.66 × 2.79 mm",
            apertures = "f/2.20",
            focalLengthsMm = "1.78 mm",
            hasFlash = false,
            hardwareLevel = "FULL",
            capabilities = listOf("Manual Sensor", "Manual ISP"),
            equivalentFocalLength35mm = "~17 mm (35mm eq.)",
            lensRole = "Ultra-Wide / Macro",
            maxJpegResolution = "8.1 MP (3264 × 2488)",
            activeArraySize = "3264 × 2488",
            hasOis = false,
            focusInfo = "Auto Focus (min ~4 cm)",
            sensorOrientationDeg = 90
        ),
        CameraLensInfo(
            id = "1",
            facing = "Front Camera",
            megapixels = "8.0 MP",
            pixelArray = "3264 × 2448",
            physicalSizeMm = "4.57 × 3.43 mm",
            apertures = "f/2.45",
            focalLengthsMm = "2.95 mm",
            hasFlash = false,
            hardwareLevel = "LIMITED",
            capabilities = listOf("Manual Sensor"),
            equivalentFocalLength35mm = "~22 mm (35mm eq.)",
            lensRole = "Selfie Wide",
            maxJpegResolution = "8.0 MP (3264 × 2448)",
            activeArraySize = "3264 × 2448",
            hasOis = false,
            focusInfo = "Fixed Focus (FF)",
            sensorOrientationDeg = 270
        )
    )

    private val cameraSummary = CameraEnumerationSummary(
        publicCameraIds = listOf("0", "1", "2"),
        concurrentCameraSets = listOf(listOf("0", "1")),
        physicalSubIds = emptyList(),
        probedAuxiliaryIds = emptyList()
    )

    private val sensors = listOf(
        SensorItem(
            id = 1,
            name = "LSM6DSO Accelerometer",
            vendor = "STMicroelectronics",
            typeString = "Accelerometer",
            power = 0.25f,
            sensorType = Sensor.TYPE_ACCELEROMETER,
            resolution = 0.00239f,
            maxRange = 78.45f,
            minDelayUs = 2500,
            isWakeUp = false,
            reportingMode = "Continuous"
        ),
        SensorItem(
            id = 2,
            name = "LSM6DSO Gyroscope",
            vendor = "STMicroelectronics",
            typeString = "Gyroscope",
            power = 0.55f,
            sensorType = Sensor.TYPE_GYROSCOPE,
            resolution = 0.00106f,
            maxRange = 34.9f,
            minDelayUs = 2500,
            isWakeUp = false,
            reportingMode = "Continuous"
        ),
        SensorItem(
            id = 3,
            name = "AK09918 Magnetometer",
            vendor = "AKM",
            typeString = "Magnetic Field",
            power = 1.1f,
            sensorType = Sensor.TYPE_MAGNETIC_FIELD,
            resolution = 0.15f,
            maxRange = 4912f,
            minDelayUs = 10000,
            isWakeUp = false,
            reportingMode = "Continuous"
        ),
        SensorItem(
            id = 4,
            name = "STK33562 Ambient Light",
            vendor = "Sensortek",
            typeString = "Light",
            power = 0.09f,
            sensorType = Sensor.TYPE_LIGHT,
            resolution = 1.0f,
            maxRange = 65535f,
            minDelayUs = 0,
            isWakeUp = false,
            reportingMode = "On Change"
        )
    )

    private val benchmarkState = BenchmarkState(
        status = BenchmarkStatus.COMPLETED,
        progress = 1f,
        currentTestName = "Completed",
        logs = listOf(
            "CPU multi-core math: 1,842 Kops/s",
            "RAM seq bandwidth: 9,420 MB/s",
            "Storage sequential R/W: 612 MB/s",
            "Composite score finalized: 7840"
        ),
        cpuScore = 8120,
        ramScore = 7950,
        storageScore = 7450,
        cpuSpeedOps = 1842.0,
        ramSpeedMbs = 9420.0,
        storageSpeedMbs = 612.0,
        overallScore = 7840,
        history = listOf(
            BenchmarkRunRecord(3L, "12:14", 7840, 8120, 7950, 7450, 1842.0, 9420.0, 612.0, 4210L),
            BenchmarkRunRecord(2L, "11:58", 7610, 7890, 7720, 7220, 1790.0, 9140.0, 594.0, 4380L),
            BenchmarkRunRecord(1L, "11:40", 7490, 7710, 7610, 7150, 1748.0, 8980.0, 588.0, 4410L)
        )
    )

    private val diagnosticItems = listOf(
        DiagnosticItemState(DiagnosticCategory.DISPLAY, DiagnosticItemStatus.PASSED, "RGB & black fields verified", "120 Hz mode confirmed."),
        DiagnosticItemState(DiagnosticCategory.TOUCH, DiagnosticItemStatus.PASSED, "16/16 grid zones registered", "Multi-touch digitizer nominal."),
        DiagnosticItemState(DiagnosticCategory.SENSORS, DiagnosticItemStatus.PASSED, "4 active streams receiving events", "LSM6DSO delivering at ~50 Hz."),
        DiagnosticItemState(DiagnosticCategory.CAMERA, DiagnosticItemStatus.PASSED, "3 Camera2 IDs responded", "Rear main/UW + front enumerated."),
        DiagnosticItemState(DiagnosticCategory.MICROPHONE, DiagnosticItemStatus.IDLE, "Not yet run", ""),
        DiagnosticItemState(DiagnosticCategory.BATTERY, DiagnosticItemStatus.PASSED, "Health Good · 4.18 V · 31.4 °C", "Within nominal thermal range."),
        DiagnosticItemState(DiagnosticCategory.STORAGE, DiagnosticItemStatus.PASSED, "512 KB R/W SHA-256 verified", "70 GB free available.")
    )

    private fun capture(path: String, content: @Composable () -> Unit) {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            MyApplicationTheme(
                darkTheme = true,
                accentPreset = AccentPreset.ELECTRIC_LIME
            ) {
                LiquidGlassBackdrop {
                    content()
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(1600L)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = path)
    }

    @Composable
    private fun PrimaryChrome(activeTab: PrimaryDestination, body: @Composable () -> Unit) {
        val colors = InspectorTheme.colors
        val navGlassTokens = rememberLiquidGlassTokens(variant = LiquidGlassVariant.NAVIGATION)
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(navGlassTokens.fillBrush)
                ) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = Color.White.copy(alpha = 0.12f)
                    )
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp
                    ) {
                        PrimaryDestination.entries.forEach { dest ->
                            val selected = activeTab == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = {},
                                icon = {
                                    Icon(
                                        imageVector = when (dest) {
                                            PrimaryDestination.OVERVIEW -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                                            PrimaryDestination.HARDWARE -> if (selected) Icons.Filled.Info else Icons.Outlined.Info
                                            PrimaryDestination.PERFORMANCE -> if (selected) Icons.Filled.Build else Icons.Outlined.Build
                                            PrimaryDestination.DIAGNOSTICS -> if (selected) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle
                                            PrimaryDestination.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
                                        },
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
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                body()
            }
        }
    }

    @Test
    fun capture_overview() = capture("../docs/screenshots/overview.png") {
        PrimaryChrome(PrimaryDestination.OVERVIEW) {
            OverviewScreen(
                deviceSummary = deviceSummary,
                cpuInfo = cpuInfo,
                ramInfo = ramInfo,
                batteryInfo = batteryInfo,
                thermalZones = thermalZones,
                storageInfo = storageInfo,
                networkInfo = networkInfo,
                displayInfo = displayInfo,
                sensors = sensors,
                cpuHistory = listOf(22f, 28f, 35f, 31f, 39f, 33f, 29f, 36f, 34f, 32f, 38f, 34f),
                ramHistory = listOf(56f, 58f, 59f, 59f, 60f, 61f, 60f, 60f, 61f, 60f),
                batteryTempHistory = listOf(29.8f, 30.1f, 30.4f, 30.7f, 31.0f, 31.2f, 31.4f),
                networkHistory = listOf(420f, 1180f, 2450f, 1890f, 3620f, 2980f, 4820f, 4120f, 3760f, 4540f, 4820f),
                prefs = defaultPrefs,
                isRefreshing = false,
                onRefresh = {},
                onOpenSettings = {},
                onNavigatePrimary = {},
                onNavigateSub = {}
            )
        }
    }

    @Test
    fun capture_hardware() = capture("../docs/screenshots/hardware.png") {
        PrimaryChrome(PrimaryDestination.HARDWARE) {
            HardwareScreen(
                cpuInfo = cpuInfo,
                ramInfo = ramInfo,
                gpuInfo = gpuInfo,
                displayInfo = extDisplayInfo,
                storageInfo = storageInfo,
                cameraModules = cameraModules,
                osDetails = osDetails,
                hapticsEnabled = true,
                cameraSummary = cameraSummary
            )
        }
    }

    @Test
    fun capture_battery() = capture("../docs/screenshots/battery.png") {
        BatteryScreen(
            batteryInfo = batteryInfo,
            thermalZones = thermalZones,
            tempHistory = listOf(29.5f, 29.9f, 30.2f, 30.6f, 30.9f, 31.1f, 31.3f, 31.4f),
            currentHistory = listOf(-240f, -265f, -290f, -310f, -280f, -325f, -295f, -310f),
            prefs = defaultPrefs,
            onToggleFahrenheit = {},
            onBack = {}
        )
    }

    @Test
    fun capture_battery_health() {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            MyApplicationTheme(
                darkTheme = true,
                accentPreset = AccentPreset.ELECTRIC_LIME
            ) {
                LiquidGlassBackdrop {
                    BatteryScreen(
                        batteryInfo = batteryInfo,
                        thermalZones = thermalZones,
                        tempHistory = listOf(29.5f, 29.9f, 30.2f, 30.6f, 30.9f, 31.1f, 31.3f, 31.4f),
                        currentHistory = listOf(-240f, -265f, -290f, -310f, -280f, -325f, -295f, -310f),
                        prefs = defaultPrefs,
                        onToggleFahrenheit = {},
                        onBack = {}
                    )
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(1600L)
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollAction()).performScrollToIndex(2)
        composeTestRule.mainClock.advanceTimeBy(1000L)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/battery_health.png")
    }

    @Test
    fun capture_performance() = capture("../docs/screenshots/performance.png") {
        PrimaryChrome(PrimaryDestination.PERFORMANCE) {
            PerformanceScreen(
                benchmarkState = benchmarkState,
                hapticsEnabled = true,
                onStartBenchmark = {},
                onResetBenchmark = {}
            )
        }
    }

    @Test
    fun capture_diagnostics() = capture("../docs/screenshots/diagnostics.png") {
        PrimaryChrome(PrimaryDestination.DIAGNOSTICS) {
            DiagnosticsScreen(
                items = diagnosticItems,
                onStartDiagnostic = {},
                onCompleteInteractive = { _, _, _, _ -> },
                onResetDiagnostic = {},
                onResetAll = {}
            )
        }
    }

    @Test
    fun capture_sensors() = capture("../docs/screenshots/sensors.png") {
        val wave = (0 until 60).map { i ->
            val t = i * 0.22
            listOf(
                (sin(t) * 2.4 + cos(t * 0.4) * 0.6).toFloat(),
                (cos(t * 0.9) * 1.8 - 0.5).toFloat(),
                (9.65 + sin(t * 1.3) * 0.38).toFloat()
            )
        }
        SensorsScreen(
            sensors = sensors,
            activeSensorId = 1,
            isPaused = false,
            liveValues = wave.last(),
            multiAxisHistory = wave,
            sampleRateHz = 50f,
            isFastMode = true,
            hapticsEnabled = true,
            onSelectSensor = {},
            onTogglePause = {},
            onSetFastMode = {},
            onClearHistory = {},
            onStopSensor = {},
            onBack = {}
        )
    }

    @Test
    fun capture_storage_network() = capture("../docs/screenshots/storage_network.png") {
        StorageNetworkScreen(
            storageInfo = storageInfo,
            networkInfo = networkInfo,
            networkHistory = listOf(420f, 1180f, 2450f, 1890f, 3620f, 2980f, 4820f, 4120f, 3760f, 4540f, 4820f),
            prefs = defaultPrefs,
            onBack = {}
        )
    }

    @Test
    fun capture_settings() = capture("../docs/screenshots/settings.png") {
        PrimaryChrome(PrimaryDestination.SETTINGS) {
            SettingsScreen(
                prefs = defaultPrefs,
                onSetThemeMode = {},
                onSetAccentPreset = {},
                onSetRefreshIntervalMs = {},
                onSetHapticsEnabled = {},
                onSetUseFahrenheit = {}
            )
        }
    }
}
