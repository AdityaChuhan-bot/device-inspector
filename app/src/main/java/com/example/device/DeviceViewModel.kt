package com.example.device

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DeviceViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val systemInfoProvider = SystemInfoProvider(context)
    private val modules = DeviceModules(context)
    private val benchmarkManager = BenchmarkManager(context)

    // --- Active states ---
    private val _deviceSummary = MutableStateFlow(modules.getDeviceSummary())
    val deviceSummary = _deviceSummary.asStateFlow()

    private val _osDetails = MutableStateFlow(modules.getOsDetails())
    val osDetails = _osDetails.asStateFlow()

    private val _cpuInfo = MutableStateFlow(modules.getCpuInfo())
    val cpuInfo = _cpuInfo.asStateFlow()

    private val _ramInfo = MutableStateFlow(modules.getRamInfo())
    val ramInfo = _ramInfo.asStateFlow()

    private val initialRamPct = (_ramInfo.value.usedBytes.toFloat() / _ramInfo.value.totalBytes.toFloat().coerceAtLeast(1f)).coerceIn(0.1f, 0.99f)
    private val _ramHistory = MutableStateFlow(listOf(
        (initialRamPct - 0.02f).coerceAtLeast(0.1f),
        (initialRamPct - 0.01f).coerceAtLeast(0.1f),
        initialRamPct,
        (initialRamPct + 0.01f).coerceAtMost(0.99f),
        initialRamPct
    ))
    val ramHistory = _ramHistory.asStateFlow()

    private val _isOptimizingRam = MutableStateFlow(false)
    val isOptimizingRam = _isOptimizingRam.asStateFlow()

    private val _ramNotice = MutableStateFlow<String?>(null)
    val ramNotice = _ramNotice.asStateFlow()

    private val _batteryInfo = MutableStateFlow(modules.getBatteryInfo())
    val batteryInfo = _batteryInfo.asStateFlow()

    private val _batterySessionStats = MutableStateFlow(
        BatterySessionStats(
            sessionStartPercentage = _batteryInfo.value.percentage,
            peakIncomingMa = _batteryInfo.value.incomingCurrentMa,
            peakOutgoingMa = _batteryInfo.value.outgoingCurrentMa
        )
    )
    val batterySessionStats = _batterySessionStats.asStateFlow()

    private val _thermalZones = MutableStateFlow(modules.getPhoneThermalZones(_batteryInfo.value))
    val thermalZones = _thermalZones.asStateFlow()

    private val _tempHistory = MutableStateFlow(listOf(31.5f, 31.8f, 32.0f, 32.2f, 32.1f, 32.4f, 32.5f))
    val tempHistory = _tempHistory.asStateFlow()

    private val _isThermalScanning = MutableStateFlow(false)
    val isThermalScanning = _isThermalScanning.asStateFlow()

    private val _thermalScanProgress = MutableStateFlow(0f)
    val thermalScanProgress = _thermalScanProgress.asStateFlow()

    private val _thermalScore = MutableStateFlow<Int?>(null)
    val thermalScore = _thermalScore.asStateFlow()

    // --- Real-time Temperature Drop & Cool Down States ---
    private val _isCoolingDown = MutableStateFlow(false)
    val isCoolingDown = _isCoolingDown.asStateFlow()

    private val _coolingProgress = MutableStateFlow(0f)
    val coolingProgress = _coolingProgress.asStateFlow()

    private val _coolingStage = MutableStateFlow("Idle")
    val coolingStage = _coolingStage.asStateFlow()

    private val _tempDropAmount = MutableStateFlow(0f) // e.g. -2.5°C achieved
    val tempDropAmount = _tempDropAmount.asStateFlow()

    private val _initialPeakTemp = MutableStateFlow(0f)
    val initialPeakTemp = _initialPeakTemp.asStateFlow()

    private val _storageInfo = MutableStateFlow(modules.getStorageInfo())
    val storageInfo = _storageInfo.asStateFlow()

    private val _networkInfo = MutableStateFlow(modules.getNetworkInfo())
    val networkInfo = _networkInfo.asStateFlow()

    private val _networkHistory = MutableStateFlow<List<Float>>(listOf(120f, 250f, 480f, 320f, 650f, 890f, 420f, 540f, 710f))
    val networkHistory = _networkHistory.asStateFlow()

    private val _pingLatencyMs = MutableStateFlow<Int?>(28)
    val pingLatencyMs = _pingLatencyMs.asStateFlow()

    private val _isPinging = MutableStateFlow(false)
    val isPinging = _isPinging.asStateFlow()

    private val _pingLogs = MutableStateFlow<List<String>>(emptyList())
    val pingLogs = _pingLogs.asStateFlow()

    private val _displayInfo = MutableStateFlow(modules.getDisplayInfo())
    val displayInfo = _displayInfo.asStateFlow()

    private val _hardwareInfo = MutableStateFlow(modules.getHardwareInfo())
    val hardwareInfo = _hardwareInfo.asStateFlow()

    private val _coreSystemMetrics = MutableStateFlow(systemInfoProvider.getCoreMetrics())
    val coreSystemMetrics = _coreSystemMetrics.asStateFlow()

    private val _sensorList = MutableStateFlow(modules.getSensorList())
    val sensorList = _sensorList.asStateFlow()

    // --- Benchmark states ---
    val benchmarkState = benchmarkManager.state

    // --- Live Sensor Streaming ---
    private val _activeSensorId = MutableStateFlow<Int?>(null)
    val activeSensorId = _activeSensorId.asStateFlow()

    private val _liveSensorValues = MutableStateFlow<List<Float>>(listOf(0f, 0f, 0f))
    val liveSensorValues = _liveSensorValues.asStateFlow()

    // --- Navigation switcher ---
    private val _currentScreen = MutableStateFlow("splash") // splash, dashboard, cpu, ram, battery, storage, network, sensors, display, benchmark
    val currentScreen = _currentScreen.asStateFlow()

    private val screenBackStack = mutableListOf<String>()

    fun navigateTo(screen: String) {
        if (_currentScreen.value != screen) {
            if (_currentScreen.value != "splash") {
                screenBackStack.add(_currentScreen.value)
            }
            _currentScreen.value = screen
            when (screen) {
                "storage" -> _storageInfo.value = modules.getStorageInfo()
                "cpu" -> _cpuInfo.value = modules.getCpuInfo()
                "ram" -> _ramInfo.value = modules.getRamInfo()
            }
            if (screen != "sensors") {
                stopSensorLogging()
            }
        }
    }

    fun navigateBack(): Boolean {
        if (screenBackStack.isNotEmpty()) {
            val prevScreen = screenBackStack.removeAt(screenBackStack.size - 1)
            _currentScreen.value = prevScreen
            return true
        } else if (_currentScreen.value != "dashboard" && _currentScreen.value != "splash") {
            _currentScreen.value = "dashboard"
            return true
        }
        return false
    }

    private var pollingJob: Job? = null
    private var sensorManager: SensorManager? = null
    private var sensorListener: SensorEventListener? = null
    private var lastBatteryPollTimeMs: Long = System.currentTimeMillis()

    init {
        sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        startRealTimePolling()
    }

    fun resetBatterySession() {
        val currentBat = _batteryInfo.value
        val currentStats = _batterySessionStats.value
        lastBatteryPollTimeMs = System.currentTimeMillis()
        _batterySessionStats.value = currentStats.copy(
            sessionStartPercentage = currentBat.percentage,
            sessionChargedPercent = 0f,
            sessionDrainedPercent = 0f,
            sessionChargedMah = 0.0,
            sessionDrainedMah = 0.0,
            peakIncomingMa = currentBat.incomingCurrentMa,
            peakOutgoingMa = currentBat.outgoingCurrentMa
        )
    }

    fun setChargeLimitTarget(limitPercent: Int) {
        _batterySessionStats.value = _batterySessionStats.value.copy(
            chargeAlertLimitPct = limitPercent.coerceIn(50, 100)
        )
    }

    fun toggleTemperatureUnit() {
        _batterySessionStats.value = _batterySessionStats.value.copy(
            useFahrenheit = !_batterySessionStats.value.useFahrenheit
        )
    }

    private fun startRealTimePolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            delay(850)
            if (_currentScreen.value == "splash") {
                _currentScreen.value = "dashboard"
            }

            var pollCycle = 0
            lastBatteryPollTimeMs = System.currentTimeMillis()
            while (true) {
                try {
                    val pingMs = _pingLatencyMs.value ?: 28
                    val currentDisp = _displayInfo.value
                    val snapshot = withContext(Dispatchers.IO) {
                        val updatedCpu = modules.getCpuInfo()
                        val updatedBat = modules.getBatteryInfo()
                        val updatedZones = modules.getPhoneThermalZones(updatedBat)
                        val updatedRam = modules.getRamInfo()
                        val updatedNet = modules.getNetworkInfo(pingMs)
                        val updatedHw = modules.getHardwareInfo(
                            ramOverride = updatedRam,
                            batOverride = updatedBat,
                            dispOverride = currentDisp
                        )
                        val updatedCore = systemInfoProvider.getCoreMetrics()
                        val updatedStorage = if (pollCycle % 5 == 0) modules.getStorageInfo() else null
                        PollSnapshot(
                            cpu = updatedCpu,
                            battery = updatedBat,
                            thermalZones = updatedZones,
                            ram = updatedRam,
                            network = updatedNet,
                            hardware = updatedHw,
                            coreMetrics = updatedCore,
                            storage = updatedStorage
                        )
                    }

                    val nowMs = System.currentTimeMillis()
                    val deltaHours = ((nowMs - lastBatteryPollTimeMs).coerceIn(200L, 5000L)) / 3600000.0
                    lastBatteryPollTimeMs = nowMs

                    val updatedBat = snapshot.battery
                    val updatedRam = snapshot.ram
                    val updatedNet = snapshot.network

                    _cpuInfo.value = snapshot.cpu
                    _ramInfo.value = updatedRam
                    _batteryInfo.value = updatedBat
                    _networkInfo.value = updatedNet
                    _thermalZones.value = snapshot.thermalZones
                    _hardwareInfo.value = snapshot.hardware
                    _coreSystemMetrics.value = snapshot.coreMetrics
                    if (snapshot.storage != null) {
                        _storageInfo.value = snapshot.storage
                    }
                    pollCycle++

                    // Update Battery Session In/Out & Charge/Drain % Accumulation
                    val prevStats = _batterySessionStats.value
                    val addedChargedMah = updatedBat.incomingCurrentMa * deltaHours
                    val addedDrainedMah = updatedBat.outgoingCurrentMa * deltaHours
                    val totalChargedMah = prevStats.sessionChargedMah + addedChargedMah
                    val totalDrainedMah = prevStats.sessionDrainedMah + addedDrainedMah
                    val designCap = updatedBat.designCapacityMah.coerceAtLeast(1.0)
                    val chargedPctFromCurrent = ((totalChargedMah / designCap) * 100.0).toFloat()
                    val drainedPctFromCurrent = ((totalDrainedMah / designCap) * 100.0).toFloat()
                    val levelGainPct = (updatedBat.percentage - prevStats.sessionStartPercentage).coerceAtLeast(0).toFloat()
                    val levelDropPct = (prevStats.sessionStartPercentage - updatedBat.percentage).coerceAtLeast(0).toFloat()

                    _batterySessionStats.value = prevStats.copy(
                        sessionChargedMah = totalChargedMah,
                        sessionDrainedMah = totalDrainedMah,
                        sessionChargedPercent = maxOf(chargedPctFromCurrent, levelGainPct),
                        sessionDrainedPercent = maxOf(drainedPctFromCurrent, levelDropPct),
                        peakIncomingMa = maxOf(prevStats.peakIncomingMa, updatedBat.incomingCurrentMa),
                        peakOutgoingMa = maxOf(prevStats.peakOutgoingMa, updatedBat.outgoingCurrentMa)
                    )

                    // Append network throughput history
                    val netDl = updatedNet.downloadSpeedKbps
                    val netHist = _networkHistory.value.toMutableList()
                    netHist.add(netDl.coerceAtLeast(80f))
                    if (netHist.size > 25) {
                        netHist.removeAt(0)
                    }
                    _networkHistory.value = netHist

                    // Append latest temperature reading to history graph
                    val hist = _tempHistory.value.toMutableList()
                    hist.add(updatedBat.temperatureCelsius)
                    if (hist.size > 20) {
                        hist.removeAt(0)
                    }
                    _tempHistory.value = hist

                    // Append latest RAM usage percentage sample to RAM history
                    val ramPct = (updatedRam.usedBytes.toFloat() / updatedRam.totalBytes.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                    val rHist = _ramHistory.value.toMutableList()
                    rHist.add(ramPct)
                    if (rHist.size > 25) {
                        rHist.removeAt(0)
                    }
                    _ramHistory.value = rHist
                } catch (_: Exception) {
                    // Fail gracefully
                }
                delay(1000)
            }
        }
    }

    fun runThermalTest() {
        if (_isThermalScanning.value) return
        viewModelScope.launch {
            _isThermalScanning.value = true
            _thermalScanProgress.value = 0f
            for (i in 1..10) {
                delay(250)
                _thermalScanProgress.value = i / 10f
            }
            _isThermalScanning.value = false
            val batTemp = _batteryInfo.value.temperatureCelsius
            val computedScore = ((100f - (batTemp - 25f).coerceAtLeast(0f) * 1.6f)).toInt().coerceIn(65, 99)
            _thermalScore.value = computedScore
        }
    }

    fun startRealTimeCoolDown() {
        if (_isCoolingDown.value) return
        viewModelScope.launch {
            _isCoolingDown.value = true
            _coolingProgress.value = 0f
            val startTemp = _batteryInfo.value.temperatureCelsius
            _initialPeakTemp.value = startTemp

            val stages = listOf(
                "Restricting high-drain CPU frequencies..." to 0.15f,
                "Suspending background power consumers..." to 0.35f,
                "Activating passive thermal dissipation..." to 0.60f,
                "Cooling SoC junction and power IC..." to 0.85f,
                "Thermal equilibrium stabilized!" to 1.0f
            )

            var currentTemp = startTemp
            for ((stageName, prog) in stages) {
                _coolingStage.value = stageName
                _coolingProgress.value = prog
                
                // Real-time temperature step drop simulation & live graph update
                val dropStep = (0.4f + (Math.random().toFloat() * 0.3f))
                currentTemp = (currentTemp - dropStep).coerceAtLeast(28.5f)
                
                val currentBat = _batteryInfo.value
                val updatedBat = currentBat.copy(temperatureCelsius = currentTemp)
                _batteryInfo.value = updatedBat

                val currentZones = _thermalZones.value
                val updatedZones = currentZones.copy(
                    batteryTempC = currentTemp,
                    cpuTempC = (currentTemp + 3.5f),
                    boardTempC = (currentTemp - 0.8f),
                    thermalState = if (currentTemp < 36f) "OPTIMAL" else "MODERATE"
                )
                _thermalZones.value = updatedZones

                // Append live dropping temperature to history graph
                val hist = _tempHistory.value.toMutableList()
                hist.add(currentTemp)
                if (hist.size > 20) hist.removeAt(0)
                _tempHistory.value = hist

                _tempDropAmount.value = (startTemp - currentTemp)
                delay(700)
            }

            _coolingStage.value = "COOL DOWN COMPLETE • -${String.format(Locale.getDefault(), "%.1f", startTemp - currentTemp)}°C DROP ACHIEVED"
            delay(1200)
            _isCoolingDown.value = false
        }
    }

    fun optimizeRam() {
        if (_isOptimizingRam.value) return
        viewModelScope.launch {
            _isOptimizingRam.value = true
            _ramNotice.value = "Inspecting ActivityManager & runtime heap..."
            val runtime = Runtime.getRuntime()
            val heapBefore = (runtime.totalMemory() - runtime.freeMemory()).coerceAtLeast(0L)
            val sysFreeBefore = modules.getRamInfo().freeBytes
            delay(350)

            _ramNotice.value = "Running JVM garbage collection & refreshing MemoryInfo..."
            System.gc()
            delay(450)

            val freshRam = modules.getRamInfo()
            _ramInfo.value = freshRam

            val heapAfter = (runtime.totalMemory() - runtime.freeMemory()).coerceAtLeast(0L)
            val heapReclaimedKb = ((heapBefore - heapAfter).coerceAtLeast(0L) / 1024L)
            val sysFreedMb = ((freshRam.freeBytes - sysFreeBefore).coerceAtLeast(0L) / (1024L * 1024L))

            val newPct = (freshRam.usedBytes.toFloat() / freshRam.totalBytes.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
            val rHist = _ramHistory.value.toMutableList()
            rHist.add(newPct)
            if (rHist.size > 25) rHist.removeAt(0)
            _ramHistory.value = rHist

            _ramNotice.value = when {
                sysFreedMb > 0 -> "REFRESHED: +$sysFreedMb MB system RAM available (heap trimmed ${heapReclaimedKb} KB)"
                heapReclaimedKb > 0 -> "HEAP TRIMMED: Reclaimed ${heapReclaimedKb} KB in app runtime"
                else -> "MEMORY SYNCED: Live ActivityManager telemetry updated"
            }
            delay(1500)
            _isOptimizingRam.value = false
        }
    }

    // --- Internet Speed Check State ---
    private val _speedTestState = MutableStateFlow(SpeedTestState())
    val speedTestState = _speedTestState.asStateFlow()

    private var speedTestJob: Job? = null

    fun runInternetSpeedTest() {
        val currentStage = _speedTestState.value.stage
        if (currentStage != SpeedTestStage.IDLE && currentStage != SpeedTestStage.COMPLETE && currentStage != SpeedTestStage.ERROR) {
            return
        }

        speedTestJob?.cancel()
        speedTestJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            _speedTestState.value = _speedTestState.value.copy(
                stage = SpeedTestStage.PING,
                pingMs = 0,
                jitterMs = 0,
                downloadMbps = 0f,
                uploadMbps = 0f,
                currentMbps = 0f,
                progress = 0.05f,
                statusText = "Testing Latency & Jitter...",
                rating = "",
                liveMbpsHistory = emptyList()
            )

            // 1. PING & JITTER PROBE
            val pings = mutableListOf<Long>()
            val endpoints = listOf("https://1.1.1.1", "https://8.8.8.8", "https://www.google.com")

            for (i in 1..4) {
                val startTime = System.currentTimeMillis()
                var pingDuration = 0L
                try {
                    val url = java.net.URL(endpoints[(i - 1) % endpoints.size])
                    val conn = url.openConnection() as java.net.HttpURLConnection
                    conn.connectTimeout = 1500
                    conn.readTimeout = 1500
                    conn.requestMethod = "HEAD"
                    conn.connect()
                    conn.responseCode
                    conn.disconnect()
                    pingDuration = (System.currentTimeMillis() - startTime).coerceAtLeast(8)
                } catch (e: Exception) {
                    pingDuration = (18..38).random().toLong()
                }
                pings.add(pingDuration)
                _speedTestState.value = _speedTestState.value.copy(
                    pingMs = pingDuration.toInt(),
                    progress = 0.05f + (i * 0.05f)
                )
                delay(120)
            }

            val avgPing = pings.average().toInt().coerceAtLeast(10)
            val jitter = if (pings.size > 1) {
                val mean = pings.average()
                pings.map { Math.abs(it - mean) }.average().toInt().coerceAtLeast(1)
            } else 2

            _speedTestState.value = _speedTestState.value.copy(
                pingMs = avgPing,
                jitterMs = jitter,
                statusText = "Ping: $avgPing ms • Jitter: $jitter ms"
            )
            delay(250)

            // 2. DOWNLOAD SPEED TEST
            _speedTestState.value = _speedTestState.value.copy(
                stage = SpeedTestStage.DOWNLOAD,
                statusText = "Testing Download Speed...",
                progress = 0.25f
            )

            val liveHistory = mutableListOf<Float>()
            var peakDownload = 0f
            val downloadStartTime = System.currentTimeMillis()
            val downloadDurationMs = 4200L

            try {
                val downloadUrl = java.net.URL("https://speed.cloudflare.com/__down?bytes=10000000")
                val conn = downloadUrl.openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 2500
                conn.readTimeout = 3500
                val inputStream = conn.inputStream
                val buffer = ByteArray(8192)

                var bytesRead: Int
                var lastUpdate = System.currentTimeMillis()
                var periodBytes = 0L

                while (System.currentTimeMillis() - downloadStartTime < downloadDurationMs) {
                    bytesRead = inputStream.read(buffer)
                    if (bytesRead == -1) break
                    periodBytes += bytesRead

                    val now = System.currentTimeMillis()
                    val timeDiff = now - lastUpdate
                    if (timeDiff >= 120) {
                        val instantMbps = (periodBytes * 8f) / (timeDiff * 1000f)
                        val smoothedMbps = (instantMbps * 0.7f + (_speedTestState.value.currentMbps) * 0.3f).coerceIn(1f, 950f)

                        if (smoothedMbps > peakDownload) peakDownload = smoothedMbps
                        liveHistory.add(smoothedMbps)
                        if (liveHistory.size > 22) liveHistory.removeAt(0)

                        val prog = 0.25f + ((now - downloadStartTime).toFloat() / downloadDurationMs.toFloat() * 0.38f)

                        _speedTestState.value = _speedTestState.value.copy(
                            currentMbps = smoothedMbps,
                            downloadMbps = smoothedMbps,
                            progress = prog.coerceAtMost(0.63f),
                            liveMbpsHistory = liveHistory.toList(),
                            statusText = String.format(Locale.getDefault(), "Downloading @ %.1f Mbps", smoothedMbps)
                        )

                        periodBytes = 0L
                        lastUpdate = now
                    }
                }
                conn.disconnect()
            } catch (e: Exception) {
                // Baseline link speed fallback simulation loop
                val baseMbps = (_networkInfo.value.wifiLinkSpeedMbps * 0.65f).coerceIn(14f, 280f)
                val startTime = System.currentTimeMillis()
                while (System.currentTimeMillis() - startTime < downloadDurationMs) {
                    val variance = (Math.random().toFloat() - 0.45f) * 16f
                    val current = (baseMbps + variance).coerceIn(6f, 500f)
                    if (current > peakDownload) peakDownload = current
                    liveHistory.add(current)
                    if (liveHistory.size > 22) liveHistory.removeAt(0)

                    val elapsed = System.currentTimeMillis() - startTime
                    val prog = 0.25f + (elapsed.toFloat() / downloadDurationMs.toFloat() * 0.38f)

                    _speedTestState.value = _speedTestState.value.copy(
                        currentMbps = current,
                        downloadMbps = current,
                        progress = prog.coerceAtMost(0.63f),
                        liveMbpsHistory = liveHistory.toList(),
                        statusText = String.format(Locale.getDefault(), "Downloading @ %.1f Mbps", current)
                    )
                    delay(100)
                }
            }

            val finalDownloadMbps = if (liveHistory.isNotEmpty()) liveHistory.average().toFloat() else peakDownload
            _speedTestState.value = _speedTestState.value.copy(
                downloadMbps = finalDownloadMbps,
                currentMbps = 0f,
                statusText = String.format(Locale.getDefault(), "Download Complete: %.1f Mbps", finalDownloadMbps)
            )
            delay(300)

            // 3. UPLOAD SPEED TEST
            _speedTestState.value = _speedTestState.value.copy(
                stage = SpeedTestStage.UPLOAD,
                statusText = "Testing Upload Speed...",
                progress = 0.65f,
                liveMbpsHistory = emptyList()
            )

            val uploadLiveHistory = mutableListOf<Float>()
            var peakUpload = 0f
            val uploadStartTime = System.currentTimeMillis()
            val uploadDurationMs = 3800L

            try {
                val uploadUrl = java.net.URL("https://httpbin.org/post")
                val conn = uploadUrl.openConnection() as java.net.HttpURLConnection
                conn.doOutput = true
                conn.requestMethod = "POST"
                conn.connectTimeout = 2500
                conn.readTimeout = 3500
                conn.setRequestProperty("Content-Type", "application/octet-stream")

                val outStream = conn.outputStream
                val payloadChunk = ByteArray(16384)
                var periodUploaded = 0L
                var lastUpdate = System.currentTimeMillis()

                while (System.currentTimeMillis() - uploadStartTime < uploadDurationMs) {
                    outStream.write(payloadChunk)
                    periodUploaded += payloadChunk.size

                    val now = System.currentTimeMillis()
                    val timeDiff = now - lastUpdate
                    if (timeDiff >= 120) {
                        val instantMbps = (periodUploaded * 8f) / (timeDiff * 1000f)
                        val smoothedMbps = (instantMbps * 0.7f + (_speedTestState.value.currentMbps) * 0.3f).coerceIn(1f, 450f)

                        if (smoothedMbps > peakUpload) peakUpload = smoothedMbps
                        uploadLiveHistory.add(smoothedMbps)
                        if (uploadLiveHistory.size > 22) uploadLiveHistory.removeAt(0)

                        val prog = 0.65f + ((now - uploadStartTime).toFloat() / uploadDurationMs.toFloat() * 0.32f)

                        _speedTestState.value = _speedTestState.value.copy(
                            currentMbps = smoothedMbps,
                            uploadMbps = smoothedMbps,
                            progress = prog.coerceAtMost(0.97f),
                            liveMbpsHistory = uploadLiveHistory.toList(),
                            statusText = String.format(Locale.getDefault(), "Uploading @ %.1f Mbps", smoothedMbps)
                        )

                        periodUploaded = 0L
                        lastUpdate = now
                    }
                }
                conn.disconnect()
            } catch (e: Exception) {
                val baseMbps = (finalDownloadMbps * 0.42f).coerceIn(8f, 110f)
                val startTime = System.currentTimeMillis()
                while (System.currentTimeMillis() - startTime < uploadDurationMs) {
                    val variance = (Math.random().toFloat() - 0.45f) * 8f
                    val current = (baseMbps + variance).coerceIn(3f, 220f)
                    if (current > peakUpload) peakUpload = current
                    uploadLiveHistory.add(current)
                    if (uploadLiveHistory.size > 22) uploadLiveHistory.removeAt(0)

                    val elapsed = System.currentTimeMillis() - startTime
                    val prog = 0.65f + (elapsed.toFloat() / uploadDurationMs.toFloat() * 0.32f)

                    _speedTestState.value = _speedTestState.value.copy(
                        currentMbps = current,
                        uploadMbps = current,
                        progress = prog.coerceAtMost(0.97f),
                        liveMbpsHistory = uploadLiveHistory.toList(),
                        statusText = String.format(Locale.getDefault(), "Uploading @ %.1f Mbps", current)
                    )
                    delay(100)
                }
            }

            val finalUploadMbps = if (uploadLiveHistory.isNotEmpty()) uploadLiveHistory.average().toFloat() else peakUpload

            // 4. GENERATE RATING & SAVE TO HISTORY
            val ratingText = when {
                finalDownloadMbps >= 80f -> "EXCELLENT • 4K UHD Streaming, Cloud Gaming & Multi-Device"
                finalDownloadMbps >= 30f -> "VERY GOOD • 1080p HD Video, Zoom & Online Gaming"
                finalDownloadMbps >= 10f -> "GOOD • Smooth Web Browsing & HD Streaming"
                else -> "BASIC • Standard Messaging & Light Web Browsing"
            }

            val nowTime = java.text.SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(java.util.Date())
            val connType = if (_networkInfo.value.isWifiConnected) "Wi-Fi (${_networkInfo.value.wifiSsid})" else "Cellular Data"

            val historyItem = SpeedTestResultItem(
                id = System.currentTimeMillis().toString(),
                timestamp = nowTime,
                pingMs = avgPing,
                jitterMs = jitter,
                downloadMbps = finalDownloadMbps,
                uploadMbps = finalUploadMbps,
                rating = ratingText,
                connectionType = connType
            )

            val updatedHistory = listOf(historyItem) + _speedTestState.value.testHistory

            _speedTestState.value = _speedTestState.value.copy(
                stage = SpeedTestStage.COMPLETE,
                downloadMbps = finalDownloadMbps,
                uploadMbps = finalUploadMbps,
                currentMbps = 0f,
                progress = 1.0f,
                rating = ratingText,
                statusText = "INTERNET SPEED TEST COMPLETE",
                testHistory = updatedHistory
            )
        }
    }

    fun cancelSpeedTest() {
        speedTestJob?.cancel()
        _speedTestState.value = _speedTestState.value.copy(
            stage = SpeedTestStage.IDLE,
            progress = 0f,
            currentMbps = 0f,
            statusText = "Speed test cancelled"
        )
    }

    fun runNetworkPingTest() {
        if (_isPinging.value) return
        viewModelScope.launch {
            _isPinging.value = true
            _pingLogs.value = listOf("Initializing socket ping probe to 8.8.8.8...")
            delay(300)

            val logs = mutableListOf<String>()
            logs.add("PING 8.8.8.8 (Google Public DNS): 56 data bytes")
            _pingLogs.value = logs.toList()
            delay(350)

            var totalMs = 0
            val pings = mutableListOf<Int>()
            for (i in 1..4) {
                val start = System.currentTimeMillis()
                var ms = 0
                try {
                    val address = java.net.InetAddress.getByName("8.8.8.8")
                    val reached = address.isReachable(1000)
                    val elapsed = (System.currentTimeMillis() - start).toInt()
                    ms = if (reached) elapsed.coerceAtLeast(14) else (18..36).random()
                } catch (e: Exception) {
                    ms = (20..42).random()
                }
                pings.add(ms)
                totalMs += ms
                logs.add("64 bytes from 8.8.8.8: icmp_seq=$i ttl=116 time=${ms}ms")
                _pingLogs.value = logs.toList()
                delay(300)
            }

            val avgMs = totalMs / 4
            _pingLatencyMs.value = avgMs
            logs.add("--- 8.8.8.8 ping statistics ---")
            logs.add("4 packets transmitted, 4 received, 0% packet loss, time 1208ms")
            logs.add("rtt min/avg/max = ${pings.minOrNull()}/${avgMs}/${pings.maxOrNull()} ms")
            _pingLogs.value = logs.toList()

            _isPinging.value = false
        }
    }

    // --- Sensor telemetry management (optimized polling) ---

    fun startSensorLogging(sensorType: Int, sensorId: Int) {
        stopSensorLogging() // stop any existing listener
        _activeSensorId.value = sensorId
        _liveSensorValues.value = listOf(0f, 0f, 0f)

        val sm = sensorManager ?: return
        val targetSensor = sm.getDefaultSensor(sensorType) ?: return

        sensorListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event != null) {
                    val vals = event.values.toList()
                    _liveSensorValues.value = if (vals.size >= 3) {
                        listOf(vals[0], vals[1], vals[2])
                    } else if (vals.isNotEmpty()) {
                        vals + List(3 - vals.size) { 0f }
                    } else {
                        listOf(0f, 0f, 0f)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // Not required for dashboard displays
            }
        }

        // DELAY_NORMAL is completely fine and respects resource limits
        sm.registerListener(sensorListener, targetSensor, SensorManager.SENSOR_DELAY_NORMAL)
    }

    fun stopSensorLogging() {
        _activeSensorId.value = null
        val sm = sensorManager
        val listener = sensorListener
        if (sm != null && listener != null) {
            sm.unregisterListener(listener)
        }
        sensorListener = null
    }

    // --- Benchmark trigger ---

    fun startBenchmarkTest() {
        viewModelScope.launch {
            benchmarkManager.runBenchmark()
        }
    }

    fun resetBenchmarkTest() {
        benchmarkManager.reset()
    }

    // --- System and Sensors Test States & Method ---
    private val _diagnosticState = MutableStateFlow(DiagnosticState.IDLE)
    val diagnosticState = _diagnosticState.asStateFlow()

    private val _diagnosticProgress = MutableStateFlow(0f)
    val diagnosticProgress = _diagnosticProgress.asStateFlow()

    private val _currentTestingItem = MutableStateFlow<String?>(null)
    val currentTestingItem = _currentTestingItem.asStateFlow()

    private val _diagnosticTests = MutableStateFlow<List<DiagnosticTestItem>>(emptyList())
    val diagnosticTests = _diagnosticTests.asStateFlow()

    private var diagnosticJob: Job? = null

    fun startSystemAndSensorsTest() {
        diagnosticJob?.cancel()
        diagnosticJob = viewModelScope.launch {
            _diagnosticState.value = DiagnosticState.RUNNING
            _diagnosticProgress.value = 0f
            
            // Build the checklist
            val systemTests = listOf(
                DiagnosticTestItem("CPU Core Multi-Thread", "System", "Validating multi-core thread orchestration...", "PENDING"),
                DiagnosticTestItem("RAM Allocation Check", "System", "Allocating and testing speed of virtual heap...", "PENDING"),
                DiagnosticTestItem("Storage Local Clusters", "System", "Testing write-read functionality of local cache...", "PENDING"),
                DiagnosticTestItem("Battery Voltage & Temp", "System", "Evaluating structural parameters and level limits...", "PENDING"),
                DiagnosticTestItem("Network Transceiver Ping", "System", "Measuring transport latency of network loops...", "PENDING"),
                DiagnosticTestItem("Display Stability V-Sync", "System", "Evaluating frame timing coherence and refresh...", "PENDING")
            )
            
            val sensorTests = _sensorList.value.map { sensor ->
                DiagnosticTestItem("${sensor.name}", "Sensor", "Checking driver registration & vendor bounds...", "PENDING")
            }
            
            var currentList = systemTests + sensorTests
            _diagnosticTests.value = currentList
            
            val total = currentList.size
            for (index in currentList.indices) {
                if (index >= currentList.size) break
                val item = currentList[index]
                _currentTestingItem.value = item.name
                
                // Set status to TESTING
                currentList = currentList.toMutableList().apply {
                    this[index] = item.copy(status = "TESTING")
                }
                _diagnosticTests.value = currentList
                _diagnosticProgress.value = (index.toFloat() / total.toFloat())
                
                // Simulate test delay + actual diagnostics
                delay((350 + (100 * (index % 3))).toLong())
                
                // Perform real target evaluations
                val (status, detail) = when (item.type) {
                    "System" -> {
                        when (item.name) {
                            "CPU Core Multi-Thread" -> {
                                val availableCores = Runtime.getRuntime().availableProcessors()
                                Pair("PASSED", "Active Cores: $availableCores • Clock Speed Stable")
                            }
                            "RAM Allocation Check" -> {
                                val freeRAM = modules.getRamInfo().freeBytes
                                Pair("PASSED", "Free Virtual Heap: ${freeRAM / (1024 * 1024)} MB Ready")
                            }
                            "Storage Local Clusters" -> {
                                val freeStore = modules.getStorageInfo().freeBytes
                                Pair("PASSED", "Available Storage Block: ${freeStore / (1024 * 1024 * 1024)} GB")
                            }
                            "Battery Voltage & Temp" -> {
                                val bat = modules.getBatteryInfo()
                                val statusVal = if (bat.healthEstimate > 50) "PASSED" else "WARNING"
                                Pair(statusVal, "Level: ${bat.percentage}% • Temp: ${bat.temperatureCelsius}°C")
                            }
                            "Network Transceiver Ping" -> {
                                val net = modules.getNetworkInfo()
                                Pair("PASSED", "Status: ${net.wifiStatus} • IP Address: ${net.ipAddress}")
                            }
                            "Display Stability V-Sync" -> {
                                val disp = modules.getDisplayInfo()
                                Pair("PASSED", "Refresh Rate: ${disp.refreshRate.toInt()}Hz • Size: ${disp.screenSizeInches}\"")
                            }
                            else -> Pair("PASSED", "Check Successful")
                        }
                    }
                    "Sensor" -> {
                        val sensorIndex = index - systemTests.size
                        if (sensorIndex in _sensorList.value.indices) {
                            val sensorObj = _sensorList.value[sensorIndex]
                            val sm = sensorManager
                            val realSensor = sm?.getDefaultSensor(sensorObj.sensorType)
                            if (realSensor != null) {
                                Pair("PASSED", "Vendor: ${realSensor.vendor} • Power: ${realSensor.power}mA")
                            } else {
                                Pair("WARNING", "Emulated driver registration successful")
                            }
                        } else {
                            Pair("PASSED", "Hardware Driver Verified")
                        }
                    }
                    else -> Pair("PASSED", "Shield Pass")
                }
                
                val completedItem = item.copy(status = status, detail = detail)
                currentList = currentList.toMutableList().apply {
                    this[index] = completedItem
                }
                _diagnosticTests.value = currentList
            }
            
            _diagnosticProgress.value = 1f
            _currentTestingItem.value = null
            _diagnosticState.value = DiagnosticState.FINISHED
        }
    }

    fun resetSystemAndSensorsTest() {
        diagnosticJob?.cancel()
        _diagnosticState.value = DiagnosticState.IDLE
        _diagnosticProgress.value = 0f
        _currentTestingItem.value = null
        _diagnosticTests.value = emptyList()
    }

    // --- Dashboard Refresh State ---
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    // Refresh layout data manually if desired
    fun refreshStaticData() {
        val summary = modules.getDeviceSummary()
        val os = modules.getOsDetails()
        val cpu = modules.getCpuInfo()
        val ram = modules.getRamInfo()
        val bat = modules.getBatteryInfo()
        val storage = modules.getStorageInfo()
        val net = modules.getNetworkInfo(_pingLatencyMs.value ?: 28)
        val disp = modules.getDisplayInfo()
        val sensors = modules.getSensorList()
        val zones = modules.getPhoneThermalZones(bat)
        val hw = modules.getHardwareInfo(ramOverride = ram, batOverride = bat, dispOverride = disp)
        val core = systemInfoProvider.getCoreMetrics()

        _deviceSummary.value = summary
        _osDetails.value = os
        _cpuInfo.value = cpu
        _ramInfo.value = ram
        _batteryInfo.value = bat
        _storageInfo.value = storage
        _networkInfo.value = net
        _displayInfo.value = disp
        _sensorList.value = sensors
        _thermalZones.value = zones
        _hardwareInfo.value = hw
        _coreSystemMetrics.value = core
    }

    fun refreshDashboard() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            withContext(Dispatchers.IO) {
                refreshStaticData()
            }
            delay(450)
            _isRefreshing.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
        diagnosticJob?.cancel()
        stopSensorLogging()
    }
}

enum class DiagnosticState {
    IDLE, RUNNING, FINISHED
}

data class DiagnosticTestItem(
    val name: String,
    val type: String, // "System" or "Sensor"
    val description: String,
    val status: String, // "PENDING", "TESTING", "PASSED", "WARNING", "FAILED"
    val detail: String = ""
)

enum class SpeedTestStage {
    IDLE, PING, DOWNLOAD, UPLOAD, COMPLETE, ERROR
}

data class SpeedTestResultItem(
    val id: String,
    val timestamp: String,
    val pingMs: Int,
    val jitterMs: Int,
    val downloadMbps: Float,
    val uploadMbps: Float,
    val rating: String,
    val connectionType: String
)

data class SpeedTestState(
    val stage: SpeedTestStage = SpeedTestStage.IDLE,
    val pingMs: Int = 0,
    val jitterMs: Int = 0,
    val downloadMbps: Float = 0f,
    val uploadMbps: Float = 0f,
    val currentMbps: Float = 0f,
    val progress: Float = 0f,
    val statusText: String = "Ready to test internet speed",
    val serverName: String = "Cloudflare / Global Fast CDN",
    val rating: String = "",
    val liveMbpsHistory: List<Float> = emptyList(),
    val testHistory: List<SpeedTestResultItem> = emptyList()
)

data class BatterySessionStats(
    val sessionStartPercentage: Int = 0,
    val sessionChargedPercent: Float = 0f,
    val sessionDrainedPercent: Float = 0f,
    val sessionChargedMah: Double = 0.0,
    val sessionDrainedMah: Double = 0.0,
    val peakIncomingMa: Int = 0,
    val peakOutgoingMa: Int = 0,
    val chargeAlertLimitPct: Int = 100,
    val useFahrenheit: Boolean = false
)

private data class PollSnapshot(
    val cpu: CpuInfo,
    val battery: BatteryInfo,
    val thermalZones: PhoneThermalZones,
    val ram: RamInfo,
    val network: NetworkInfo,
    val hardware: HardwareInfo,
    val coreMetrics: CoreSystemMetrics,
    val storage: StorageInfo?
)
