package com.example.device

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.ThemeModePreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class PrimaryDestination(val route: String, val label: String) {
    OVERVIEW("overview", "Overview"),
    HARDWARE("hardware", "Hardware"),
    PERFORMANCE("performance", "Performance"),
    DIAGNOSTICS("diagnostics", "Diagnostics"),
    SETTINGS("settings", "Settings")
}

enum class SubDestination(val route: String, val title: String) {
    BATTERY("battery", "Battery Intelligence"),
    SENSORS("sensors", "Sensor Lab"),
    STORAGE_NETWORK("storage_network", "Storage & Network")
}

class DeviceViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val systemInfoProvider = SystemInfoProvider(context)
    private val modules = DeviceModules(context)
    private val capabilitiesProvider = HardwareCapabilitiesProvider(context)
    private val benchmarkManager = BenchmarkManager(context)
    private val preferencesRepository = PreferencesRepository(context)
    private val diagnosticsEngine = DiagnosticsEngine(context, modules, capabilitiesProvider)

    // --- User Preferences (DataStore) ---
    val userPreferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    // --- Core Hardware & System Telemetry ---
    private val _deviceSummary = MutableStateFlow(modules.getDeviceSummary())
    val deviceSummary = _deviceSummary.asStateFlow()

    private val _osDetails = MutableStateFlow(modules.getOsDetails())
    val osDetails = _osDetails.asStateFlow()

    private val _cpuInfo = MutableStateFlow(modules.getCpuInfo())
    val cpuInfo = _cpuInfo.asStateFlow()

    private val _ramInfo = MutableStateFlow(modules.getRamInfo())
    val ramInfo = _ramInfo.asStateFlow()

    private val _batteryInfo = MutableStateFlow(modules.getBatteryInfo())
    val batteryInfo = _batteryInfo.asStateFlow()

    private val _thermalZones = MutableStateFlow(modules.getPhoneThermalZones(_batteryInfo.value))
    val thermalZones = _thermalZones.asStateFlow()

    private val _storageInfo = MutableStateFlow(modules.getStorageInfo())
    val storageInfo = _storageInfo.asStateFlow()

    private val _networkInfo = MutableStateFlow(modules.getNetworkInfo())
    val networkInfo = _networkInfo.asStateFlow()

    private val _displayInfo = MutableStateFlow(modules.getDisplayInfo())
    val displayInfo = _displayInfo.asStateFlow()

    private val _extendedDisplayInfo = MutableStateFlow(capabilitiesProvider.getExtendedDisplayInfo())
    val extendedDisplayInfo = _extendedDisplayInfo.asStateFlow()

    private val _gpuInfo = MutableStateFlow(
        GpuInfo(
            renderer = "Inspecting...",
            vendor = "Inspecting...",
            version = "Inspecting...",
            glEsVersion = "OpenGL ES",
            extensionCount = null,
            isAvailable = false
        )
    )
    val gpuInfo = _gpuInfo.asStateFlow()

    private val _cameraModules = MutableStateFlow<List<CameraLensInfo>>(emptyList())
    val cameraModules = _cameraModules.asStateFlow()

    private val _cameraSummary = MutableStateFlow(CameraEnumerationSummary())
    val cameraSummary = _cameraSummary.asStateFlow()

    private val _hardwareInfo = MutableStateFlow(modules.getHardwareInfo())
    val hardwareInfo = _hardwareInfo.asStateFlow()

    private val _coreSystemMetrics = MutableStateFlow(systemInfoProvider.getCoreMetrics())
    val coreSystemMetrics = _coreSystemMetrics.asStateFlow()

    private val _sensorList = MutableStateFlow(modules.getSensorList())
    val sensorList = _sensorList.asStateFlow()

    // --- Genuine Historical Samples ONLY (start empty, populated purely by observed polls) ---
    private val _cpuLoadHistory = MutableStateFlow<List<Float>>(emptyList())
    val cpuLoadHistory = _cpuLoadHistory.asStateFlow()

    private val _ramHistory = MutableStateFlow<List<Float>>(emptyList())
    val ramHistory = _ramHistory.asStateFlow()

    private val _batteryTempHistory = MutableStateFlow<List<Float>>(emptyList())
    val batteryTempHistory = _batteryTempHistory.asStateFlow()

    private val _batteryPercentHistory = MutableStateFlow<List<Float>>(emptyList())
    val batteryPercentHistory = _batteryPercentHistory.asStateFlow()

    private val _batteryCurrentHistory = MutableStateFlow<List<Float>>(emptyList())
    val batteryCurrentHistory = _batteryCurrentHistory.asStateFlow()

    private val _networkThroughputHistory = MutableStateFlow<List<Float>>(emptyList())
    val networkThroughputHistory = _networkThroughputHistory.asStateFlow()

    // --- Benchmark & Diagnostics ---
    val benchmarkState = benchmarkManager.state
    val diagnosticItems = diagnosticsEngine.items

    // --- Live Sensor Lab ---
    private val _activeSensorId = MutableStateFlow<Int?>(null)
    val activeSensorId = _activeSensorId.asStateFlow()

    private val _isSensorPaused = MutableStateFlow(false)
    val isSensorPaused = _isSensorPaused.asStateFlow()

    private val _liveSensorValues = MutableStateFlow<List<Float>>(emptyList())
    val liveSensorValues = _liveSensorValues.asStateFlow()

    private val _sensorWaveHistory = MutableStateFlow<List<Float>>(emptyList())
    val sensorWaveHistory = _sensorWaveHistory.asStateFlow()

    private val _sensorMultiAxisHistory = MutableStateFlow<List<List<Float>>>(emptyList())
    val sensorMultiAxisHistory = _sensorMultiAxisHistory.asStateFlow()

    private val _sensorSampleRateHz = MutableStateFlow(0f)
    val sensorSampleRateHz = _sensorSampleRateHz.asStateFlow()

    private val _sensorFastMode = MutableStateFlow(true)
    val sensorFastMode = _sensorFastMode.asStateFlow()

    private var lastSensorEventNs: Long = 0L
    private var lastSensorUiEmitNs: Long = 0L

    // --- Navigation State ---
    private val _activePrimaryTab = MutableStateFlow(PrimaryDestination.OVERVIEW)
    val activePrimaryTab = _activePrimaryTab.asStateFlow()

    private val _activeSubScreen = MutableStateFlow<SubDestination?>(null)
    val activeSubScreen = _activeSubScreen.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private var pollingJob: Job? = null
    private var sensorManager: SensorManager? = null
    private var sensorListener: SensorEventListener? = null
    private var currentActiveSensorObj: SensorItem? = null

    init {
        sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        loadHeavyCapabilitiesOnce()
        observePreferencesAndPoll()
    }

    private fun loadHeavyCapabilitiesOnce() {
        viewModelScope.launch(Dispatchers.IO) {
            val gpu = capabilitiesProvider.getGpuInfo()
            val cams = capabilitiesProvider.getCameraModules()
            val camSummary = capabilitiesProvider.lastCameraSummary
            val extDisp = capabilitiesProvider.getExtendedDisplayInfo()
            _gpuInfo.value = gpu
            _cameraModules.value = cams
            _cameraSummary.value = camSummary
            _extendedDisplayInfo.value = extDisp
        }
    }

    private fun observePreferencesAndPoll() {
        viewModelScope.launch {
            userPreferences
                .map { it.refreshIntervalMs }
                .distinctUntilChanged()
                .collect { intervalMs ->
                    startPollingWithInterval(intervalMs)
                }
        }
    }

    private fun startPollingWithInterval(intervalMs: Long) {
        pollingJob?.cancel()
        if (intervalMs <= 0L) return

        pollingJob = viewModelScope.launch {
            var cycle = 0
            while (true) {
                try {
                    val snapshot = withContext(Dispatchers.IO) {
                        val cpu = modules.getCpuInfo()
                        val bat = modules.getBatteryInfo()
                        val ram = modules.getRamInfo()
                        val zones = modules.getPhoneThermalZones(bat)
                        val net = modules.getNetworkInfo()
                        val disp = modules.getDisplayInfo()
                        val summary = modules.getDeviceSummary()
                        val hw = modules.getHardwareInfo(ramOverride = ram, batOverride = bat, dispOverride = disp)
                        val storage = if (cycle % 4 == 0) modules.getStorageInfo() else null
                        SnapshotBundle(summary, cpu, ram, bat, zones, net, disp, hw, storage)
                    }

                    _deviceSummary.value = snapshot.summary
                    _cpuInfo.value = snapshot.cpu
                    _ramInfo.value = snapshot.ram
                    _batteryInfo.value = snapshot.battery
                    _thermalZones.value = snapshot.thermalZones
                    _networkInfo.value = snapshot.network
                    _displayInfo.value = snapshot.display
                    _hardwareInfo.value = snapshot.hardware
                    if (snapshot.storage != null) {
                        _storageInfo.value = snapshot.storage
                    }

                    // Append genuinely observed samples ONLY
                    appendBounded(_cpuLoadHistory, snapshot.cpu.currentLoad.coerceIn(0f, 1f), 28)

                    if (snapshot.ram.totalBytes > 0L) {
                        val ramRatio = (snapshot.ram.usedBytes.toFloat() / snapshot.ram.totalBytes.toFloat()).coerceIn(0f, 1f)
                        appendBounded(_ramHistory, ramRatio, 28)
                    }

                    snapshot.battery.temperatureCelsius?.let { tempC ->
                        appendBounded(_batteryTempHistory, tempC, 28)
                    }
                    snapshot.battery.percentage?.let { pct ->
                        appendBounded(_batteryPercentHistory, pct.toFloat(), 28)
                    }
                    snapshot.battery.currentAmperageMa?.let { ma ->
                        appendBounded(_batteryCurrentHistory, ma.toFloat(), 28)
                    }

                    val netCombinedKbps = snapshot.network.downloadSpeedKbps + snapshot.network.uploadSpeedKbps
                    if (cycle > 0) {
                        appendBounded(_networkThroughputHistory, netCombinedKbps, 28)
                    }

                    cycle++
                } catch (_: Exception) {
                }
                delay(intervalMs)
            }
        }
    }

    private fun appendBounded(target: MutableStateFlow<List<Float>>, value: Float, limit: Int) {
        val list = target.value.toMutableList()
        list.add(value)
        if (list.size > limit) list.removeAt(0)
        target.value = list
    }

    // --- Navigation ---
    fun selectPrimaryTab(tab: PrimaryDestination) {
        _activeSubScreen.value = null
        _activePrimaryTab.value = tab
        if (tab != PrimaryDestination.OVERVIEW) {
            stopSensorLogging()
        }
    }

    fun openSubScreen(sub: SubDestination) {
        _activeSubScreen.value = sub
        if (sub == SubDestination.STORAGE_NETWORK) {
            refreshNow()
        }
    }

    fun navigateBack(): Boolean {
        if (_activeSubScreen.value != null) {
            stopSensorLogging()
            _activeSubScreen.value = null
            return true
        }
        if (_activePrimaryTab.value != PrimaryDestination.OVERVIEW) {
            _activePrimaryTab.value = PrimaryDestination.OVERVIEW
            return true
        }
        return false
    }

    fun refreshNow() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            withContext(Dispatchers.IO) {
                _deviceSummary.value = modules.getDeviceSummary()
                _osDetails.value = modules.getOsDetails()
                _cpuInfo.value = modules.getCpuInfo()
                _ramInfo.value = modules.getRamInfo()
                val bat = modules.getBatteryInfo()
                _batteryInfo.value = bat
                _thermalZones.value = modules.getPhoneThermalZones(bat)
                _storageInfo.value = modules.getStorageInfo()
                _networkInfo.value = modules.getNetworkInfo(forceRefresh = true)
                _displayInfo.value = modules.getDisplayInfo()
                _extendedDisplayInfo.value = capabilitiesProvider.getExtendedDisplayInfo()
                _sensorList.value = modules.getSensorList()
                _coreSystemMetrics.value = systemInfoProvider.getCoreMetrics()
            }
            delay(250)
            _isRefreshing.value = false
        }
    }

    // --- Preferences Updates ---
    fun setThemeMode(mode: ThemeModePreference) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setAccentPreset(preset: AccentPreset) {
        viewModelScope.launch { preferencesRepository.setAccentPreset(preset) }
    }

    fun setRefreshIntervalMs(intervalMs: Long) {
        viewModelScope.launch { preferencesRepository.setRefreshIntervalMs(intervalMs) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticsEnabled(enabled) }
    }

    fun setUseFahrenheit(useF: Boolean) {
        viewModelScope.launch { preferencesRepository.setUseFahrenheit(useF) }
    }

    // --- Benchmark Actions ---
    fun startBenchmarkTest() {
        viewModelScope.launch { benchmarkManager.runBenchmark() }
    }

    fun resetBenchmarkTest() {
        benchmarkManager.reset()
    }

    // --- Diagnostics Actions ---
    fun startDiagnostic(category: DiagnosticCategory) {
        viewModelScope.launch {
            when (category) {
                DiagnosticCategory.DISPLAY -> diagnosticsEngine.runDisplayCheckHeader()
                DiagnosticCategory.TOUCH -> diagnosticsEngine.startTouchTest()
                DiagnosticCategory.SENSORS -> diagnosticsEngine.runSensorsCheck()
                DiagnosticCategory.CAMERA -> diagnosticsEngine.runCameraCheck()
                DiagnosticCategory.MICROPHONE -> diagnosticsEngine.runMicrophoneTest()
                DiagnosticCategory.SPEAKER -> diagnosticsEngine.runSpeakerTest()
                DiagnosticCategory.VIBRATION -> diagnosticsEngine.runVibrationTest()
                DiagnosticCategory.NETWORK -> diagnosticsEngine.runNetworkCheck()
                DiagnosticCategory.BATTERY -> diagnosticsEngine.runBatteryCheck()
                DiagnosticCategory.STORAGE -> diagnosticsEngine.runStorageCheck()
            }
        }
    }

    fun completeInteractiveDiagnostic(category: DiagnosticCategory, passed: Boolean, summary: String, detail: String = "") {
        diagnosticsEngine.markInteractiveResult(category, passed, summary, detail)
    }

    fun resetDiagnostic(category: DiagnosticCategory) {
        diagnosticsEngine.resetItem(category)
    }

    fun resetAllDiagnostics() {
        diagnosticsEngine.resetAll()
    }

    // --- Sensor Lab ---
    fun startSensorLogging(sensorItem: SensorItem) {
        stopSensorLogging()
        currentActiveSensorObj = sensorItem
        _activeSensorId.value = sensorItem.id
        _isSensorPaused.value = false
        _liveSensorValues.value = emptyList()
        _sensorWaveHistory.value = emptyList()
        _sensorMultiAxisHistory.value = emptyList()
        _sensorSampleRateHz.value = 0f
        lastSensorEventNs = 0L
        lastSensorUiEmitNs = 0L

        registerSensorListener(sensorItem)
    }

    fun setSensorFastMode(fast: Boolean) {
        if (_sensorFastMode.value == fast) return
        _sensorFastMode.value = fast
        val active = currentActiveSensorObj
        if (active != null && !_isSensorPaused.value) {
            val sm = sensorManager
            val listener = sensorListener
            if (sm != null && listener != null) {
                try { sm.unregisterListener(listener) } catch (_: Throwable) {}
            }
            sensorListener = null
            lastSensorEventNs = 0L
            registerSensorListener(active)
        }
    }

    fun clearSensorHistory() {
        _sensorWaveHistory.value = emptyList()
        _sensorMultiAxisHistory.value = emptyList()
        _sensorSampleRateHz.value = 0f
        lastSensorEventNs = 0L
    }

    private fun registerSensorListener(sensorItem: SensorItem) {
        val sm = sensorManager ?: return
        val target = try { sm.getDefaultSensor(sensorItem.sensorType) } catch (_: Throwable) { null } ?: return
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val rawValues = event?.values ?: return
                if (_isSensorPaused.value || rawValues.isEmpty()) return

                // Measure real sampling frequency from hardware nanosecond timestamp
                val ts = event.timestamp
                if (lastSensorEventNs > 0L && ts > lastSensorEventNs) {
                    val deltaSec = (ts - lastSensorEventNs) / 1_000_000_000f
                    if (deltaSec in 0.001f..2f) {
                        val instHz = 1f / deltaSec
                        val prev = _sensorSampleRateHz.value
                        _sensorSampleRateHz.value = if (prev <= 0f) instHz else (prev * 0.78f + instHz * 0.22f)
                    }
                }
                lastSensorEventNs = ts

                // Throttle UI history pushes (~33 Hz max) to keep Compose smooth
                if (lastSensorUiEmitNs > 0L && (ts - lastSensorUiEmitNs) < 30_000_000L && ts > lastSensorUiEmitNs) {
                    return
                }
                lastSensorUiEmitNs = ts

                val values = rawValues.toList()
                val finiteFrame = values.take(4).map { if (it.isFinite()) it else 0f }
                _liveSensorValues.value = values

                val primary = values.firstOrNull()?.takeIf { it.isFinite() }
                if (primary != null) {
                    appendBounded(_sensorWaveHistory, primary, 60)
                }

                val multiList = _sensorMultiAxisHistory.value.toMutableList()
                multiList.add(finiteFrame)
                if (multiList.size > 60) multiList.removeAt(0)
                _sensorMultiAxisHistory.value = multiList
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        // SENSOR_DELAY_GAME (~50 Hz) stays strictly under Android 12+ 200 Hz permission limit
        val delayMode = if (_sensorFastMode.value) SensorManager.SENSOR_DELAY_GAME else SensorManager.SENSOR_DELAY_UI
        val registered = try {
            sm.registerListener(listener, target, delayMode)
        } catch (_: Throwable) {
            false
        }
        if (registered) {
            sensorListener = listener
        }
    }

    fun toggleSensorPause() {
        val newPaused = !_isSensorPaused.value
        _isSensorPaused.value = newPaused
        val sm = sensorManager
        val listener = sensorListener
        if (newPaused) {
            if (sm != null && listener != null) {
                try { sm.unregisterListener(listener) } catch (_: Throwable) {}
            }
            sensorListener = null
        } else {
            lastSensorEventNs = 0L
            currentActiveSensorObj?.let { registerSensorListener(it) }
        }
    }

    fun stopSensorLogging() {
        _activeSensorId.value = null
        _isSensorPaused.value = false
        currentActiveSensorObj = null
        _sensorSampleRateHz.value = 0f
        lastSensorEventNs = 0L
        lastSensorUiEmitNs = 0L
        val sm = sensorManager
        val listener = sensorListener
        if (sm != null && listener != null) {
            try { sm.unregisterListener(listener) } catch (_: Throwable) {}
        }
        sensorListener = null
    }

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
        stopSensorLogging()
        modules.release()
    }
}

private data class SnapshotBundle(
    val summary: DeviceSummary,
    val cpu: CpuInfo,
    val ram: RamInfo,
    val battery: BatteryInfo,
    val thermalZones: PhoneThermalZones,
    val network: NetworkInfo,
    val display: DisplayInfo,
    val hardware: HardwareInfo,
    val storage: StorageInfo?
)
