package com.example.device

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlin.system.measureTimeMillis

enum class BenchmarkStatus {
    IDLE, RUNNING, COMPLETED, ERROR
}

data class BenchmarkRunRecord(
    val id: Long,
    val timestampLabel: String,
    val overallScore: Int,
    val cpuScore: Int,
    val ramScore: Int,
    val storageScore: Int,
    val cpuSpeedKops: Double,
    val ramSpeedMbs: Double,
    val storageSpeedMbs: Double,
    val durationMs: Long
)

data class BenchmarkState(
    val status: BenchmarkStatus = BenchmarkStatus.IDLE,
    val progress: Float = 0f,
    val currentTestName: String = "",
    val logs: List<String> = emptyList(),
    val cpuScore: Int = 0,
    val ramScore: Int = 0,
    val storageScore: Int = 0,
    val cpuSpeedOps: Double = 0.0,
    val ramSpeedMbs: Double = 0.0,
    val storageSpeedMbs: Double = 0.0,
    val overallScore: Int = 0,
    val errorMessage: String? = null,
    val history: List<BenchmarkRunRecord> = emptyList()
)

class BenchmarkManager(private val context: Context) {

    private val _state = MutableStateFlow(BenchmarkState())
    val state = _state.asStateFlow()

    fun reset() {
        val currentHistory = _state.value.history
        _state.value = BenchmarkState(history = currentHistory)
    }

    suspend fun runBenchmark() {
        if (_state.value.status == BenchmarkStatus.RUNNING) return

        val existingHistory = _state.value.history
        val totalStartMs = System.currentTimeMillis()
        _state.value = BenchmarkState(
            status = BenchmarkStatus.RUNNING,
            progress = 0.04f,
            currentTestName = "Initializing compute workers",
            logs = listOf(
                "INIT  Preparing multi-thread SHA-256 & FPU compute suite",
                "INFO  Target workers: ${Runtime.getRuntime().availableProcessors().coerceIn(2, 8)}"
            ),
            history = existingHistory
        )
        delay(350)

        try {
            // 1. Multi-thread CPU Benchmark
            addLog("STEP  Running CPU integer/crypto & FPU pass...")
            updateProgress(0.14f, "CPU Compute & Cryptography")

            var cpuOps = 0.0
            val cpuTime = measureTimeMillis {
                cpuOps = runCpuStressTest()
            }.coerceAtLeast(1L)

            val cpuOpsPerSec = cpuOps / (cpuTime / 1000.0)
            val rawCpuScore = (cpuOpsPerSec / 14.0).toInt().coerceIn(50, 99999)
            addLog(String.format(Locale.getDefault(), "DONE  CPU: %d ms | %.1f kOps/s | Index %d", cpuTime, cpuOpsPerSec / 1000.0, rawCpuScore))

            _state.value = _state.value.copy(
                cpuScore = rawCpuScore,
                cpuSpeedOps = cpuOpsPerSec,
                progress = 0.42f
            )
            delay(250)

            // 2. RAM Bandwidth Benchmark
            addLog("STEP  Running 8 MB memory buffer copy & XOR scan...")
            updateProgress(0.48f, "Memory Copy Bandwidth")

            var ramSpeed = 0.0
            val ramTime = measureTimeMillis {
                ramSpeed = runRamReadWriteTest()
            }.coerceAtLeast(1L)

            val rawRamScore = (ramSpeed * 0.85).toInt().coerceIn(50, 99999)
            addLog(String.format(Locale.getDefault(), "DONE  RAM: %d ms | %.1f MB/s | Index %d", ramTime, ramSpeed, rawRamScore))

            _state.value = _state.value.copy(
                ramScore = rawRamScore,
                ramSpeedMbs = ramSpeed,
                progress = 0.72f
            )
            delay(250)

            // 3. Local Cache Storage Sequential I/O Benchmark
            addLog("STEP  Running 5 MB sequential cache write/read I/O...")
            updateProgress(0.78f, "Sequential Storage I/O")

            var storageSpeed = 0.0
            val storageTime = measureTimeMillis {
                storageSpeed = runStorageReadWriteTest()
            }.coerceAtLeast(1L)

            val rawStorageScore = (storageSpeed * 8.0).toInt().coerceIn(50, 99999)
            addLog(String.format(Locale.getDefault(), "DONE  I/O: %d ms | %.1f MB/s | Index %d", storageTime, storageSpeed, rawStorageScore))

            updateProgress(0.96f, "Finalizing benchmark indices")
            delay(200)

            val finalOverall = ((rawCpuScore * 0.5) + (rawRamScore * 0.3) + (rawStorageScore * 0.2)).toInt()
            val totalDurationMs = System.currentTimeMillis() - totalStartMs
            val timeLabel = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

            val record = BenchmarkRunRecord(
                id = System.currentTimeMillis(),
                timestampLabel = timeLabel,
                overallScore = finalOverall,
                cpuScore = rawCpuScore,
                ramScore = rawRamScore,
                storageScore = rawStorageScore,
                cpuSpeedKops = cpuOpsPerSec / 1000.0,
                ramSpeedMbs = ramSpeed,
                storageSpeedMbs = storageSpeed,
                durationMs = totalDurationMs
            )

            addLog("PASS  Composite Index: $finalOverall (${totalDurationMs} ms total)")

            _state.value = _state.value.copy(
                status = BenchmarkStatus.COMPLETED,
                progress = 1.0f,
                currentTestName = "Suite Complete",
                overallScore = finalOverall,
                history = (listOf(record) + existingHistory).take(12)
            )
        } catch (e: Exception) {
            addLog("ERR   Benchmark interrupted: ${e.message ?: "Unknown I/O error"}")
            _state.value = _state.value.copy(
                status = BenchmarkStatus.ERROR,
                currentTestName = "Benchmark Failed",
                errorMessage = e.message ?: "Execution failed"
            )
        }
    }

    private fun addLog(message: String) {
        _state.value = _state.value.copy(logs = _state.value.logs + message)
    }

    private fun updateProgress(progress: Float, currentTestName: String) {
        _state.value = _state.value.copy(progress = progress, currentTestName = currentTestName)
    }

    private suspend fun runCpuStressTest(): Double = withContext(Dispatchers.Default) {
        val workers = Runtime.getRuntime().availableProcessors().coerceIn(2, 6)
        val jobs = List(workers) { workerIndex ->
            async {
                val digest = MessageDigest.getInstance("SHA-256")
                var localOps = 0
                val seed = "DeviceInspectorComputePass-$workerIndex-"
                for (i in 0 until 85_000) {
                    val hashed = digest.digest((seed + i).toByteArray())
                    val fpu = sin(i.toDouble()) * cos(hashed[0].toDouble())
                    if (fpu != 999.0) {
                        localOps++
                    }
                }
                localOps.toDouble()
            }
        }
        jobs.awaitAll().sum()
    }

    private suspend fun runRamReadWriteTest(): Double = withContext(Dispatchers.Default) {
        val sizeBytes = 8 * 1024 * 1024
        val array1 = ByteArray(sizeBytes)
        val array2 = ByteArray(sizeBytes)
        Random.nextBytes(array1)

        var totalBytesMoved = 0L
        var checksum = 0
        val durationMs = measureTimeMillis {
            for (cycle in 0 until 14) {
                System.arraycopy(array1, 0, array2, 0, sizeBytes)
                var i = 0
                while (i < sizeBytes) {
                    checksum = checksum xor array2[i].toInt()
                    i += 256
                }
                totalBytesMoved += (sizeBytes * 2L)
            }
        }.coerceAtLeast(1L)

        // Prevent dead-code elimination by referencing checksum
        if (checksum == Int.MIN_VALUE) totalBytesMoved++
        val seconds = durationMs / 1000.0
        (totalBytesMoved / (1024.0 * 1024.0)) / seconds
    }

    private suspend fun runStorageReadWriteTest(): Double = withContext(Dispatchers.IO) {
        val cacheFile = File(context.cacheDir, "inspector_io_bench.tmp")
        val size = 5 * 1024 * 1024
        val data = ByteArray(size)
        Random.nextBytes(data)

        try {
            val timeWrite = measureTimeMillis {
                cacheFile.outputStream().use { stream ->
                    stream.write(data)
                    stream.fd.sync()
                }
            }
            val readBuffer: ByteArray
            val timeRead = measureTimeMillis {
                readBuffer = cacheFile.readBytes()
            }
            if (readBuffer.size != size) {
                throw IllegalStateException("Verified byte length mismatch during storage read")
            }
            val totalSec = ((timeWrite + timeRead).coerceAtLeast(1L)) / 1000.0
            val totalMb = (size * 2.0) / (1024.0 * 1024.0)
            totalMb / totalSec
        } finally {
            if (cacheFile.exists()) {
                cacheFile.delete()
            }
        }
    }
}
