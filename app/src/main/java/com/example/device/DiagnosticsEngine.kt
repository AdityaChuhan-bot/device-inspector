package com.example.device

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.PI
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt

enum class DiagnosticCategory(
    val title: String,
    val purpose: String,
    val instructions: String,
    val isInteractive: Boolean
) {
    DISPLAY(
        title = "Display",
        purpose = "Inspect panel uniformity, dead/stuck subpixels, and verified refresh mode.",
        instructions = "Tap Start to cycle RGB, white, and black test fields; tap screen to advance.",
        isInteractive = true
    ),
    TOUCH(
        title = "Touch",
        purpose = "Verify digitizer touch accuracy across screen edges and center grid.",
        instructions = "Tap Start and touch all 16 grid cells until every cell registers.",
        isInteractive = true
    ),
    SENSORS(
        title = "Sensors",
        purpose = "Confirm live hardware event delivery from registered motion/environment sensors.",
        instructions = "Keep device still or gently tilt for 2 seconds while events are captured.",
        isInteractive = false
    ),
    CAMERA(
        title = "Camera",
        purpose = "Probe Camera2 subsystem enumeration and sensor characteristics without capture.",
        instructions = "Tap Start to verify all physical camera IDs and characteristics respond.",
        isInteractive = false
    ),
    MICROPHONE(
        title = "Microphone",
        purpose = "Measure live audio input RMS level using the primary microphone.",
        instructions = "Grant microphone permission when prompted, then speak softly near the device.",
        isInteractive = true
    ),
    SPEAKER(
        title = "Speaker",
        purpose = "Generate a clean dual-tone test chime to verify earpiece/loudspeaker output.",
        instructions = "Ensure media volume is raised, tap Start, and confirm whether the tone is audible.",
        isInteractive = true
    ),
    VIBRATION(
        title = "Vibration",
        purpose = "Check hardware haptic actuator presence and trigger a double pulse waveform.",
        instructions = "Hold the device and tap Start, then confirm whether you felt two crisp pulses.",
        isInteractive = true
    ),
    NETWORK(
        title = "Network",
        purpose = "Verify active transport capabilities and real TCP handshake latency to DNS.",
        instructions = "Ensure Wi-Fi or cellular is enabled, then tap Start to measure real reachability.",
        isInteractive = false
    ),
    BATTERY(
        title = "Battery",
        purpose = "Validate BatteryManager intents for health state, voltage bounds, and thermal safety.",
        instructions = "Tap Start to run battery telemetry integrity checks.",
        isInteractive = false
    ),
    STORAGE(
        title = "Storage",
        purpose = "Verify mounted partition capacity and write/read/checksum integrity in app cache.",
        instructions = "Tap Start to write, verify, and remove a 512 KB integrity payload.",
        isInteractive = false
    )
}

enum class DiagnosticItemStatus {
    IDLE,
    RUNNING,
    AWAITING_CONFIRMATION,
    PASSED,
    WARNING,
    FAILED,
    UNAVAILABLE
}

data class DiagnosticItemState(
    val category: DiagnosticCategory,
    val status: DiagnosticItemStatus = DiagnosticItemStatus.IDLE,
    val resultSummary: String = "Not yet run",
    val detailText: String = "",
    val liveMicLevelDb: Float = -60f
)

class DiagnosticsEngine(
    private val context: Context,
    private val modules: DeviceModules,
    private val capabilitiesProvider: HardwareCapabilitiesProvider
) {
    private val _items = MutableStateFlow(
        DiagnosticCategory.entries.map { DiagnosticItemState(category = it) }
    )
    val items = _items.asStateFlow()

    private fun updateItem(category: DiagnosticCategory, transform: (DiagnosticItemState) -> DiagnosticItemState) {
        _items.value = _items.value.map { if (it.category == category) transform(it) else it }
    }

    fun resetItem(category: DiagnosticCategory) {
        updateItem(category) {
            DiagnosticItemState(category = category)
        }
    }

    fun resetAll() {
        _items.value = DiagnosticCategory.entries.map { DiagnosticItemState(category = it) }
    }

    fun markInteractiveResult(category: DiagnosticCategory, passed: Boolean, summary: String, detail: String = "") {
        updateItem(category) {
            it.copy(
                status = if (passed) DiagnosticItemStatus.PASSED else DiagnosticItemStatus.FAILED,
                resultSummary = summary,
                detailText = detail
            )
        }
    }

    suspend fun runDisplayCheckHeader() {
        val disp = capabilitiesProvider.getExtendedDisplayInfo()
        updateItem(DiagnosticCategory.DISPLAY) {
            it.copy(
                status = DiagnosticItemStatus.RUNNING,
                resultSummary = "Inspecting ${disp.resolution} @ ${disp.refreshRateHz.toInt()} Hz",
                detailText = "Cycle all color screens and confirm panel uniformity."
            )
        }
    }

    fun startTouchTest() {
        updateItem(DiagnosticCategory.TOUCH) {
            it.copy(
                status = DiagnosticItemStatus.RUNNING,
                resultSummary = "Interactive grid open (0/16 touched)",
                detailText = "Touch all grid cells to validate digitizer responsiveness."
            )
        }
    }

    suspend fun runSensorsCheck() {
        updateItem(DiagnosticCategory.SENSORS) {
            it.copy(status = DiagnosticItemStatus.RUNNING, resultSummary = "Probing SensorManager event delivery...")
        }
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        if (sm == null) {
            updateItem(DiagnosticCategory.SENSORS) {
                it.copy(status = DiagnosticItemStatus.UNAVAILABLE, resultSummary = "SensorManager unavailable")
            }
            return
        }

        val candidates = listOf(
            Sensor.TYPE_ACCELEROMETER to "Accelerometer",
            Sensor.TYPE_GYROSCOPE to "Gyroscope",
            Sensor.TYPE_MAGNETIC_FIELD to "Magnetometer",
            Sensor.TYPE_LIGHT to "Ambient Light"
        )
        val totalRegistered = sm.getSensorList(Sensor.TYPE_ALL).size
        val verifiedNames = mutableListOf<String>()
        val silentNames = mutableListOf<String>()

        val mainHandler = Handler(Looper.getMainLooper())
        withContext(Dispatchers.Main.immediate) {
            for ((type, label) in candidates) {
                val sensor = try { sm.getDefaultSensor(type) } catch (_: Throwable) { null } ?: continue
                val received = withTimeoutOrNull(750L) {
                    suspendCancellableCoroutine { cont ->
                        val completed = AtomicBoolean(false)
                        val listener = object : SensorEventListener {
                            override fun onSensorChanged(event: SensorEvent?) {
                                try { sm.unregisterListener(this) } catch (_: Throwable) {}
                                if (completed.compareAndSet(false, true) && cont.isActive) {
                                    cont.resume(true)
                                }
                            }
                            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                        }
                        val ok = try {
                            // SENSOR_DELAY_GAME (~50 Hz) avoids Android 12+ SecurityException thrown by
                            // SENSOR_DELAY_FASTEST (>200 Hz) without HIGH_SAMPLING_RATE_SENSORS permission.
                            sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME, mainHandler)
                        } catch (_: Throwable) {
                            false
                        }
                        if (!ok && completed.compareAndSet(false, true) && cont.isActive) {
                            cont.resume(false)
                        }
                        cont.invokeOnCancellation {
                            try { sm.unregisterListener(listener) } catch (_: Throwable) {}
                        }
                    }
                } ?: false
                if (received) verifiedNames.add(label) else silentNames.add(label)
            }
        }

        val finalStatus = when {
            totalRegistered == 0 -> DiagnosticItemStatus.UNAVAILABLE
            verifiedNames.isNotEmpty() -> DiagnosticItemStatus.PASSED
            else -> DiagnosticItemStatus.WARNING
        }
        updateItem(DiagnosticCategory.SENSORS) {
            it.copy(
                status = finalStatus,
                resultSummary = "$totalRegistered hardware/virtual sensors enumerated · ${verifiedNames.size} live verified",
                detailText = buildString {
                    if (verifiedNames.isNotEmpty()) append("Active event stream: ${verifiedNames.joinToString(", ")}. ")
                    if (silentNames.isNotEmpty()) append("No event within 750ms: ${silentNames.joinToString(", ")}.")
                }
            )
        }
    }

    suspend fun runCameraCheck() {
        updateItem(DiagnosticCategory.CAMERA) {
            it.copy(status = DiagnosticItemStatus.RUNNING, resultSummary = "Querying Camera2 service...")
        }
        val cams = withContext(Dispatchers.IO) { capabilitiesProvider.getCameraModules() }
        if (cams.isEmpty()) {
            val hasCameraSystem = try {
                (context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager)?.cameraIdList?.isNotEmpty() == true
            } catch (_: Throwable) { false }
            updateItem(DiagnosticCategory.CAMERA) {
                it.copy(
                    status = if (hasCameraSystem) DiagnosticItemStatus.WARNING else DiagnosticItemStatus.UNAVAILABLE,
                    resultSummary = if (hasCameraSystem) "Camera characteristics restricted" else "No camera modules reported"
                )
            }
        } else {
            val virtualCount = cams.count { it.lensKind == CameraLensKind.LOGICAL_VIRTUAL }
            val uniquePhysicalCount = cams.count {
                it.lensKind != CameraLensKind.LOGICAL_VIRTUAL && it.duplicateOfCameraId == null
            }
            val aliasCount = cams.count { it.duplicateOfCameraId != null }
            val summaryHeader = buildString {
                append("$uniquePhysicalCount physical sensor(s)")
                if (virtualCount > 0) append(" · $virtualCount virtual/logical")
                if (aliasCount > 0) append(" · $aliasCount alias")
            }
            val summary = cams.joinToString(" · ") { cam ->
                val mpDisplay = when {
                    cam.unbinnedMaxMegapixelsVal != null ->
                        String.format(Locale.getDefault(), "%.1f MP max (%s default)", cam.unbinnedMaxMegapixelsVal, cam.megapixels)
                    cam.outputClassification == CameraOutputClassification.BINNED_SUSPECTED ->
                        "${cam.megapixels} [likely binned]"
                    cam.outputClassification == CameraOutputClassification.VIRTUAL_LOGICAL ->
                        "${cam.megapixels} [virtual]"
                    else -> cam.megapixels
                }
                "${cam.lensRole} (ID ${cam.id}): $mpDisplay"
            }
            updateItem(DiagnosticCategory.CAMERA) {
                it.copy(
                    status = DiagnosticItemStatus.PASSED,
                    resultSummary = summaryHeader,
                    detailText = summary
                )
            }
        }
    }

    suspend fun runSpeakerTest() {
        updateItem(DiagnosticCategory.SPEAKER) {
            it.copy(status = DiagnosticItemStatus.RUNNING, resultSummary = "Playing 440 Hz -> 880 Hz chime...")
        }
        val played = withContext(Dispatchers.Default) {
            try {
                val sampleRate = 22050
                val durationSamples = sampleRate / 2 // 0.5s total
                val pcm = ShortArray(durationSamples)
                for (i in pcm.indices) {
                    val freq = if (i < durationSamples / 2) 440.0 else 880.0
                    val env = when {
                        i < 400 -> i / 400.0
                        i > durationSamples - 400 -> (durationSamples - i) / 400.0
                        else -> 1.0
                    }
                    val sample = sin(2.0 * PI * freq * i / sampleRate) * 0.35 * env
                    pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
                val bufSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(pcm.size * 2)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                delay(560)
                track.stop()
                track.release()
                true
            } catch (_: Throwable) {
                false
            }
        }

        if (played) {
            updateItem(DiagnosticCategory.SPEAKER) {
                it.copy(
                    status = DiagnosticItemStatus.AWAITING_CONFIRMATION,
                    resultSummary = "AudioTrack chime completed — confirm output",
                    detailText = "Did you hear the two-tone chime clearly?"
                )
            }
        } else {
            updateItem(DiagnosticCategory.SPEAKER) {
                it.copy(
                    status = DiagnosticItemStatus.UNAVAILABLE,
                    resultSummary = "Audio output hardware unavailable in this environment"
                )
            }
        }
    }

    @android.annotation.SuppressLint("MissingPermission")
    suspend fun runMicrophoneTest() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            updateItem(DiagnosticCategory.MICROPHONE) {
                it.copy(
                    status = DiagnosticItemStatus.WARNING,
                    resultSummary = "Microphone permission not granted",
                    detailText = "Allow RECORD_AUDIO to capture a 2.5-second live RMS level check."
                )
            }
            return
        }

        updateItem(DiagnosticCategory.MICROPHONE) {
            it.copy(status = DiagnosticItemStatus.RUNNING, resultSummary = "Sampling live microphone RMS...", liveMicLevelDb = -60f)
        }

        val result = withContext(Dispatchers.IO) {
            val sampleRate = 16000
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuf <= 0) return@withContext null

            var recorder: AudioRecord? = null
            try {
                recorder = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf * 2
                )
                if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                    return@withContext null
                }
                recorder.startRecording()
                val buf = ShortArray(minBuf / 2)
                var peakDb = -60f
                var samplesCaptured = 0L
                val endTime = System.currentTimeMillis() + 2400L

                while (System.currentTimeMillis() < endTime) {
                    val read = recorder.read(buf, 0, buf.size)
                    if (read > 0) {
                        samplesCaptured += read
                        var sumSq = 0.0
                        for (i in 0 until read) {
                            val norm = buf[i].toDouble() / Short.MAX_VALUE.toDouble()
                            sumSq += norm * norm
                        }
                        val rms = sqrt(sumSq / read).coerceAtLeast(1e-5)
                        val db = (20.0 * log10(rms)).toFloat().coerceIn(-60f, 0f)
                        if (db > peakDb) peakDb = db
                        updateItem(DiagnosticCategory.MICROPHONE) {
                            it.copy(liveMicLevelDb = db)
                        }
                    }
                    delay(80)
                }
                recorder.stop()
                Pair(samplesCaptured, peakDb)
            } catch (_: Throwable) {
                null
            } finally {
                try { recorder?.release() } catch (_: Throwable) {}
            }
        }

        if (result == null || result.first == 0L) {
            updateItem(DiagnosticCategory.MICROPHONE) {
                it.copy(
                    status = DiagnosticItemStatus.UNAVAILABLE,
                    resultSummary = "AudioRecord hardware unavailable or busy"
                )
            }
        } else {
            updateItem(DiagnosticCategory.MICROPHONE) {
                it.copy(
                    status = DiagnosticItemStatus.PASSED,
                    resultSummary = String.format(Locale.getDefault(), "Captured %d PCM samples · Peak %.1f dBFS", result.first, result.second),
                    detailText = "Microphone hardware initialized and returned live PCM frames.",
                    liveMicLevelDb = result.second
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    fun runVibrationTest() {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

        if (vibrator == null || !vibrator.hasVibrator()) {
            updateItem(DiagnosticCategory.VIBRATION) {
                it.copy(
                    status = DiagnosticItemStatus.UNAVAILABLE,
                    resultSummary = "No vibration motor reported on this device"
                )
            }
            return
        }

        try {
            val pattern = longArrayOf(0, 120, 100, 140)
            val amplitudes = intArrayOf(0, 200, 0, 255)
            val effect = if (vibrator.hasAmplitudeControl()) {
                VibrationEffect.createWaveform(pattern, amplitudes, -1)
            } else {
                VibrationEffect.createWaveform(pattern, -1)
            }
            vibrator.vibrate(effect)
            updateItem(DiagnosticCategory.VIBRATION) {
                it.copy(
                    status = DiagnosticItemStatus.AWAITING_CONFIRMATION,
                    resultSummary = "Double pulse triggered — confirm haptic output",
                    detailText = "Amplitude control: ${if (vibrator.hasAmplitudeControl()) "Supported" else "Fixed"}. Did you feel 2 pulses?"
                )
            }
        } catch (e: Exception) {
            updateItem(DiagnosticCategory.VIBRATION) {
                it.copy(
                    status = DiagnosticItemStatus.FAILED,
                    resultSummary = "Vibration trigger failed: ${e.message ?: "Error"}"
                )
            }
        }
    }

    suspend fun runNetworkCheck() {
        updateItem(DiagnosticCategory.NETWORK) {
            it.copy(status = DiagnosticItemStatus.RUNNING, resultSummary = "Checking ConnectivityManager & TCP handshake...")
        }
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val net = cm?.activeNetwork
        val caps = if (net != null) cm.getNetworkCapabilities(net) else null

        if (caps == null || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            updateItem(DiagnosticCategory.NETWORK) {
                it.copy(
                    status = DiagnosticItemStatus.FAILED,
                    resultSummary = "No active network transport with internet capability"
                )
            }
            return
        }

        val tcpResult = withContext(Dispatchers.IO) {
            val hosts = listOf(
                "1.1.1.1:443" to byteArrayOf(1, 1, 1, 1),
                "8.8.8.8:443" to byteArrayOf(8, 8, 8, 8)
            )
            var bestMs: Long? = null
            var reachedHost = ""
            for ((label, ipBytes) in hosts) {
                try {
                    val start = System.currentTimeMillis()
                    Socket().use { sock ->
                        val addr = InetAddress.getByAddress(ipBytes)
                        sock.connect(InetSocketAddress(addr, 443), 2000)
                    }
                    val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                    bestMs = elapsed
                    reachedHost = label
                    break
                } catch (_: Throwable) {
                }
            }
            bestMs?.let { it to reachedHost }
        }

        val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        if (tcpResult != null) {
            updateItem(DiagnosticCategory.NETWORK) {
                it.copy(
                    status = DiagnosticItemStatus.PASSED,
                    resultSummary = "TCP handshake ${tcpResult.first} ms (${tcpResult.second})",
                    detailText = "OS Validated: $validated · Transport active"
                )
            }
        } else {
            updateItem(DiagnosticCategory.NETWORK) {
                it.copy(
                    status = DiagnosticItemStatus.WARNING,
                    resultSummary = "Local transport active; external TCP:443 timed out or blocked",
                    detailText = "OS Validated: $validated"
                )
            }
        }
    }

    suspend fun runBatteryCheck() {
        updateItem(DiagnosticCategory.BATTERY) {
            it.copy(status = DiagnosticItemStatus.RUNNING, resultSummary = "Inspecting BatteryManager telemetry...")
        }
        delay(220)
        val bat = withContext(Dispatchers.IO) { modules.getBatteryInfo() }
        val tempOk = bat.temperatureCelsius == null || bat.temperatureCelsius in 0f..45f
        val healthOk = bat.healthStatus == "Good" || bat.healthStatus == "Unavailable"
        val status = when {
            bat.percentage == null && bat.voltageMillivolts == null -> DiagnosticItemStatus.UNAVAILABLE
            tempOk && healthOk -> DiagnosticItemStatus.PASSED
            else -> DiagnosticItemStatus.WARNING
        }
        val pctStr = bat.percentage?.let { "$it%" } ?: "N/A"
        val voltStr = bat.voltageVolts?.let { String.format(Locale.getDefault(), "%.2fV", it) } ?: "N/A"
        val tempStr = bat.temperatureCelsius?.let { String.format(Locale.getDefault(), "%.1f°C", it) } ?: "N/A"
        updateItem(DiagnosticCategory.BATTERY) {
            it.copy(
                status = status,
                resultSummary = "Charge $pctStr · $voltStr · $tempStr (${bat.healthStatus})",
                detailText = "Source: ${bat.powerSource} · Status: ${bat.chargingStatus}"
            )
        }
    }

    suspend fun runStorageCheck() {
        updateItem(DiagnosticCategory.STORAGE) {
            it.copy(status = DiagnosticItemStatus.RUNNING, resultSummary = "Testing partition StatFs & 512 KB cache checksum...")
        }
        val result = withContext(Dispatchers.IO) {
            val testFile = File(context.cacheDir, "diag_storage_verify.tmp")
            try {
                val stat = StatFs(Environment.getDataDirectory().path)
                val free = stat.availableBytes
                val payload = ByteArray(512 * 1024) { (it % 251).toByte() }
                testFile.writeBytes(payload)
                val readBack = testFile.readBytes()
                val matches = readBack.contentEquals(payload)
                Pair(matches, free)
            } catch (_: Throwable) {
                Pair(false, 0L)
            } finally {
                if (testFile.exists()) testFile.delete()
            }
        }
        updateItem(DiagnosticCategory.STORAGE) {
            it.copy(
                status = if (result.first) DiagnosticItemStatus.PASSED else DiagnosticItemStatus.FAILED,
                resultSummary = if (result.first) {
                    "512 KB R/W checksum verified · ${formatBytes(result.second)} free"
                } else {
                    "Storage write/verify failed"
                }
            )
        }
    }
}
