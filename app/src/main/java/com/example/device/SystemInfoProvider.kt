package com.example.device

import android.app.ActivityManager
import android.app.usage.StorageStatsManager
import android.content.Context
import android.os.Build
import android.os.Debug
import android.os.Environment
import android.os.PowerManager
import android.os.Process
import android.os.StatFs
import android.os.SystemClock
import android.os.storage.StorageManager
import android.system.Os
import android.system.OsConstants
import java.io.File
import java.util.Locale
import java.util.UUID

/**
 * Core data structure holding system metrics gathered via Build and ActivityManager.
 */
data class CoreSystemMetrics(
    val cpuModel: String,
    val totalRamBytes: Long,
    val totalRamFormatted: String,
    val availableRamBytes: Long,
    val availableRamFormatted: String,
    val osVersion: String,
    val sdkInt: Int,
    val deviceModel: String,
    val manufacturer: String,
    val abis: List<String>
)

data class StorageVolumeSnapshot(
    val description: String,
    val state: String,
    val isPrimary: Boolean,
    val isRemovable: Boolean,
    val isEmulated: Boolean,
    val path: String?,
    val uuid: String?,
    val totalBytes: Long,
    val freeBytes: Long
)

data class StorageSystemSnapshot(
    val internalTotalBytes: Long,
    val internalUsedBytes: Long,
    val internalFreeBytes: Long,
    val hardwareTotalBytes: Long,
    val hardwareFreeBytes: Long,
    val systemTotalBytes: Long,
    val systemFreeBytes: Long,
    val blockSizeBytes: Long,
    val totalBlocks: Long,
    val availableBlocks: Long,
    val externalStorageState: String,
    val volumes: List<StorageVolumeSnapshot>
)

data class RamSystemSnapshot(
    val totalBytes: Long,
    val availableBytes: Long,
    val usedBytes: Long,
    val isLowMemory: Boolean,
    val thresholdBytes: Long,
    val memoryClassMb: Int,
    val largeMemoryClassMb: Int,
    val isLowRamDevice: Boolean,
    val appHeapUsedBytes: Long,
    val appHeapMaxBytes: Long,
    val nativeHeapAllocatedBytes: Long,
    val swapTotalBytes: Long,
    val swapFreeBytes: Long,
    val cachedKernelBytes: Long
)

data class CpuSystemSnapshot(
    val model: String,
    val socManufacturer: String,
    val architecture: String,
    val supportedAbis: List<String>,
    val is64Bit: Boolean,
    val coreCount: Int,
    val onlineCoreCount: Int,
    val coreFrequencies: List<String>,
    val governor: String,
    val minFreqMhz: Long,
    val maxFreqMhz: Long,
    val currentLoad: Float,
    val thermalStatus: String,
    val processCpuTimeMs: Long,
    val clockTicksHz: Long
)

/**
 * SystemInfoProvider gathers CPU, RAM, Storage, and OS metrics using Android's
 * Build, ActivityManager, StorageManager, StorageStatsManager, StatFs, PowerManager,
 * Os, Process, Debug, and Runtime APIs.
 */
class SystemInfoProvider(private val context: Context) {

    private val activityManager: ActivityManager? by lazy {
        context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    }

    private val storageManager: StorageManager? by lazy {
        context.getSystemService(Context.STORAGE_SERVICE) as? StorageManager
    }

    private val storageStatsManager: StorageStatsManager? by lazy {
        context.getSystemService(Context.STORAGE_STATS_SERVICE) as? StorageStatsManager
    }

    private val powerManager: PowerManager? by lazy {
        context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    }

    // Track previous CPU time samples to compute real delta CPU load
    private var prevWallTimeMs: Long = 0L
    private var prevProcessCpuMs: Long = 0L
    private var prevTotalCpuTicks: Long = -1L
    private var prevIdleCpuTicks: Long = -1L

    /**
     * Retrieve ActivityManager.MemoryInfo for RAM details.
     */
    fun getMemoryInfo(): ActivityManager.MemoryInfo {
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memoryInfo)
        return memoryInfo
    }

    /**
     * Retrieve CPU model/SoC string from Build API (SOC_MODEL on API 31+) with fallback
     * to /proc/cpuinfo, Build.HARDWARE, or Build.BOARD.
     */
    fun getCpuModel(): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val soc = try { Build.SOC_MODEL } catch (_: Throwable) { null }
            if (!soc.isNullOrBlank() && !soc.equals("unknown", ignoreCase = true)) {
                return soc
            }
        }
        return getCpuModelFallback()
    }

    fun getSocManufacturer(): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mfg = try { Build.SOC_MANUFACTURER } catch (_: Throwable) { null }
            if (!mfg.isNullOrBlank() && !mfg.equals("unknown", ignoreCase = true)) {
                return mfg
            }
        }
        val hardware = Build.HARDWARE
        return when {
            hardware.contains("qcom", ignoreCase = true) || hardware.contains("qualcomm", ignoreCase = true) -> "Qualcomm"
            hardware.contains("exynos", ignoreCase = true) || hardware.contains("samsung", ignoreCase = true) -> "Samsung"
            hardware.contains("mt", ignoreCase = true) -> "MediaTek"
            hardware.contains("tensor", ignoreCase = true) || hardware.contains("gs", ignoreCase = true) -> "Google"
            hardware.contains("kirin", ignoreCase = true) -> "HiSilicon"
            else -> Build.MANUFACTURER.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
    }

    private fun getCpuModelFallback(): String {
        val procHardware = readProcCpuHardware()
        if (procHardware.isNotBlank()) return procHardware

        val hardware = Build.HARDWARE
        if (!hardware.isNullOrBlank() && !hardware.equals("unknown", ignoreCase = true)) return hardware

        val board = Build.BOARD
        if (!board.isNullOrBlank() && !board.equals("unknown", ignoreCase = true)) return board

        return "${Build.MANUFACTURER} ${Build.MODEL}"
    }

    private fun readProcCpuHardware(): String {
        return try {
            val file = File("/proc/cpuinfo")
            if (!file.exists() || !file.canRead()) return ""
            file.useLines { lines ->
                for (line in lines) {
                    if (line.startsWith("Hardware", ignoreCase = true) ||
                        line.startsWith("model name", ignoreCase = true) ||
                        line.startsWith("Processor", ignoreCase = true)
                    ) {
                        val value = line.substringAfter(":", "").trim()
                        if (value.isNotBlank()) return value
                    }
                }
            }
            ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun readSystemText(path: String): String? {
        return try {
            val file = File(path)
            if (file.exists() && file.canRead()) file.readText().trim() else null
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Get Total RAM in bytes using ActivityManager.
     */
    fun getTotalRam(): Long = getMemoryInfo().totalMem

    /**
     * Get Available RAM in bytes using ActivityManager.
     */
    fun getAvailableRam(): Long = getMemoryInfo().availMem

    /**
     * Get OS Version formatted string from Build.VERSION.
     */
    fun getOsVersion(): String {
        return "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
    }

    /**
     * Retrieves comprehensive CPU details using Build, Os, PowerManager, Runtime, and Process APIs.
     */
    fun getCpuDetails(): CpuSystemSnapshot {
        val model = getCpuModel()
        val socManufacturer = getSocManufacturer()
        val arch = System.getProperty("os.arch") ?: "Unknown"
        val supportedAbis = Build.SUPPORTED_ABIS?.toList().orEmpty()
        val is64Bit = (Build.SUPPORTED_64_BIT_ABIS?.isNotEmpty() == true) || Process.is64Bit()

        val configuredCores = try {
            Os.sysconf(OsConstants._SC_NPROCESSORS_CONF).toInt().coerceAtLeast(1)
        } catch (_: Throwable) {
            Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        }

        val onlineCores = try {
            Os.sysconf(OsConstants._SC_NPROCESSORS_ONLN).toInt().coerceAtLeast(1)
        } catch (_: Throwable) {
            Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        }

        val clockTicksHz = try {
            Os.sysconf(OsConstants._SC_CLK_TCK).coerceAtLeast(1L)
        } catch (_: Throwable) {
            100L
        }

        val freqs = mutableListOf<String>()
        var minFreqMhz = Long.MAX_VALUE
        var maxFreqMhz = 0L
        var governor = "N/A"

        for (i in 0 until configuredCores) {
            val curRaw = readSystemText("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_cur_freq")
            val minRaw = readSystemText("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_min_freq")
            val maxRaw = readSystemText("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq")
            if (governor == "N/A") {
                readSystemText("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_governor")
                    ?.takeIf { it.isNotBlank() }
                    ?.let { governor = it }
            }

            val minM = minRaw?.toLongOrNull()?.div(1000L) ?: 0L
            val maxM = maxRaw?.toLongOrNull()?.div(1000L) ?: 0L
            if (minM > 0 && minM < minFreqMhz) minFreqMhz = minM
            if (maxM > maxFreqMhz) maxFreqMhz = maxM

            val curM = curRaw?.toLongOrNull()?.div(1000L)
            when {
                curM != null && curM > 0 -> freqs.add("$curM MHz")
                curM == 0L -> freqs.add("Offline")
                maxM > 0 -> freqs.add("Max $maxM MHz")
                else -> freqs.add("Kernel Restricted")
            }
        }
        if (minFreqMhz == Long.MAX_VALUE) minFreqMhz = 0L

        val load = measureRealCpuLoad(configuredCores)
        val thermalStatus = getPowerThermalStatusString()
        val processCpuMs = try {
            Process.getElapsedCpuTime()
        } catch (_: Throwable) {
            0L
        }

        return CpuSystemSnapshot(
            model = model,
            socManufacturer = socManufacturer,
            architecture = arch,
            supportedAbis = supportedAbis,
            is64Bit = is64Bit,
            coreCount = configuredCores,
            onlineCoreCount = onlineCores,
            coreFrequencies = freqs,
            governor = governor,
            minFreqMhz = minFreqMhz,
            maxFreqMhz = maxFreqMhz,
            currentLoad = load,
            thermalStatus = thermalStatus,
            processCpuTimeMs = processCpuMs,
            clockTicksHz = clockTicksHz
        )
    }

    private fun measureRealCpuLoad(coreCount: Int): Float {
        // 1. Try /proc/stat for true system-wide CPU utilization when kernel allows
        try {
            val procStat = File("/proc/stat")
            if (procStat.exists() && procStat.canRead()) {
                val firstLine = procStat.useLines { lines -> lines.firstOrNull { it.startsWith("cpu ") } }
                if (firstLine != null) {
                    val tokens = firstLine.trim().split("\\s+".toRegex()).drop(1).mapNotNull { it.toLongOrNull() }
                    if (tokens.size >= 4) {
                        val idle = tokens[3] + (tokens.getOrNull(4) ?: 0L)
                        val total = tokens.sum()
                        if (prevTotalCpuTicks > 0 && total > prevTotalCpuTicks) {
                            val totalDiff = (total - prevTotalCpuTicks).toFloat()
                            val idleDiff = (idle - prevIdleCpuTicks).coerceAtLeast(0L).toFloat()
                            prevTotalCpuTicks = total
                            prevIdleCpuTicks = idle
                            return ((totalDiff - idleDiff) / totalDiff).coerceIn(0.01f, 1.0f)
                        }
                        prevTotalCpuTicks = total
                        prevIdleCpuTicks = idle
                        if (total > 0) {
                            return ((total - idle).toFloat() / total.toFloat()).coerceIn(0.01f, 1.0f)
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Fall through to Process CPU time API
        }

        // 2. Fallback: Use official Android Process.getElapsedCpuTime() vs SystemClock.elapsedRealtime()
        return try {
            val nowWall = SystemClock.elapsedRealtime()
            val nowCpu = Process.getElapsedCpuTime()
            val load = if (prevWallTimeMs > 0L && nowWall > prevWallTimeMs) {
                val wallDelta = (nowWall - prevWallTimeMs).toFloat()
                val cpuDelta = (nowCpu - prevProcessCpuMs).coerceAtLeast(0L).toFloat()
                (cpuDelta / (wallDelta * coreCount.coerceAtLeast(1))).coerceIn(0.02f, 1.0f)
            } else {
                0.12f
            }
            prevWallTimeMs = nowWall
            prevProcessCpuMs = nowCpu
            load
        } catch (_: Throwable) {
            0.12f
        }
    }

    private fun getPowerThermalStatusString(): String {
        val pm = powerManager ?: return "Unavailable"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                when (pm.currentThermalStatus) {
                    PowerManager.THERMAL_STATUS_NONE -> "Normal (None)"
                    PowerManager.THERMAL_STATUS_LIGHT -> "Light Throttling"
                    PowerManager.THERMAL_STATUS_MODERATE -> "Moderate Throttling"
                    PowerManager.THERMAL_STATUS_SEVERE -> "Severe Throttling"
                    PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
                    PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
                    PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
                    else -> "Normal"
                }
            } else {
                "Normal"
            }
        } catch (_: Throwable) {
            "Normal"
        }
    }

    /**
     * Retrieves comprehensive RAM metrics using ActivityManager, Runtime, Debug, and /proc/meminfo.
     */
    fun getRamDetails(): RamSystemSnapshot {
        val memInfo = getMemoryInfo()
        val total = memInfo.totalMem.coerceAtLeast(0L)
        val avail = memInfo.availMem.coerceAtLeast(0L)
        val used = (total - avail).coerceAtLeast(0L)

        val memoryClassMb = activityManager?.memoryClass ?: 0
        val largeMemoryClassMb = activityManager?.largeMemoryClass ?: 0
        val isLowRamDevice = activityManager?.isLowRamDevice ?: false

        val runtime = Runtime.getRuntime()
        val appHeapUsed = (runtime.totalMemory() - runtime.freeMemory()).coerceAtLeast(0L)
        val appHeapMax = runtime.maxMemory().coerceAtLeast(0L)
        val nativeHeapAlloc = try {
            Debug.getNativeHeapAllocatedSize().coerceAtLeast(0L)
        } catch (_: Throwable) {
            0L
        }

        val procMemMap = readProcMemInfoKb()
        val swapTotal = (procMemMap["SwapTotal"] ?: 0L) * 1024L
        val swapFree = (procMemMap["SwapFree"] ?: 0L) * 1024L
        val cachedKb = (procMemMap["Cached"] ?: 0L) + (procMemMap["Buffers"] ?: 0L)
        val cachedBytes = cachedKb * 1024L

        return RamSystemSnapshot(
            totalBytes = total,
            availableBytes = avail,
            usedBytes = used,
            isLowMemory = memInfo.lowMemory,
            thresholdBytes = memInfo.threshold.coerceAtLeast(0L),
            memoryClassMb = memoryClassMb,
            largeMemoryClassMb = largeMemoryClassMb,
            isLowRamDevice = isLowRamDevice,
            appHeapUsedBytes = appHeapUsed,
            appHeapMaxBytes = appHeapMax,
            nativeHeapAllocatedBytes = nativeHeapAlloc,
            swapTotalBytes = swapTotal,
            swapFreeBytes = swapFree,
            cachedKernelBytes = cachedBytes
        )
    }

    private fun readProcMemInfoKb(): Map<String, Long> {
        val map = mutableMapOf<String, Long>()
        try {
            val file = File("/proc/meminfo")
            if (file.exists() && file.canRead()) {
                file.useLines { lines ->
                    lines.forEach { line ->
                        val parts = line.split(":")
                        if (parts.size == 2) {
                            val key = parts[0].trim()
                            val kb = parts[1].trim().substringBefore(" ").toLongOrNull()
                            if (kb != null) {
                                map[key] = kb
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Ignore if restricted
        }
        return map
    }

    /**
     * Retrieves comprehensive storage details using StatFs, StorageManager, StorageStatsManager, and Environment.
     */
    fun getStorageDetails(): StorageSystemSnapshot {
        val dataDir = Environment.getDataDirectory()
        val dataStat = StatFs(dataDir.path)
        val blockSize = dataStat.blockSizeLong
        val totalBlocks = dataStat.blockCountLong
        val availableBlocks = dataStat.availableBlocksLong
        val internalTotal = totalBlocks * blockSize
        val internalFree = availableBlocks * blockSize
        val internalUsed = (internalTotal - internalFree).coerceAtLeast(0L)

        var systemTotal = 0L
        var systemFree = 0L
        try {
            val rootStat = StatFs(Environment.getRootDirectory().path)
            systemTotal = rootStat.totalBytes
            systemFree = rootStat.availableBytes
        } catch (_: Exception) {
            // Ignore if unavailable
        }

        var hardwareTotal = 0L
        var hardwareFree = 0L
        try {
            val stats = storageStatsManager
            if (stats != null) {
                hardwareTotal = stats.getTotalBytes(StorageManager.UUID_DEFAULT)
                hardwareFree = stats.getFreeBytes(StorageManager.UUID_DEFAULT)
            }
        } catch (_: Throwable) {
            // StorageStatsManager may throw in Robolectric or restricted contexts
        }

        val extState = try {
            Environment.getExternalStorageState()
        } catch (_: Throwable) {
            Environment.MEDIA_UNKNOWN
        }

        val volumeList = mutableListOf<StorageVolumeSnapshot>()
        try {
            val volumes = storageManager?.storageVolumes.orEmpty()
            for (vol in volumes) {
                val desc = try {
                    vol.getDescription(context) ?: "Storage Volume"
                } catch (_: Throwable) {
                    "Storage Volume"
                }
                val dirPath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    try {
                        vol.directory?.absolutePath
                    } catch (_: Throwable) {
                        null
                    }
                } else {
                    if (vol.isPrimary) Environment.getExternalStorageDirectory().absolutePath else null
                }

                var volTotal = 0L
                var volFree = 0L
                val volUuidStr = vol.uuid
                if (vol.isPrimary && hardwareTotal > 0L) {
                    volTotal = hardwareTotal
                    volFree = hardwareFree
                } else if (dirPath != null) {
                    try {
                        val s = StatFs(dirPath)
                        volTotal = s.totalBytes
                        volFree = s.availableBytes
                    } catch (_: Exception) {
                    }
                } else if (volUuidStr != null) {
                    try {
                        val parsedUuid = UUID.fromString(volUuidStr)
                        volTotal = storageStatsManager?.getTotalBytes(parsedUuid) ?: 0L
                        volFree = storageStatsManager?.getFreeBytes(parsedUuid) ?: 0L
                    } catch (_: Throwable) {
                    }
                }

                volumeList.add(
                    StorageVolumeSnapshot(
                        description = desc,
                        state = vol.state,
                        isPrimary = vol.isPrimary,
                        isRemovable = vol.isRemovable,
                        isEmulated = vol.isEmulated,
                        path = dirPath,
                        uuid = volUuidStr,
                        totalBytes = volTotal,
                        freeBytes = volFree
                    )
                )
            }
        } catch (_: Throwable) {
            // Ignore in unsupported environments
        }

        return StorageSystemSnapshot(
            internalTotalBytes = internalTotal,
            internalUsedBytes = internalUsed,
            internalFreeBytes = internalFree,
            hardwareTotalBytes = if (hardwareTotal > 0L) hardwareTotal else internalTotal,
            hardwareFreeBytes = if (hardwareFree > 0L) hardwareFree else internalFree,
            systemTotalBytes = systemTotal,
            systemFreeBytes = systemFree,
            blockSizeBytes = blockSize,
            totalBlocks = totalBlocks,
            availableBlocks = availableBlocks,
            externalStorageState = extState,
            volumes = volumeList
        )
    }

    /**
     * Gathers all core device metrics in a single structured [CoreSystemMetrics] snapshot.
     */
    fun getCoreMetrics(): CoreSystemMetrics {
        val memInfo = getMemoryInfo()
        val totalRamGb = memInfo.totalMem / (1024f * 1024f * 1024f)
        val availRamGb = memInfo.availMem / (1024f * 1024f * 1024f)

        return CoreSystemMetrics(
            cpuModel = getCpuModel(),
            totalRamBytes = memInfo.totalMem,
            totalRamFormatted = String.format(Locale.getDefault(), "%.2f GB", totalRamGb),
            availableRamBytes = memInfo.availMem,
            availableRamFormatted = String.format(Locale.getDefault(), "%.2f GB", availRamGb),
            osVersion = getOsVersion(),
            sdkInt = Build.VERSION.SDK_INT,
            deviceModel = Build.MODEL,
            manufacturer = Build.MANUFACTURER,
            abis = Build.SUPPORTED_ABIS?.toList().orEmpty()
        )
    }
}
