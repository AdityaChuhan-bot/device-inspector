package com.example.device

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.telephony.TelephonyManager
import android.util.DisplayMetrics
import android.view.WindowManager
import java.io.File
import java.net.Inet4Address
import java.net.Inet6Address
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sqrt

// --- Data Structures (Strict Honest Telemetry: null when restricted/unavailable) ---

data class HardwareInfo(
    val cpu: String,
    val ram: String,
    val battery: String,
    val screenResolution: String
)

data class DeviceSummary(
    val deviceName: String,
    val androidVersion: String,
    val securityPatch: String,
    val manufacturer: String,
    val modelNumber: String,
    val uptime: String,
    val sdkLevel: Int,
    val kernelVersion: String
)

data class OsDetails(
    val androidVersion: String,
    val codeName: String,
    val sdkInt: Int,
    val buildId: String,
    val securityPatch: String,
    val buildTags: String,
    val fingerprint: String,
    val bootloader: String,
    val radioVersion: String,
    val kernelVersion: String,
    val javaVmVersion: String,
    val osArch: String,
    val brand: String,
    val productBoard: String,
    val buildType: String,
    val localeTimezone: String
)

data class CpuInfo(
    val model: String,
    val architecture: String,
    val coreCount: Int,
    val coreFrequencies: List<String>,
    val currentLoad: Float,
    val temperatureCelsius: Float?,
    val temperatureDisplay: String,
    val socManufacturer: String = "Unavailable",
    val supportedAbis: List<String> = emptyList(),
    val is64Bit: Boolean = false,
    val onlineCoreCount: Int = coreCount,
    val governor: String = "Unavailable",
    val minFrequencyMhz: Long = 0L,
    val maxFrequencyMhz: Long = 0L,
    val thermalStatus: String = "Normal",
    val processCpuTimeMs: Long = 0L,
    val clockTicksHz: Long = 100L
)

data class RamInfo(
    val totalBytes: Long,
    val usedBytes: Long,
    val freeBytes: Long,
    val isLowMemory: Boolean = false,
    val thresholdBytes: Long = 0L,
    val memoryClassMb: Int = 0,
    val largeMemoryClassMb: Int = 0,
    val isLowRamDevice: Boolean = false,
    val appHeapUsedBytes: Long = 0L,
    val appHeapMaxBytes: Long = 0L,
    val nativeHeapAllocatedBytes: Long = 0L,
    val swapTotalBytes: Long = 0L,
    val swapFreeBytes: Long = 0L,
    val cachedKernelBytes: Long = 0L
)

data class BatteryInfo(
    val percentage: Int?,
    val voltageVolts: Float?,
    val voltageMillivolts: Int?,
    val temperatureCelsius: Float?,
    val temperatureFahrenheit: Float?,
    val chargingStatus: String,
    val isPluggedIn: Boolean,
    val plugTypeDetail: String,
    val powerSource: String,
    val healthStatus: String,
    val technology: String,
    val designCapacityMah: Double?,
    val chargeCounterMah: Double?,
    val currentAmperageMa: Int?,
    val averageAmperageMa: Int?,
    val wattageWatts: Float?,
    val energyCounterMwh: Double?,
    val cycleCount: Int?,
    val incomingCurrentMa: Int?,
    val outgoingCurrentMa: Int?,
    val incomingWatts: Float?,
    val outgoingWatts: Float?,
    val chargePercentPerHour: Float?,
    val drainPercentPerHour: Float?,
    val chargingSpeedLabel: String,
    val fullChargeCapacityMah: Double? = null,
    val estimatedHealthPercent: Float? = null,
    val wearPercent: Float? = null,
    val wearSource: String = "Unavailable",
    val wearRating: String = "Unavailable",
    val wearNote: String? = null
)

data class ThermalZoneEntry(
    val name: String,
    val tempCelsius: Float
)

data class PhoneThermalZones(
    val batteryTempC: Float?,
    val cpuTempC: Float?,
    val osThermalState: String,
    val readableZones: List<ThermalZoneEntry> = emptyList()
)

data class StorageInfo(
    val totalBytes: Long,
    val usedBytes: Long,
    val freeBytes: Long,
    val hardwareTotalBytes: Long = totalBytes,
    val hardwareFreeBytes: Long = freeBytes,
    val systemTotalBytes: Long = 0L,
    val systemFreeBytes: Long = 0L,
    val blockSizeBytes: Long = 0L,
    val totalBlocks: Long = 0L,
    val availableBlocks: Long = 0L,
    val externalStorageState: String = Environment.MEDIA_UNKNOWN,
    val volumes: List<StorageVolumeSnapshot> = emptyList()
)

data class NetworkInfo(
    val wifiStatus: String,
    val mobileDataStatus: String,
    val ipAddress: String,
    val dnsServers: List<String> = emptyList(),
    val interfaceName: String = "Unavailable",
    val signalStrength: String,
    val networkType: String,
    val wifiSsid: String = "Unavailable",
    val wifiBssid: String = "Unavailable",
    val wifiRssiDbm: Int? = null,
    val wifiSignalPercent: Int? = null,
    val wifiSignalBars: Int? = null,
    val wifiLinkSpeedMbps: Int? = null,
    val wifiFrequencyGhz: String = "Unavailable",
    val isWifiConnected: Boolean = false,
    val isCellularConnected: Boolean = false,
    val isVpnActive: Boolean = false,
    val isValidated: Boolean = false,
    val cellularCarrier: String = "Unavailable",
    val isInternetAvailable: Boolean = false,
    val downloadSpeedKbps: Float = 0f,
    val uploadSpeedKbps: Float = 0f,
    val totalRxBytes: Long = 0L,
    val totalTxBytes: Long = 0L
)

data class SensorItem(
    val id: Int,
    val name: String,
    val vendor: String,
    val typeString: String,
    val power: Float,
    val sensorType: Int,
    val resolution: Float = 0f,
    val maxRange: Float = 0f,
    val minDelayUs: Int = 0,
    val isWakeUp: Boolean = false,
    val reportingMode: String = "Continuous"
)

data class DisplayInfo(
    val resolution: String,
    val refreshRate: Float,
    val dpi: Int,
    val screenSizeInches: Double?
)

// --- Reader Class ---

class DeviceModules(private val context: Context) {

    private data class CachedLinkSnapshot(
        val interfaceName: String = "Unavailable",
        val ipAddress: String = "Unavailable",
        val dnsServers: List<String> = emptyList()
    )

    private val systemInfoProvider = SystemInfoProvider(context)
    private val connectivityManager: ConnectivityManager? by lazy {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    }
    private val wifiManager: WifiManager? by lazy {
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    }
    private val telephonyManager: TelephonyManager? by lazy {
        context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
    }

    @Volatile
    private var cachedCaps: NetworkCapabilities? = null

    @Volatile
    private var cachedLink: CachedLinkSnapshot = CachedLinkSnapshot()

    @Volatile
    private var cachedCarrierName: String? = null

    @Volatile
    private var callbackRegistered: Boolean = false

    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    private fun getKernelVersion(): String {
        return try {
            val osVersion = System.getProperty("os.version") ?: ""
            if (osVersion.isNotEmpty()) {
                osVersion
            } else {
                val procVersion = File("/proc/version")
                if (procVersion.exists() && procVersion.canRead()) {
                    val line = procVersion.readLines().firstOrNull() ?: ""
                    if (line.isNotEmpty()) {
                        val parts = line.split("\\s+".toRegex())
                        if (parts.size > 2) "${parts[0]} ${parts[1]} ${parts[2]}" else line
                    } else "Unavailable"
                } else "Unavailable"
            }
        } catch (_: Exception) {
            "Unavailable"
        }
    }

    fun getDeviceSummary(): DeviceSummary {
        val cr = context.contentResolver
        var devName = try { Settings.Global.getString(cr, "device_name") } catch (_: Throwable) { null }
        if (devName.isNullOrEmpty()) {
            devName = try { Settings.Secure.getString(cr, "bluetooth_name") } catch (_: Throwable) { null }
        }
        if (devName.isNullOrEmpty()) {
            devName = "${Build.MANUFACTURER.capitalizeLocale()} ${Build.MODEL}"
        }

        val uptimeMs = SystemClock.elapsedRealtime()
        val uptimeStr = formatDurationMs(uptimeMs)
        val securityPatch = Build.VERSION.SECURITY_PATCH?.takeIf { it.isNotBlank() } ?: "Unavailable"

        return DeviceSummary(
            deviceName = devName,
            androidVersion = "Android ${Build.VERSION.RELEASE}",
            securityPatch = securityPatch,
            manufacturer = Build.MANUFACTURER.capitalizeLocale(),
            modelNumber = Build.MODEL,
            uptime = uptimeStr,
            sdkLevel = Build.VERSION.SDK_INT,
            kernelVersion = getKernelVersion()
        )
    }

    fun getOsDetails(): OsDetails {
        val sdk = Build.VERSION.SDK_INT
        val codeName = when (sdk) {
            36 -> "Baklava"
            35 -> "Vanilla Ice Cream"
            34 -> "Upside Down Cake"
            33 -> "Tiramisu"
            32 -> "Snow Cone v2"
            31 -> "Snow Cone"
            30 -> "Red Velvet Cake"
            29 -> "Quince Tart"
            else -> "Android $sdk"
        }

        val radioVer = try { Build.getRadioVersion()?.takeIf { it.isNotBlank() } ?: "Unavailable" } catch (_: Exception) { "Unavailable" }
        val vmName = System.getProperty("java.vm.name") ?: "ART"
        val vmVer = System.getProperty("java.vm.version") ?: ""
        val arch = System.getProperty("os.arch") ?: "Unavailable"
        val securityPatch = Build.VERSION.SECURITY_PATCH?.takeIf { it.isNotBlank() } ?: "Unavailable"
        val loc = "${Locale.getDefault().displayName} (${Locale.getDefault().country})"
        val tz = java.util.TimeZone.getDefault().id

        return OsDetails(
            androidVersion = "Android ${Build.VERSION.RELEASE}",
            codeName = codeName,
            sdkInt = sdk,
            buildId = Build.DISPLAY.ifEmpty { Build.ID },
            securityPatch = securityPatch,
            buildTags = Build.TAGS ?: "Unavailable",
            fingerprint = Build.FINGERPRINT,
            bootloader = Build.BOOTLOADER.ifEmpty { "Unavailable" },
            radioVersion = radioVer,
            kernelVersion = getKernelVersion(),
            javaVmVersion = "$vmName $vmVer".trim(),
            osArch = arch,
            brand = Build.BRAND.capitalizeLocale(),
            productBoard = "${Build.PRODUCT} (${Build.BOARD})",
            buildType = Build.TYPE.uppercase(Locale.getDefault()),
            localeTimezone = "$loc · $tz"
        )
    }

    fun getCpuInfo(): CpuInfo {
        val cpuSnapshot = systemInfoProvider.getCpuDetails()

        var cpuTempC: Float? = null
        val tempPaths = listOf(
            "/sys/class/thermal/thermal_zone0/temp",
            "/sys/class/thermal/thermal_zone1/temp",
            "/sys/devices/virtual/thermal/thermal_zone0/temp",
            "/sys/devices/system/cpu/cpu0/cpufreq/cpu_temp"
        )
        for (path in tempPaths) {
            val fileVal = readSystemFile(path) ?: continue
            val rawTemp = fileVal.trim().toFloatOrNull() ?: continue
            val finalTemp = if (rawTemp > 1000f) rawTemp / 1000f else rawTemp
            if (finalTemp in 5f..115f) {
                cpuTempC = finalTemp
                break
            }
        }
        val tempDisplay = cpuTempC?.let {
            String.format(Locale.getDefault(), "%.1f °C", it)
        } ?: "Restricted by OS"

        return CpuInfo(
            model = cpuSnapshot.model.capitalizeLocale(),
            architecture = cpuSnapshot.architecture,
            coreCount = cpuSnapshot.coreCount,
            coreFrequencies = cpuSnapshot.coreFrequencies,
            currentLoad = cpuSnapshot.currentLoad,
            temperatureCelsius = cpuTempC,
            temperatureDisplay = tempDisplay,
            socManufacturer = cpuSnapshot.socManufacturer,
            supportedAbis = cpuSnapshot.supportedAbis,
            is64Bit = cpuSnapshot.is64Bit,
            onlineCoreCount = cpuSnapshot.onlineCoreCount,
            governor = cpuSnapshot.governor,
            minFrequencyMhz = cpuSnapshot.minFreqMhz,
            maxFrequencyMhz = cpuSnapshot.maxFreqMhz,
            thermalStatus = cpuSnapshot.thermalStatus,
            processCpuTimeMs = cpuSnapshot.processCpuTimeMs,
            clockTicksHz = cpuSnapshot.clockTicksHz
        )
    }

    private fun readSystemFile(path: String): String? {
        return try {
            val file = File(path)
            if (file.exists() && file.canRead()) file.readText().trim() else null
        } catch (_: Exception) {
            null
        }
    }

    fun getRamInfo(): RamInfo {
        val ramSnapshot = systemInfoProvider.getRamDetails()
        return RamInfo(
            totalBytes = ramSnapshot.totalBytes,
            usedBytes = ramSnapshot.usedBytes,
            freeBytes = ramSnapshot.availableBytes,
            isLowMemory = ramSnapshot.isLowMemory,
            thresholdBytes = ramSnapshot.thresholdBytes,
            memoryClassMb = ramSnapshot.memoryClassMb,
            largeMemoryClassMb = ramSnapshot.largeMemoryClassMb,
            isLowRamDevice = ramSnapshot.isLowRamDevice,
            appHeapUsedBytes = ramSnapshot.appHeapUsedBytes,
            appHeapMaxBytes = ramSnapshot.appHeapMaxBytes,
            nativeHeapAllocatedBytes = ramSnapshot.nativeHeapAllocatedBytes,
            swapTotalBytes = ramSnapshot.swapTotalBytes,
            swapFreeBytes = ramSnapshot.swapFreeBytes,
            cachedKernelBytes = ramSnapshot.cachedKernelBytes
        )
    }

    private val cachedDesignCapacityMah: Double? by lazy {
        try {
            val powerProfileClass = Class.forName("com.android.internal.os.PowerProfile")
            val powerProfile = powerProfileClass.getConstructor(Context::class.java).newInstance(context)
            val cap = powerProfileClass.getMethod("getAveragePower", String::class.java)
                .invoke(powerProfile, "battery.capacity") as? Double
            cap?.takeIf { it > 100.0 && it < 30000.0 }
        } catch (_: Throwable) {
            null
        }
    }

    fun getBatteryInfo(): BatteryInfo {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val voltageMvRaw = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        val rawTemp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE
        val statusExtra = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN) ?: BatteryManager.BATTERY_STATUS_UNKNOWN
        val healthExtra = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN) ?: BatteryManager.BATTERY_HEALTH_UNKNOWN
        val pluggedExtra = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.takeIf { it.isNotBlank() } ?: "Unavailable"

        val cycleCount: Int? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            intent?.getIntExtra(BatteryManager.EXTRA_CYCLE_COUNT, -1)?.takeIf { it >= 0 }
        } else {
            null
        }

        val percentage = if (level >= 0 && scale > 0) ((level * 100) / scale).coerceIn(0, 100) else null
        val voltageMv = voltageMvRaw.takeIf { it > 0 }
        val voltageV = voltageMv?.let { it / 1000f }
        val tempC = if (rawTemp != Int.MIN_VALUE && rawTemp > -200 && rawTemp < 1500) rawTemp / 10f else null
        val tempF = tempC?.let { (it * 9f / 5f) + 32f }

        val isPluggedIn = pluggedExtra != 0
        val chargingStatus = when (statusExtra) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
            else -> "Unknown"
        }

        val healthStatus = when (healthExtra) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Failure"
            else -> "Unavailable"
        }

        val powerSource = when (pluggedExtra) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Adapter"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB Port"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            4 -> "Dock"
            else -> "Battery"
        }

        val plugTypeDetail = when (pluggedExtra) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Power Connected"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB Power Connected"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless Charger Connected"
            4 -> "Dock Power Connected"
            else -> "Unplugged (On Battery)"
        }

        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        var currentNowMa: Int? = null
        var currentAvgMa: Int? = null
        var chargeCounterMah: Double? = null
        var energyCounterMwh: Double? = null

        if (bm != null) {
            val rawNowUa = try { bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) } catch (_: Throwable) { Int.MIN_VALUE }
            if (rawNowUa != Int.MIN_VALUE && rawNowUa != 0) {
                currentNowMa = rawNowUa / 1000
            }

            val rawAvgUa = try { bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE) } catch (_: Throwable) { Int.MIN_VALUE }
            if (rawAvgUa != Int.MIN_VALUE && rawAvgUa != 0) {
                currentAvgMa = rawAvgUa / 1000
            }

            val rawChargeUah = try { bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER) } catch (_: Throwable) { Int.MIN_VALUE }
            if (rawChargeUah != Int.MIN_VALUE && rawChargeUah > 0) {
                chargeCounterMah = rawChargeUah / 1000.0
            }

            val rawEnergyNwh = try { bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_ENERGY_COUNTER) } catch (_: Throwable) { Long.MIN_VALUE }
            if (rawEnergyNwh != Long.MIN_VALUE && rawEnergyNwh > 0L) {
                energyCounterMwh = rawEnergyNwh / 1_000_000.0
            }
        }

        val isActivelyCharging = isPluggedIn && chargingStatus == "Charging"
        val absCurrentMa = currentNowMa?.let { abs(it) }

        val incomingMa = if (isActivelyCharging && absCurrentMa != null) absCurrentMa else if (isActivelyCharging) null else 0
        val outgoingMa = if (!isPluggedIn && absCurrentMa != null) absCurrentMa else if (!isPluggedIn) null else 0

        val wattageW = if (absCurrentMa != null && voltageV != null) (absCurrentMa / 1000f) * voltageV else null
        val incomingW = if (isActivelyCharging) wattageW else if (isPluggedIn && chargingStatus == "Full") 0f else null
        val outgoingW = if (!isPluggedIn) wattageW else null

        val designCap = cachedDesignCapacityMah
        val chargePctPerHour = if (isActivelyCharging && absCurrentMa != null && designCap != null && designCap > 0.0) {
            ((absCurrentMa.toFloat() / designCap.toFloat()) * 100f)
        } else null
        val drainPctPerHour = if (!isPluggedIn && absCurrentMa != null && designCap != null && designCap > 0.0) {
            ((absCurrentMa.toFloat() / designCap.toFloat()) * 100f)
        } else null

        // --- Honest Battery Wear & Tear Telemetry ---
        val kernelCycleCount = cycleCount ?: listOf(
            "/sys/class/power_supply/battery/cycle_count",
            "/sys/class/power_supply/bms/cycle_count"
        ).firstNotNullOfOrNull { path ->
            readSystemFile(path)?.toIntOrNull()?.takeIf { it in 0..10_000 }
        }

        val kernelChargeFullMah = listOf(
            "/sys/class/power_supply/battery/charge_full",
            "/sys/class/power_supply/bms/charge_full"
        ).firstNotNullOfOrNull { path ->
            readCapacityMahFromSysfs(path)
        }

        val kernelDesignMah = listOf(
            "/sys/class/power_supply/battery/charge_full_design",
            "/sys/class/power_supply/bms/charge_full_design"
        ).firstNotNullOfOrNull { path ->
            readCapacityMahFromSysfs(path)
        }

        val effectiveDesignMah = kernelDesignMah ?: designCap

        val fullChargeMah: Double?
        val wearSource: String
        val wearNote: String?
        if (kernelChargeFullMah != null && effectiveDesignMah != null && effectiveDesignMah > 0.0) {
            fullChargeMah = kernelChargeFullMah
            wearSource = "Measured · kernel charge_full"
            wearNote = null
        } else if (chargeCounterMah != null && percentage != null && percentage >= 10 && effectiveDesignMah != null && effectiveDesignMah > 0.0) {
            val projectedFull = chargeCounterMah / (percentage / 100.0)
            if (projectedFull in 300.0..30_000.0) {
                fullChargeMah = projectedFull
                wearSource = "Calculated · CHARGE_COUNTER ÷ %"
                wearNote = when {
                    percentage < 25 -> "Estimate is noisier below 25% charge; re-check after a full charge for better accuracy."
                    (projectedFull / effectiveDesignMah) < 0.6 -> "Reading is under 60% of design capacity — may indicate heavy wear or dual-cell battery reporting."
                    isPluggedIn -> "Estimated while plugged in; check while discharging after a full charge for steadier results."
                    else -> "Estimated from current OS charge counter divided by battery percentage vs reported design capacity."
                }
            } else {
                fullChargeMah = null
                wearSource = "Unavailable"
                wearNote = "OS reported an out-of-range charge counter value for wear estimation."
            }
        } else {
            fullChargeMah = null
            wearSource = "Unavailable"
            wearNote = "Your device restricts kernel charge_full nodes and does not expose enough BatteryManager data to estimate wear."
        }

        val estHealthPct: Float? = if (fullChargeMah != null && effectiveDesignMah != null && effectiveDesignMah > 0.0) {
            ((fullChargeMah / effectiveDesignMah) * 100.0).toFloat().coerceIn(0f, 120f)
        } else null

        val wearPct: Float? = estHealthPct?.let { (100f - it).coerceIn(0f, 100f) }

        val wearRating = when {
            estHealthPct == null -> "Unavailable"
            estHealthPct < 60f && wearSource.startsWith("Calculated") -> "Check (Dual-Cell?)"
            estHealthPct >= 92f -> "Minimal Wear"
            estHealthPct >= 84f -> "Mild Wear"
            estHealthPct >= 75f -> "Moderate Wear"
            estHealthPct >= 60f -> "Heavy Wear"
            else -> "Degraded"
        }

        val speedLabel = when {
            chargingStatus == "Full" -> "Full"
            isActivelyCharging && incomingW != null -> String.format(Locale.getDefault(), "Charging (%.1f W)", incomingW)
            isActivelyCharging -> "Charging"
            chargingStatus == "Not Charging" -> "Not Charging"
            else -> "Discharging"
        }

        return BatteryInfo(
            percentage = percentage,
            voltageVolts = voltageV,
            voltageMillivolts = voltageMv,
            temperatureCelsius = tempC,
            temperatureFahrenheit = tempF,
            chargingStatus = chargingStatus,
            isPluggedIn = isPluggedIn,
            plugTypeDetail = plugTypeDetail,
            powerSource = powerSource,
            healthStatus = healthStatus,
            technology = tech,
            designCapacityMah = effectiveDesignMah,
            chargeCounterMah = chargeCounterMah,
            currentAmperageMa = currentNowMa,
            averageAmperageMa = currentAvgMa,
            wattageWatts = wattageW,
            energyCounterMwh = energyCounterMwh,
            cycleCount = kernelCycleCount,
            incomingCurrentMa = incomingMa,
            outgoingCurrentMa = outgoingMa,
            incomingWatts = incomingW,
            outgoingWatts = outgoingW,
            chargePercentPerHour = chargePctPerHour,
            drainPercentPerHour = drainPctPerHour,
            chargingSpeedLabel = speedLabel,
            fullChargeCapacityMah = fullChargeMah,
            estimatedHealthPercent = estHealthPct,
            wearPercent = wearPct,
            wearSource = wearSource,
            wearRating = wearRating,
            wearNote = wearNote
        )
    }

    private fun readCapacityMahFromSysfs(path: String): Double? {
        val raw = readSystemFile(path)?.toDoubleOrNull() ?: return null
        val mah = if (raw > 20_000.0) raw / 1000.0 else raw
        return mah.takeIf { it in 300.0..30_000.0 }
    }

    fun getPhoneThermalZones(batInfoOverride: BatteryInfo? = null): PhoneThermalZones {
        val batInfo = batInfoOverride ?: getBatteryInfo()
        val zones = mutableListOf<ThermalZoneEntry>()
        var cpuTempC: Float? = null

        for (i in 0..12) {
            val tempRaw = readSystemFile("/sys/class/thermal/thermal_zone$i/temp") ?: continue
            val rawFloat = tempRaw.toFloatOrNull() ?: continue
            val c = if (rawFloat > 1000f) rawFloat / 1000f else rawFloat
            if (c in 5f..115f) {
                val typeName = readSystemFile("/sys/class/thermal/thermal_zone$i/type")?.takeIf { it.isNotBlank() } ?: "Zone $i"
                zones.add(ThermalZoneEntry(typeName, c))
                if (cpuTempC == null && (typeName.contains("cpu", ignoreCase = true) || typeName.contains("soc", ignoreCase = true) || i == 0)) {
                    cpuTempC = c
                }
            }
        }

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val osThermalState = try {
            if (pm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                when (pm.currentThermalStatus) {
                    PowerManager.THERMAL_STATUS_NONE -> "Nominal"
                    PowerManager.THERMAL_STATUS_LIGHT -> "Light Throttling"
                    PowerManager.THERMAL_STATUS_MODERATE -> "Moderate Throttling"
                    PowerManager.THERMAL_STATUS_SEVERE -> "Severe Throttling"
                    PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
                    PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
                    PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
                    else -> "Unknown"
                }
            } else {
                "Unavailable"
            }
        } catch (_: Throwable) {
            "Unavailable"
        }

        return PhoneThermalZones(
            batteryTempC = batInfo.temperatureCelsius,
            cpuTempC = cpuTempC,
            osThermalState = osThermalState,
            readableZones = zones
        )
    }

    fun getStorageInfo(): StorageInfo {
        val snapshot = systemInfoProvider.getStorageDetails()
        return StorageInfo(
            totalBytes = snapshot.internalTotalBytes,
            usedBytes = snapshot.internalUsedBytes,
            freeBytes = snapshot.internalFreeBytes,
            hardwareTotalBytes = snapshot.hardwareTotalBytes,
            hardwareFreeBytes = snapshot.hardwareFreeBytes,
            systemTotalBytes = snapshot.systemTotalBytes,
            systemFreeBytes = snapshot.systemFreeBytes,
            blockSizeBytes = snapshot.blockSizeBytes,
            totalBlocks = snapshot.totalBlocks,
            availableBlocks = snapshot.availableBlocks,
            externalStorageState = snapshot.externalStorageState,
            volumes = snapshot.volumes
        )
    }

    private var lastRxBytes = -1L
    private var lastTxBytes = -1L
    private var lastStatsTime = -1L
    @Volatile
    private var trafficStatsAvailable = true
    private var lastRssiForBars = Int.MIN_VALUE
    private var cachedBarsForRssi = 0

    private fun ensureNetworkCallbackRegistered() {
        if (callbackRegistered) return
        val cm = connectivityManager ?: return
        synchronized(this) {
            if (callbackRegistered) return
            try {
                val activeNet = cm.activeNetwork
                if (activeNet != null) {
                    cachedCaps = cm.getNetworkCapabilities(activeNet)
                    cachedLink = parseLinkProperties(cm.getLinkProperties(activeNet))
                }
                val callback = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        // Capabilities and link callbacks immediately follow on modern Android.
                    }

                    override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                        cachedCaps = networkCapabilities
                    }

                    override fun onLinkPropertiesChanged(network: Network, linkProperties: LinkProperties) {
                        cachedLink = parseLinkProperties(linkProperties)
                    }

                    override fun onLost(network: Network) {
                        cachedCaps = null
                        cachedLink = CachedLinkSnapshot()
                    }
                }
                cm.registerDefaultNetworkCallback(callback)
                networkCallback = callback
                callbackRegistered = true
            } catch (_: Throwable) {
            }
        }
    }

    private fun parseLinkProperties(linkProps: LinkProperties?): CachedLinkSnapshot {
        if (linkProps == null) return CachedLinkSnapshot()
        val ifaceName = linkProps.interfaceName ?: "Unavailable"
        val dnsServers = linkProps.dnsServers.mapNotNull { formatInetAddressNumeric(it) }.distinct()
        val linkAddrs = linkProps.linkAddresses
        val ipv4 = linkAddrs
            .map { it.address }
            .firstOrNull { !it.isLoopbackAddress && it is Inet4Address }
        val fallbackAddr = linkAddrs
            .map { it.address }
            .firstOrNull { !it.isLoopbackAddress }
        val ipAddr = ipv4?.let { formatInetAddressNumeric(it) }
            ?: fallbackAddr?.let { formatInetAddressNumeric(it) }
            ?: "Unavailable"
        return CachedLinkSnapshot(
            interfaceName = ifaceName,
            ipAddress = ipAddr,
            dnsServers = dnsServers
        )
    }

    private fun formatInetAddressNumeric(address: java.net.InetAddress): String? {
        return try {
            val bytes = address.address ?: return null
            when (address) {
                is Inet4Address -> if (bytes.size == 4) {
                    "${bytes[0].toInt() and 0xFF}.${bytes[1].toInt() and 0xFF}.${bytes[2].toInt() and 0xFF}.${bytes[3].toInt() and 0xFF}"
                } else null
                is Inet6Address -> if (bytes.size == 16) {
                    val groups = (0 until 8).map { i ->
                        val hi = (bytes[i * 2].toInt() and 0xFF) shl 8
                        val lo = bytes[i * 2 + 1].toInt() and 0xFF
                        Integer.toHexString(hi or lo)
                    }
                    groups.joinToString(":")
                } else null
                else -> null
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun release() {
        val cm = connectivityManager
        val cb = networkCallback
        if (cm != null && cb != null) {
            try {
                cm.unregisterNetworkCallback(cb)
            } catch (_: Throwable) {
            }
        }
        networkCallback = null
        callbackRegistered = false
    }

    fun getNetworkInfo(forceRefresh: Boolean = false): NetworkInfo {
        ensureNetworkCallbackRegistered()
        val cm = connectivityManager
        val wm = wifiManager
        val tm = telephonyManager

        if (forceRefresh && cm != null) {
            try {
                val activeNet = cm.activeNetwork
                cachedCaps = if (activeNet != null) cm.getNetworkCapabilities(activeNet) else null
                cachedLink = parseLinkProperties(if (activeNet != null) cm.getLinkProperties(activeNet) else null)
                cachedCarrierName = null
                trafficStatsAvailable = true
            } catch (_: Throwable) {
            }
        }

        var wifiStatus = "Disconnected"
        var mobileDataStatus = "Disconnected"
        var netType = "Offline"
        var signalStr = "Unavailable"

        var wifiSsid = "Unavailable"
        var wifiBssid = "Unavailable"
        var wifiRssi: Int? = null
        var wifiPct: Int? = null
        var wifiBars: Int? = null
        var wifiSpeed: Int? = null
        var wifiFreqGhz = "Unavailable"
        var isWifiConnected = false
        var isCellularConnected = false
        var isVpnActive = false
        var isValidated = false
        val carrierName = cachedCarrierName ?: (try {
            tm?.networkOperatorName?.takeIf { it.isNotBlank() } ?: "Unavailable"
        } catch (_: Exception) {
            "Unavailable"
        }).also { cachedCarrierName = it }
        var isInternet = false

        val caps = cachedCaps
        val linkSnapshot = cachedLink

        if (caps != null) {
            isInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            isVpnActive = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)

            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                isWifiConnected = true
                wifiStatus = "Connected"
                netType = "Wi-Fi"

                val info: WifiInfo? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    caps.transportInfo as? WifiInfo
                } else {
                    @Suppress("DEPRECATION")
                    try { wm?.connectionInfo } catch (_: Throwable) { null }
                }
                if (info != null) {
                    val rawSsid = info.ssid?.trim('"')
                    wifiSsid = if (!rawSsid.isNullOrBlank() && rawSsid != "<unknown ssid>" && rawSsid != "0x") {
                        rawSsid
                    } else {
                        "Hidden / Permission Restricted"
                    }

                    wifiBssid = info.bssid?.takeIf { it.isNotBlank() && it != "02:00:00:00:00:00" }
                        ?: "Restricted by OS"

                    val rssi = info.rssi
                    if (rssi in -120..-1) {
                        wifiRssi = rssi
                        val bars = if (rssi == lastRssiForBars) {
                            cachedBarsForRssi
                        } else {
                            val computed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && wm != null) {
                                try { wm.calculateSignalLevel(rssi) } catch (_: Throwable) { ((rssi + 100) / 11).coerceIn(0, 4) }
                            } else {
                                ((rssi + 100) / 11).coerceIn(0, 4)
                            }
                            lastRssiForBars = rssi
                            cachedBarsForRssi = computed
                            computed
                        }
                        wifiBars = bars
                        wifiPct = ((rssi + 100) * 2).coerceIn(0, 100)
                        signalStr = "$rssi dBm"
                    }

                    if (info.linkSpeed > 0) {
                        wifiSpeed = info.linkSpeed
                    }
                    val freq = info.frequency
                    if (freq > 0) {
                        wifiFreqGhz = when {
                            freq >= 5925 -> String.format(Locale.getDefault(), "%.2f GHz (6 GHz)", freq / 1000f)
                            freq >= 4900 -> String.format(Locale.getDefault(), "%.2f GHz (5 GHz)", freq / 1000f)
                            else -> String.format(Locale.getDefault(), "%.2f GHz (2.4 GHz)", freq / 1000f)
                        }
                    }
                }
            } else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                isCellularConnected = true
                mobileDataStatus = "Connected"
                netType = getCellularTypeString(tm)
                signalStr = if (carrierName != "Unavailable") "$netType ($carrierName)" else netType
            } else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
                netType = "Ethernet"
                signalStr = "Wired"
            }
        }

        val currentTime = SystemClock.elapsedRealtime()
        var currentRx = 0L
        var currentTx = 0L
        var dlSpeed = 0f
        var ulSpeed = 0f

        if (trafficStatsAvailable) {
            try {
                val rawRx = TrafficStats.getTotalRxBytes()
                val rawTx = TrafficStats.getTotalTxBytes()
                if (rawRx == TrafficStats.UNSUPPORTED.toLong() || rawTx == TrafficStats.UNSUPPORTED.toLong()) {
                    trafficStatsAvailable = false
                } else {
                    currentRx = rawRx.coerceAtLeast(0L)
                    currentTx = rawTx.coerceAtLeast(0L)
                    if (lastRxBytes >= 0 && lastTxBytes >= 0 && lastStatsTime > 0) {
                        val timeDiffSec = (currentTime - lastStatsTime) / 1000f
                        if (timeDiffSec > 0.3f) {
                            val rxDiff = (currentRx - lastRxBytes).coerceAtLeast(0)
                            val txDiff = (currentTx - lastTxBytes).coerceAtLeast(0)
                            dlSpeed = (rxDiff / timeDiffSec) / 1024f
                            ulSpeed = (txDiff / timeDiffSec) / 1024f
                        }
                    }
                    lastRxBytes = currentRx
                    lastTxBytes = currentTx
                    lastStatsTime = currentTime
                }
            } catch (_: Throwable) {
                trafficStatsAvailable = false
            }
        }

        return NetworkInfo(
            wifiStatus = wifiStatus,
            mobileDataStatus = mobileDataStatus,
            ipAddress = linkSnapshot.ipAddress,
            dnsServers = linkSnapshot.dnsServers,
            interfaceName = linkSnapshot.interfaceName,
            signalStrength = signalStr,
            networkType = netType,
            wifiSsid = wifiSsid,
            wifiBssid = wifiBssid,
            wifiRssiDbm = wifiRssi,
            wifiSignalPercent = wifiPct,
            wifiSignalBars = wifiBars,
            wifiLinkSpeedMbps = wifiSpeed,
            wifiFrequencyGhz = wifiFreqGhz,
            isWifiConnected = isWifiConnected,
            isCellularConnected = isCellularConnected,
            isVpnActive = isVpnActive,
            isValidated = isValidated,
            cellularCarrier = carrierName,
            isInternetAvailable = isInternet,
            downloadSpeedKbps = dlSpeed,
            uploadSpeedKbps = ulSpeed,
            totalRxBytes = currentRx,
            totalTxBytes = currentTx
        )
    }

    @android.annotation.SuppressLint("MissingPermission")
    private fun getCellularTypeString(tm: TelephonyManager?): String {
        if (tm == null) return "Cellular"
        return try {
            @Suppress("DEPRECATION")
            when (tm.dataNetworkType) {
                TelephonyManager.NETWORK_TYPE_GPRS,
                TelephonyManager.NETWORK_TYPE_EDGE,
                TelephonyManager.NETWORK_TYPE_CDMA,
                TelephonyManager.NETWORK_TYPE_1xRTT,
                TelephonyManager.NETWORK_TYPE_IDEN -> "2G"
                TelephonyManager.NETWORK_TYPE_UMTS,
                TelephonyManager.NETWORK_TYPE_EVDO_0,
                TelephonyManager.NETWORK_TYPE_EVDO_A,
                TelephonyManager.NETWORK_TYPE_HSDPA,
                TelephonyManager.NETWORK_TYPE_HSUPA,
                TelephonyManager.NETWORK_TYPE_HSPA,
                TelephonyManager.NETWORK_TYPE_EVDO_B,
                TelephonyManager.NETWORK_TYPE_EHRPD,
                TelephonyManager.NETWORK_TYPE_HSPAP -> "3G"
                TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
                TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
                else -> "Cellular"
            }
        } catch (_: Exception) {
            "Cellular"
        }
    }

    fun getSensorList(): List<SensorItem> {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return emptyList()
        val allSensors = sm.getSensorList(Sensor.TYPE_ALL)

        return allSensors.mapIndexed { index, s ->
            val mode = when (s.reportingMode) {
                Sensor.REPORTING_MODE_CONTINUOUS -> "Continuous"
                Sensor.REPORTING_MODE_ON_CHANGE -> "On-Change"
                Sensor.REPORTING_MODE_ONE_SHOT -> "One-Shot"
                Sensor.REPORTING_MODE_SPECIAL_TRIGGER -> "Special"
                else -> "Standard"
            }
            SensorItem(
                id = index,
                name = s.name,
                vendor = s.vendor ?: "Unknown",
                typeString = getFriendlySensorType(s.type),
                power = s.power,
                sensorType = s.type,
                resolution = s.resolution,
                maxRange = s.maximumRange,
                minDelayUs = s.minDelay,
                isWakeUp = s.isWakeUpSensor,
                reportingMode = mode
            )
        }
    }

    private fun getFriendlySensorType(type: Int): String {
        return when (type) {
            Sensor.TYPE_ACCELEROMETER -> "Accelerometer"
            Sensor.TYPE_GYROSCOPE -> "Gyroscope"
            Sensor.TYPE_MAGNETIC_FIELD -> "Magnetometer"
            Sensor.TYPE_LIGHT -> "Ambient Light"
            Sensor.TYPE_PROXIMITY -> "Proximity"
            Sensor.TYPE_PRESSURE -> "Barometer"
            Sensor.TYPE_AMBIENT_TEMPERATURE -> "Ambient Temp"
            Sensor.TYPE_GRAVITY -> "Gravity"
            Sensor.TYPE_LINEAR_ACCELERATION -> "Linear Acceleration"
            Sensor.TYPE_HEART_RATE -> "Heart Rate"
            Sensor.TYPE_RELATIVE_HUMIDITY -> "Humidity"
            Sensor.TYPE_ROTATION_VECTOR -> "Rotation Vector"
            Sensor.TYPE_STEP_COUNTER -> "Step Counter"
            Sensor.TYPE_STEP_DETECTOR -> "Step Detector"
            Sensor.TYPE_GAME_ROTATION_VECTOR -> "Game Rotation Vector"
            Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> "Geomagnetic Rotation"
            Sensor.TYPE_SIGNIFICANT_MOTION -> "Significant Motion"
            else -> "Sensor Type #$type"
        }
    }

    fun getDisplayInfo(): DisplayInfo {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? android.hardware.display.DisplayManager
        val display = try {
            displayManager?.getDisplay(android.view.Display.DEFAULT_DISPLAY)
        } catch (_: Throwable) {
            @Suppress("DEPRECATION")
            try { windowManager?.defaultDisplay } catch (_: Throwable) { null }
        }

        val metrics = DisplayMetrics()
        try {
            @Suppress("DEPRECATION")
            display?.getRealMetrics(metrics)
        } catch (_: Throwable) {
        }

        val wPix = metrics.widthPixels
        val hPix = metrics.heightPixels
        val dpi = metrics.densityDpi
        val refreshRate = display?.refreshRate ?: 60f

        val diag = if (wPix > 0 && hPix > 0 && metrics.xdpi > 0f && metrics.ydpi > 0f) {
            val xi = wPix.toDouble() / metrics.xdpi
            val yi = hPix.toDouble() / metrics.ydpi
            val d = sqrt(xi * xi + yi * yi)
            if (!d.isNaN() && !d.isInfinite() && d in 2.0..20.0) d else null
        } else null

        return DisplayInfo(
            resolution = if (wPix > 0 && hPix > 0) "${wPix} × ${hPix}" else "Unavailable",
            refreshRate = refreshRate,
            dpi = dpi,
            screenSizeInches = diag
        )
    }

    fun getHardwareInfo(
        ramOverride: RamInfo? = null,
        batOverride: BatteryInfo? = null,
        dispOverride: DisplayInfo? = null
    ): HardwareInfo {
        val cpuModel = systemInfoProvider.getCpuModel()
        val ram = ramOverride ?: getRamInfo()
        val totalRamGb = String.format(Locale.getDefault(), "%.2f GB", ram.totalBytes / (1024f * 1024f * 1024f))
        val availRamGb = String.format(Locale.getDefault(), "%.2f GB", ram.freeBytes / (1024f * 1024f * 1024f))
        val bat = batOverride ?: getBatteryInfo()
        val disp = dispOverride ?: getDisplayInfo()

        return HardwareInfo(
            cpu = cpuModel,
            ram = "$totalRamGb ($availRamGb free)",
            battery = "${bat.percentage?.let { "$it%" } ?: "N/A"} (${bat.chargingStatus}, ${bat.healthStatus})",
            screenResolution = "${disp.resolution} (${disp.dpi} dpi)"
        )
    }
}

fun String.capitalizeLocale(): String {
    return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
}
