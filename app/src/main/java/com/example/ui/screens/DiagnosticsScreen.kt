package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.device.DiagnosticCategory
import com.example.device.DiagnosticItemState
import com.example.device.DiagnosticItemStatus
import com.example.ui.components.PrecisionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetryStatus
import com.example.ui.theme.InspectorTheme
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale

@Composable
fun DiagnosticsScreen(
    items: List<DiagnosticItemState>,
    onStartDiagnostic: (DiagnosticCategory) -> Unit,
    onCompleteInteractive: (DiagnosticCategory, Boolean, String, String) -> Unit,
    onResetDiagnostic: (DiagnosticCategory) -> Unit,
    onResetAll: () -> Unit
) {
    val colors = InspectorTheme.colors
    val context = LocalContext.current

    var showDisplayModal by remember { mutableStateOf(false) }
    var showTouchModal by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartDiagnostic(DiagnosticCategory.MICROPHONE)
        } else {
            onCompleteInteractive(
                DiagnosticCategory.MICROPHONE,
                false,
                "Permission denied by user",
                "Grant microphone permission in Settings to run the live RMS capture check."
            )
        }
    }

    val passedCount = items.count { it.status == DiagnosticItemStatus.PASSED }
    val warningCount = items.count { it.status == DiagnosticItemStatus.WARNING }
    val failedCount = items.count { it.status == DiagnosticItemStatus.FAILED }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("diagnostics_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Diagnostics Lab",
                subtitle = "Verified subsystem checks across 10 hardware domains",
                trailing = {
                    TextButton(
                        onClick = onResetAll,
                        modifier = Modifier.testTag("reset_all_diagnostics_button")
                    ) {
                        Text("Reset All", color = colors.accent, style = MaterialTheme.typography.labelMedium)
                    }
                }
            )
        }

        // Summary Strip
        item {
            PrecisionCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryStat("PASSED", passedCount.toString(), colors.success, Modifier.weight(1f))
                    SummaryStat("WARN", warningCount.toString(), colors.warning, Modifier.weight(1f))
                    SummaryStat("FAILED", failedCount.toString(), colors.error, Modifier.weight(1f))
                    SummaryStat("TOTAL", items.size.toString(), colors.textPrimary, Modifier.weight(1f))
                }
            }
        }

        items(items, key = { it.category.name }) { item ->
            DiagnosticCategoryCard(
                item = item,
                onStart = {
                    when (item.category) {
                        DiagnosticCategory.DISPLAY -> {
                            onStartDiagnostic(DiagnosticCategory.DISPLAY)
                            showDisplayModal = true
                        }
                        DiagnosticCategory.TOUCH -> {
                            onStartDiagnostic(DiagnosticCategory.TOUCH)
                            showTouchModal = true
                        }
                        DiagnosticCategory.MICROPHONE -> {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onStartDiagnostic(DiagnosticCategory.MICROPHONE)
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                        else -> onStartDiagnostic(item.category)
                    }
                },
                onConfirm = { passed ->
                    val summary = when (item.category) {
                        DiagnosticCategory.SPEAKER -> if (passed) "User confirmed audio chime audible" else "User reported no audible chime"
                        DiagnosticCategory.VIBRATION -> if (passed) "User confirmed haptic pulses felt" else "User reported no vibration felt"
                        else -> if (passed) "Confirmed passed" else "Reported issue"
                    }
                    onCompleteInteractive(item.category, passed, summary, "")
                },
                onReset = { onResetDiagnostic(item.category) }
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showDisplayModal) {
        DisplayUniformityDialog(
            onComplete = { passed, detail ->
                showDisplayModal = false
                onCompleteInteractive(
                    DiagnosticCategory.DISPLAY,
                    passed,
                    if (passed) "Display uniformity confirmed across 5 test fields" else "Panel defect reported by user",
                    detail
                )
            },
            onCancel = {
                showDisplayModal = false
                onResetDiagnostic(DiagnosticCategory.DISPLAY)
            }
        )
    }

    if (showTouchModal) {
        TouchMatrixDialog(
            onComplete = { passed, touchedCount ->
                showTouchModal = false
                onCompleteInteractive(
                    DiagnosticCategory.TOUCH,
                    passed,
                    if (passed) "16/16 digitizer cells registered accurately" else "$touchedCount/16 cells registered before exit",
                    ""
                )
            },
            onCancel = {
                showTouchModal = false
                onResetDiagnostic(DiagnosticCategory.TOUCH)
            }
        )
    }
}

@Composable
private fun SummaryStat(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val colors = InspectorTheme.colors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold
            ),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted
        )
    }
}

@Composable
private fun DiagnosticCategoryCard(
    item: DiagnosticItemState,
    onStart: () -> Unit,
    onConfirm: (Boolean) -> Unit,
    onReset: () -> Unit
) {
    val colors = InspectorTheme.colors
    val pillStatus = when (item.status) {
        DiagnosticItemStatus.PASSED -> TelemetryStatus.OPTIMAL
        DiagnosticItemStatus.WARNING -> TelemetryStatus.WARNING
        DiagnosticItemStatus.FAILED -> TelemetryStatus.ERROR
        DiagnosticItemStatus.RUNNING, DiagnosticItemStatus.AWAITING_CONFIRMATION -> TelemetryStatus.CALCULATED
        DiagnosticItemStatus.IDLE, DiagnosticItemStatus.UNAVAILABLE -> TelemetryStatus.UNAVAILABLE
    }
    val pillLabel = when (item.status) {
        DiagnosticItemStatus.AWAITING_CONFIRMATION -> "CONFIRM"
        else -> item.status.name
    }

    PrecisionCard(
        modifier = Modifier.testTag("diag_card_${item.category.name.lowercase(Locale.US)}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.category.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (item.category.isInteractive) "INTERACTIVE" else "AUTOMATED",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(label = pillLabel, status = pillStatus)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.category.purpose,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = item.category.instructions,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textMuted
        )

        if (item.category == DiagnosticCategory.MICROPHONE && item.status == DiagnosticItemStatus.RUNNING) {
            Spacer(modifier = Modifier.height(10.dp))
            val norm = ((item.liveMicLevelDb + 60f) / 60f).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { norm },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = colors.accent,
                trackColor = colors.surfaceElevated
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = String.format(Locale.getDefault(), "Live Level: %.1f dBFS", item.liveMicLevelDb),
                style = MaterialTheme.typography.labelSmall,
                color = colors.accent
            )
        }

        if (item.status != DiagnosticItemStatus.IDLE) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = colors.surfaceSecondary,
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = item.resultSummary,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = colors.textPrimary
                    )
                    if (item.detailText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = item.detailText,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (item.status == DiagnosticItemStatus.AWAITING_CONFIRMATION) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onConfirm(true) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Confirm Passed", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = { onConfirm(false) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    border = BorderStroke(1.dp, colors.error),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Report Issue", color = colors.error)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onStart,
                    enabled = item.status != DiagnosticItemStatus.RUNNING,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("start_diag_${item.category.name.lowercase(Locale.US)}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (item.status == DiagnosticItemStatus.IDLE) colors.accent else colors.surfaceElevated,
                        contentColor = if (item.status == DiagnosticItemStatus.IDLE) colors.onAccent else colors.textPrimary
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = when (item.status) {
                            DiagnosticItemStatus.IDLE -> "Start Test"
                            DiagnosticItemStatus.RUNNING -> "Running..."
                            else -> "Retest"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                if (item.status != DiagnosticItemStatus.IDLE && item.status != DiagnosticItemStatus.RUNNING) {
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier.heightIn(min = 48.dp),
                        border = BorderStroke(1.dp, colors.border),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Reset", color = colors.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun DisplayUniformityDialog(
    onComplete: (Boolean, String) -> Unit,
    onCancel: () -> Unit
) {
    val fields = listOf(
        "Red Primary" to Color(0xFFFF0000),
        "Green Primary" to Color(0xFF00FF00),
        "Blue Primary" to Color(0xFF0000FF),
        "Pure White (Dead-pixel Check)" to Color(0xFFFFFFFF),
        "Pure Black (Backlight Bleed Check)" to Color(0xFF000000)
    )
    var step by remember { mutableIntStateOf(0) }
    val colors = InspectorTheme.colors

    BackHandler(onBack = onCancel)

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        if (step < fields.size) {
            val (label, fieldColor) = fields[step]
            val textColor = if (fieldColor == Color.White || fieldColor == Color.Green) Color.Black else Color.White
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(fieldColor)
                    .clickable { step++ }
                    .safeDrawingPadding()
                    .padding(24.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "$label (${step + 1}/${fields.size}) · Tap anywhere for next",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (textColor == Color.Black) Color.White else Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .safeDrawingPadding()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                PrecisionCard {
                    Text("Display Field Inspection", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Were all 5 test fields uniform and free of stuck or dead pixels?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onComplete(true, "RGB, White, and Black fields verified clean.") },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.onAccent)
                        ) { Text("Pass") }
                        OutlinedButton(
                            onClick = { onComplete(false, "User flagged uniformity or pixel defect.") },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            border = BorderStroke(1.dp, colors.error)
                        ) { Text("Flag Defect", color = colors.error) }
                    }
                }
            }
        }
    }
}

@Composable
private fun TouchMatrixDialog(
    onComplete: (Boolean, Int) -> Unit,
    onCancel: () -> Unit
) {
    val colors = InspectorTheme.colors
    var touchedCells by remember { mutableStateOf(setOf<Int>()) }
    val totalCells = 16

    BackHandler(onBack = onCancel)

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .safeDrawingPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Touch Digitizer Matrix", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                    Text(
                        text = "Touched ${touchedCells.size} / $totalCells cells",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = colors.accent
                    )
                }
                OutlinedButton(
                    onClick = { onComplete(false, touchedCells.size) },
                    modifier = Modifier.heightIn(min = 48.dp),
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Text("Abort", color = colors.textSecondary)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (row in 0 until 4) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (col in 0 until 4) {
                            val idx = row * 4 + col
                            val isHit = touchedCells.contains(idx)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isHit) colors.accent else colors.surfaceSecondary)
                                    .clickable {
                                        val next = touchedCells + idx
                                        touchedCells = next
                                        if (next.size == totalCells) {
                                            onComplete(true, totalCells)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isHit) "OK" else "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isHit) colors.onAccent else colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
