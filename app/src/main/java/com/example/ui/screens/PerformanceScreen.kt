package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.device.BenchmarkRunRecord
import com.example.device.BenchmarkState
import com.example.device.BenchmarkStatus
import com.example.ui.components.ArcGauge
import com.example.ui.components.PrecisionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecRow
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetryStatus
import com.example.ui.theme.InspectorTheme
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale

@Composable
fun PerformanceScreen(
    benchmarkState: BenchmarkState,
    hapticsEnabled: Boolean,
    onStartBenchmark: () -> Unit,
    onResetBenchmark: () -> Unit
) {
    val colors = InspectorTheme.colors
    val isRunning = benchmarkState.status == BenchmarkStatus.RUNNING

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("performance_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Performance Center",
                subtitle = "On-device CPU, Memory & Storage I/O benchmarking"
            )
        }

        // Control & Composite Score Hero
        item {
            PrecisionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArcGauge(
                        progress = when (benchmarkState.status) {
                            BenchmarkStatus.RUNNING -> benchmarkState.progress
                            BenchmarkStatus.COMPLETED -> (benchmarkState.overallScore / 4000f).coerceIn(0.12f, 1f)
                            else -> 0f
                        },
                        valueText = if (benchmarkState.overallScore > 0) benchmarkState.overallScore.toString() else "—",
                        unitText = if (isRunning) "${(benchmarkState.progress * 100).toInt()}%" else "INDEX",
                        label = "COMPOSITE",
                        size = 114.dp,
                        strokeWidth = 7.dp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(
                            label = benchmarkState.status.name,
                            status = when (benchmarkState.status) {
                                BenchmarkStatus.RUNNING -> TelemetryStatus.CALCULATED
                                BenchmarkStatus.COMPLETED -> TelemetryStatus.OPTIMAL
                                BenchmarkStatus.ERROR -> TelemetryStatus.ERROR
                                BenchmarkStatus.IDLE -> TelemetryStatus.UNAVAILABLE
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (benchmarkState.currentTestName.isNotBlank()) {
                                benchmarkState.currentTestName
                            } else {
                                "Ready to benchmark CPU, RAM & Storage"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Measures multi-core SHA-256/FPU ops, 8 MB memory buffer copy, and 5 MB local cache I/O.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }

                if (isRunning) {
                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { benchmarkState.progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = colors.accent,
                        trackColor = colors.surfaceElevated
                    )
                }

                if (!benchmarkState.errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Error: ${benchmarkState.errorMessage}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onStartBenchmark,
                        enabled = !isRunning,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("start_benchmark_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isRunning) "Running..." else if (benchmarkState.status == BenchmarkStatus.COMPLETED) "Run Again" else "Start Benchmark",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (benchmarkState.status == BenchmarkStatus.COMPLETED || benchmarkState.status == BenchmarkStatus.ERROR) {
                        OutlinedButton(
                            onClick = onResetBenchmark,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reset_benchmark_button"),
                            border = BorderStroke(1.dp, colors.border),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Clear", color = colors.textPrimary)
                        }
                    }
                }
            }
        }

        // Breakdown Results
        if (benchmarkState.cpuScore > 0 || benchmarkState.ramScore > 0 || benchmarkState.storageScore > 0) {
            item {
                PrecisionCard {
                    SectionHeader(
                        title = "Subsystem Breakdown",
                        subtitle = "Measured throughput & weighted compute indices"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SpecRow(
                        label = "CPU Multi-Core Compute",
                        value = String.format(
                            Locale.getDefault(),
                            "%d pts (%.1f kOps/s)",
                            benchmarkState.cpuScore,
                            benchmarkState.cpuSpeedOps / 1000.0
                        ),
                        hapticsEnabled = hapticsEnabled
                    )
                    SpecRow(
                        label = "RAM Copy Bandwidth",
                        value = String.format(
                            Locale.getDefault(),
                            "%d pts (%.1f MB/s)",
                            benchmarkState.ramScore,
                            benchmarkState.ramSpeedMbs
                        ),
                        hapticsEnabled = hapticsEnabled
                    )
                    SpecRow(
                        label = "Storage Cache Sequential I/O",
                        value = String.format(
                            Locale.getDefault(),
                            "%d pts (%.1f MB/s)",
                            benchmarkState.storageScore,
                            benchmarkState.storageSpeedMbs
                        ),
                        hapticsEnabled = hapticsEnabled,
                        showDivider = false
                    )
                }
            }
        }

        // Live / Completed Execution Console Log
        if (benchmarkState.logs.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceSecondary,
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "EXECUTION LOG",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        benchmarkState.logs.forEach { line ->
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFamily
                                ),
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                        }
                    }
                }
            }
        }

        // Same-Device Run History & Comparison
        item {
            SectionHeader(
                title = "Run History",
                subtitle = if (benchmarkState.history.isEmpty()) {
                    "Complete a benchmark run to track same-device consistency"
                } else {
                    "Comparing ${benchmarkState.history.size} recorded run(s) on this device"
                }
            )
        }

        if (benchmarkState.history.size >= 2) {
            item {
                PrecisionCard {
                    Text(
                        text = "COMPOSITE INDEX TREND (OLDEST -> LATEST)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    BenchmarkHistoryChart(records = benchmarkState.history.reversed())
                }
            }
        }

        itemsIndexed(benchmarkState.history, key = { _, item -> item.id }) { index, run ->
            val previous = benchmarkState.history.getOrNull(index + 1)
            val deltaPct = if (previous != null && previous.overallScore > 0) {
                ((run.overallScore - previous.overallScore).toFloat() / previous.overallScore.toFloat()) * 100f
            } else null

            PrecisionCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Run at ${run.timestampLabel} (${run.durationMs} ms)",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = String.format(
                                Locale.getDefault(),
                                "CPU %d · RAM %d · I/O %d",
                                run.cpuScore,
                                run.ramScore,
                                run.storageScore
                            ),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = colors.textSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = run.overallScore.toString(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.accent
                        )
                        if (deltaPct != null) {
                            val sign = if (deltaPct >= 0f) "+" else ""
                            Text(
                                text = String.format(Locale.getDefault(), "%s%.1f%% vs prev", sign, deltaPct),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (deltaPct >= 0f) colors.success else colors.warning
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun BenchmarkHistoryChart(records: List<BenchmarkRunRecord>) {
    val colors = InspectorTheme.colors
    val maxScore = (records.maxOfOrNull { it.overallScore } ?: 1).coerceAtLeast(1)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        val count = records.size
        val slotW = size.width / count.coerceAtLeast(1)
        val barW = (slotW * 0.52f).coerceIn(14f, 48f)

        records.forEachIndexed { idx, rec ->
            val ratio = (rec.overallScore.toFloat() / maxScore.toFloat()).coerceIn(0.08f, 1f)
            val barH = size.height * ratio
            val x = idx * slotW + (slotW - barW) / 2f
            val y = size.height - barH

            drawRoundRect(
                color = if (idx == records.lastIndex) colors.accent else colors.surfaceElevated,
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
        }
    }
}
