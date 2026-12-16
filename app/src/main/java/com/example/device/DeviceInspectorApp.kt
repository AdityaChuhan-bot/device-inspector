@file:Suppress("DEPRECATION")
package com.example.device

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay
import java.util.Locale

import androidx.compose.ui.graphics.vector.path

val WifiIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "WifiIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            pathData = listOf(
                androidx.compose.ui.graphics.vector.PathNode.MoveTo(12f, 3f),
                androidx.compose.ui.graphics.vector.PathNode.CurveTo(7.95f, 3f, 4.21f, 4.64f, 1.39f, 7.3f),
                androidx.compose.ui.graphics.vector.PathNode.LineTo(12f, 21f),
                androidx.compose.ui.graphics.vector.PathNode.LineTo(22.61f, 7.31f),
                androidx.compose.ui.graphics.vector.PathNode.CurveTo(19.79f, 4.64f, 16.05f, 3f, 12f, 3f),
                androidx.compose.ui.graphics.vector.PathNode.Close
            ),
            fill = SolidColor(Color.White)
        )
    }.build()
}

val CpuChipIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "CpuChipIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.White)) {
            moveTo(9f, 9f); horizontalLineTo(15f); verticalLineTo(15f); horizontalLineTo(9f); close()
            moveTo(7f, 5f); horizontalLineTo(17f); verticalLineTo(7f); horizontalLineTo(19f); verticalLineTo(9f)
            horizontalLineTo(21f); verticalLineTo(11f); horizontalLineTo(19f); verticalLineTo(13f)
            horizontalLineTo(21f); verticalLineTo(15f); horizontalLineTo(19f); verticalLineTo(17f)
            horizontalLineTo(17f); verticalLineTo(19f); horizontalLineTo(15f); verticalLineTo(21f)
            horizontalLineTo(13f); verticalLineTo(19f); horizontalLineTo(11f); verticalLineTo(21f)
            horizontalLineTo(9f); verticalLineTo(19f); horizontalLineTo(7f); verticalLineTo(17f)
            horizontalLineTo(5f); verticalLineTo(15f); horizontalLineTo(3f); verticalLineTo(13f)
            horizontalLineTo(5f); verticalLineTo(11f); horizontalLineTo(3f); verticalLineTo(9f)
            horizontalLineTo(5f); verticalLineTo(7f); horizontalLineTo(7f); close()
        }
    }.build()
}

val RamChipIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "RamChipIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.White)) {
            moveTo(3f, 7f); horizontalLineTo(21f); verticalLineTo(15f); horizontalLineTo(3f); close()
            moveTo(5f, 16f); horizontalLineTo(7f); verticalLineTo(19f); horizontalLineTo(5f); close()
            moveTo(9f, 16f); horizontalLineTo(11f); verticalLineTo(19f); horizontalLineTo(9f); close()
            moveTo(13f, 16f); horizontalLineTo(15f); verticalLineTo(19f); horizontalLineTo(13f); close()
            moveTo(17f, 16f); horizontalLineTo(19f); verticalLineTo(19f); horizontalLineTo(17f); close()
        }
    }.build()
}

val BatteryCellIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "BatteryCellIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.White)) {
            moveTo(15f, 4f); horizontalLineTo(13.5f); verticalLineTo(2f); horizontalLineTo(10.5f)
            verticalLineTo(4f); horizontalLineTo(9f); arcTo(2f, 2f, 0f, false, false, 7f, 6f)
            verticalLineTo(20f); arcTo(2f, 2f, 0f, false, false, 9f, 22f); horizontalLineTo(15f)
            arcTo(2f, 2f, 0f, false, false, 17f, 20f); verticalLineTo(6f)
            arcTo(2f, 2f, 0f, false, false, 15f, 4f); close()
            moveTo(13f, 12.5f); horizontalLineTo(15f); lineTo(11.5f, 18f); verticalLineTo(13.5f)
            horizontalLineTo(9.5f); lineTo(12.5f, 8f); verticalLineTo(12.5f); close()
        }
    }.build()
}

val StorageDriveIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "StorageDriveIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.White)) {
            moveTo(4f, 4f); horizontalLineTo(20f); verticalLineTo(10f); horizontalLineTo(4f); close()
            moveTo(4f, 13f); horizontalLineTo(20f); verticalLineTo(20f); horizontalLineTo(4f); close()
            moveTo(7f, 16f); horizontalLineTo(10f); verticalLineTo(18f); horizontalLineTo(7f); close()
        }
    }.build()
}

val SensorPulseIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "SensorPulseIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.White)) {
            moveTo(12f, 10f); arcTo(2f, 2f, 0f, true, false, 12f, 14f)
            arcTo(2f, 2f, 0f, true, false, 12f, 10f); close()
            moveTo(6.3f, 6.3f); lineTo(7.7f, 7.7f); arcTo(6f, 6f, 0f, false, false, 7.7f, 16.3f)
            lineTo(6.3f, 17.7f); arcTo(8f, 8f, 0f, false, true, 6.3f, 6.3f); close()
            moveTo(17.7f, 6.3f); arcTo(8f, 8f, 0f, false, true, 17.7f, 17.7f)
            lineTo(16.3f, 16.3f); arcTo(6f, 6f, 0f, false, false, 16.3f, 7.7f); close()
        }
    }.build()
}

val PhoneDeviceIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "PhoneDeviceIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.White)) {
            moveTo(7f, 2f); horizontalLineTo(17f); arcTo(2f, 2f, 0f, false, true, 19f, 4f)
            verticalLineTo(20f); arcTo(2f, 2f, 0f, false, true, 17f, 22f); horizontalLineTo(7f)
            arcTo(2f, 2f, 0f, false, true, 5f, 20f); verticalLineTo(4f)
            arcTo(2f, 2f, 0f, false, true, 7f, 2f); close()
            moveTo(7f, 5f); verticalLineTo(18f); horizontalLineTo(17f); verticalLineTo(5f); close()
        }
    }.build()
}

// --- Color Palette (Obsidian Dark & Porcelain Light Precision Telemetry) ---
object InspectorTheme {
    var isDark by mutableStateOf(true)

    val DarkBg: Color @Composable get() = if (isDark) Color(0xFF07090E) else Color(0xFFF6F8FC)
    val PanelBg: Color @Composable get() = if (isDark) Color(0xFF0F141E) else Color(0xFFFFFFFF)
    val SurfaceElevated: Color @Composable get() = if (isDark) Color(0xFF161D2B) else Color(0xFFEEF2F7)
    val DividerBg: Color @Composable get() = if (isDark) Color(0xFF1F293D) else Color(0xFFDCE3EE)

    val NeonCyan: Color @Composable get() = if (isDark) Color(0xFF22D3EE) else Color(0xFF0284C7)
    val NeonBlue: Color @Composable get() = if (isDark) Color(0xFF6366F1) else Color(0xFF4F46E5)
    val NeonTeal: Color @Composable get() = if (isDark) Color(0xFF10B981) else Color(0xFF059669)
    val WarmCoral: Color @Composable get() = if (isDark) Color(0xFFFB7185) else Color(0xFFE11D48)
    val AmberGlow: Color @Composable get() = if (isDark) Color(0xFFF59E0B) else Color(0xFFD97706)
    val NeonPurple: Color @Composable get() = if (isDark) Color(0xFFA855F7) else Color(0xFF7C3AED)

    val TextWhite: Color @Composable get() = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val TextMuted: Color @Composable get() = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val TextDark: Color @Composable get() = if (isDark) Color(0xFF475569) else Color(0xFF94A3B8)
}

@Composable
fun ThemeToggleIcon(isDark: Boolean, tint: Color, modifier: Modifier = Modifier) {
    if (isDark) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = tint,
            modifier = modifier
        )
    } else {
        Canvas(modifier = modifier) {
            drawCircle(
                color = tint,
                radius = size.minDimension / 4.6f,
                center = center
            )
            val numRays = 8
            for (i in 0 until numRays) {
                val angle = (i * 2 * Math.PI / numRays).toFloat()
                val startX = center.x + (size.minDimension / 3.4f) * kotlin.math.cos(angle)
                val startY = center.y + (size.minDimension / 3.4f) * kotlin.math.sin(angle)
                val endX = center.x + (size.minDimension / 2.2f) * kotlin.math.cos(angle)
                val endY = center.y + (size.minDimension / 2.2f) * kotlin.math.sin(angle)

                drawLine(
                    color = tint,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun GridBackground(modifier: Modifier = Modifier) {
    val isDark = InspectorTheme.isDark
    val glowPrimary = if (isDark) Color(0xFF22D3EE).copy(alpha = 0.08f) else Color(0xFF0284C7).copy(alpha = 0.06f)
    val glowSecondary = if (isDark) Color(0xFF6366F1).copy(alpha = 0.07f) else Color(0xFF4F46E5).copy(alpha = 0.05f)

    // Static, GPU-friendly ambient radial glow (zero per-frame animation overhead)
    Canvas(modifier = modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowPrimary, Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.08f),
                radius = size.maxDimension * 0.55f
            ),
            radius = size.maxDimension * 0.55f,
            center = Offset(size.width * 0.85f, size.height * 0.08f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowSecondary, Color.Transparent),
                center = Offset(size.width * 0.12f, size.height * 0.88f),
                radius = size.maxDimension * 0.50f
            ),
            radius = size.maxDimension * 0.50f,
            center = Offset(size.width * 0.12f, size.height * 0.88f)
        )
    }
}

fun Modifier.drawCyberCorners(badgeBg: Color, glowFactor: Float = 1f): Modifier {
    return this.drawWithContent {
        drawContent()
        val len = 8.dp.toPx()
        val thickness = 1.25.dp.toPx()
        val alpha = (0.28f * glowFactor).coerceIn(0.12f, 0.45f)
        val finalColor = badgeBg.copy(alpha = alpha)

        drawLine(color = finalColor, start = Offset(0f, 0f), end = Offset(len, 0f), strokeWidth = thickness)
        drawLine(color = finalColor, start = Offset(0f, 0f), end = Offset(0f, len), strokeWidth = thickness)
        drawLine(color = finalColor, start = Offset(size.width, 0f), end = Offset(size.width - len, 0f), strokeWidth = thickness)
        drawLine(color = finalColor, start = Offset(size.width, 0f), end = Offset(size.width, len), strokeWidth = thickness)
        drawLine(color = finalColor, start = Offset(0f, size.height), end = Offset(len, size.height), strokeWidth = thickness)
        drawLine(color = finalColor, start = Offset(0f, size.height), end = Offset(0f, size.height - len), strokeWidth = thickness)
        drawLine(color = finalColor, start = Offset(size.width, size.height), end = Offset(size.width - len, size.height), strokeWidth = thickness)
        drawLine(color = finalColor, start = Offset(size.width, size.height), end = Offset(size.width, size.height - len), strokeWidth = thickness)
    }
}

@Composable
fun TelemetryActiveDot(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(10.dp)) {
        drawCircle(color = color.copy(alpha = 0.25f), radius = size.minDimension / 2f)
        drawCircle(color = color, radius = size.minDimension / 4.2f)
    }
}

@Composable
fun RightChevron(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.35f, h * 0.25f)
            lineTo(w * 0.65f, h * 0.5f)
            lineTo(w * 0.35f, h * 0.75f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Companion.Round)
        )
    }
}


@OptIn(ExperimentalAnimationApi::class)
@Composable
fun DeviceInspectorApp(viewModel: DeviceViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    BackHandler(enabled = currentScreen != "dashboard" && currentScreen != "splash") {
        viewModel.navigateBack()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = InspectorTheme.DarkBg
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            GridBackground()
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    if (initialState == "splash") {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(140))
                    } else {
                        val isGoBack = targetState == "dashboard" || targetState == "splash"
                        (slideInHorizontally(
                            animationSpec = tween(220, easing = FastOutSlowInEasing),
                            initialOffsetX = { if (isGoBack) -it / 4 else it / 4 }
                        ) + fadeIn(animationSpec = tween(180))) togetherWith (slideOutHorizontally(
                            animationSpec = tween(180, easing = FastOutSlowInEasing),
                            targetOffsetX = { if (isGoBack) it / 4 else -it / 4 }
                        ) + fadeOut(animationSpec = tween(140)))
                    }
                },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    "splash" -> SplashScreen()
                    "dashboard" -> DashboardScreen(viewModel)
                    "cpu" -> CpuDetailScreen(viewModel)
                    "ram" -> RamDetailScreen(viewModel)
                    "battery" -> BatteryDetailScreen(viewModel)
                    "storage" -> StorageDetailScreen(viewModel)
                    "network" -> NetworkDetailScreen(viewModel)
                    "sensors" -> SensorsDetailScreen(viewModel)
                    "display" -> DisplayDetailScreen(viewModel)
                    "benchmark" -> BenchmarkDetailScreen(viewModel)
                    "system_test" -> SystemTestScreen(viewModel)
                    "os" -> OsDetailScreen(viewModel)
                    else -> DashboardScreen(viewModel)
                }
            }
        }
    }
}

// ================= SPLASH SCREEN =================

@Composable
fun SplashScreen() {
    var animStart by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (animStart) 1f else 0.84f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "LogoScale"
    )
    val opacity by animateFloatAsState(
        targetValue = if (animStart) 1f else 0f,
        animationSpec = tween(420),
        label = "LogoOpacity"
    )

    LaunchedEffect(Unit) {
        animStart = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InspectorTheme.DarkBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        alpha = opacity
                    }
                    .clip(RoundedCornerShape(30.dp))
                    .background(InspectorTheme.PanelBg)
                    .border(1.5.dp, InspectorTheme.NeonCyan.copy(alpha = 0.55f), RoundedCornerShape(30.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_art),
                    contentDescription = "Device Inspector Logo",
                    modifier = Modifier
                        .size(116.dp)
                        .clip(RoundedCornerShape(28.dp))
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "DEVICE INSPECTOR",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = DisplayFontFamily,
                color = InspectorTheme.TextWhite,
                letterSpacing = 2.5.sp,
                modifier = Modifier.testTag("splash_title")
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "SYSTEM DIAGNOSTICS & POWER TELEMETRY",
                fontSize = 11.sp,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Medium,
                color = InspectorTheme.NeonTeal,
                letterSpacing = 1.4.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(160.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = InspectorTheme.NeonCyan,
                trackColor = InspectorTheme.DividerBg
            )
        }
    }
}

@Composable
fun StaggeredFadeInContainer(
    @Suppress("UNUSED_PARAMETER") delayMillis: Int,
    content: @Composable () -> Unit
) {
    // Render immediately with zero coroutine timer lag for crisp 120fps scrolling & navigation
    content()
}

// ================= DASHBOARD SCREEN =================

private data class DashboardModuleSpec(
    val title: String,
    val subtitle: String,
    val infoText: String,
    val badge: String,
    val badgeBg: Color,
    val icon: ImageVector,
    val testTag: String,
    val route: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: DeviceViewModel) {
    val summary by viewModel.deviceSummary.collectAsState()
    val cpu by viewModel.cpuInfo.collectAsState()
    val ram by viewModel.ramInfo.collectAsState()
    val battery by viewModel.batteryInfo.collectAsState()
    val batterySession by viewModel.batterySessionStats.collectAsState()
    val storage by viewModel.storageInfo.collectAsState()
    val network by viewModel.networkInfo.collectAsState()
    val sensors by viewModel.sensorList.collectAsState()
    val display by viewModel.displayInfo.collectAsState()
    val coreMetrics by viewModel.coreSystemMetrics.collectAsState()
    val osDetails by viewModel.osDetails.collectAsState()

    val diagState by viewModel.diagnosticState.collectAsState()
    val diagTests by viewModel.diagnosticTests.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    var manualTrigger by remember { mutableIntStateOf(0) }
    val rotationAnim by animateFloatAsState(
        targetValue = manualTrigger * 360f,
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "refreshRotation"
    )

    val ramPercent = ((ram.usedBytes.toDouble() / ram.totalBytes.toDouble().coerceAtLeast(1.0)) * 100).toInt().coerceIn(0, 100)
    val storagePercent = ((storage.usedBytes.toDouble() / storage.totalBytes.toDouble().coerceAtLeast(1.0)) * 100).toInt().coerceIn(0, 100)
    val cpuLoadPct = (cpu.currentLoad * 100).toInt().coerceIn(0, 100)
    val formattedBattTemp = formatTemperature(battery.temperatureCelsius, batterySession.useFahrenheit)

    val passedCount = diagTests.count { it.status == "PASSED" }
    val totalCount = diagTests.size
    val diagBadge = when (diagState) {
        DiagnosticState.IDLE -> "RUN SCAN"
        DiagnosticState.RUNNING -> "TESTING"
        DiagnosticState.FINISHED -> "$passedCount/$totalCount OK"
    }
    val diagBadgeBg = when (diagState) {
        DiagnosticState.IDLE -> InspectorTheme.NeonCyan
        DiagnosticState.RUNNING -> InspectorTheme.AmberGlow
        DiagnosticState.FINISHED -> InspectorTheme.NeonTeal
    }
    val diagInfoText = when (diagState) {
        DiagnosticState.IDLE -> "Verify registers, buses & sensor streams"
        DiagnosticState.RUNNING -> "Actively checking hardware drivers"
        DiagnosticState.FINISHED -> "All system & sensor diagnostics finished"
    }

    val abiTag = coreMetrics.abis.firstOrNull() ?: cpu.architecture
    val volLabel = if (storage.volumes.isNotEmpty()) " • ${storage.volumes.size} Vol" else ""
    val battFlowTag = if (battery.isPluggedIn && battery.incomingCurrentMa > 0) {
        "+${battery.incomingCurrentMa} mA IN"
    } else {
        "-${battery.outgoingCurrentMa} mA OUT"
    }

    val moduleSpecs = listOf(
        DashboardModuleSpec(
            title = "Central Processor",
            subtitle = "${cpu.socManufacturer} • ${cpu.model}",
            infoText = "Load: $cpuLoadPct% • $abiTag • ${cpu.temperature}",
            badge = "${cpu.onlineCoreCount}/${cpu.coreCount} Cores",
            badgeBg = InspectorTheme.NeonTeal,
            icon = CpuChipIcon,
            testTag = "btn_nav_cpu",
            route = "cpu"
        ),
        DashboardModuleSpec(
            title = "Real-Time RAM",
            subtitle = "Total: ${coreMetrics.totalRamFormatted} • Used: ${formatBytes(ram.usedBytes)}",
            infoText = "Free: ${coreMetrics.availableRamFormatted} • Heap: ${ram.memoryClassMb} MB",
            badge = "$ramPercent% Used",
            badgeBg = InspectorTheme.NeonCyan,
            icon = RamChipIcon,
            testTag = "btn_nav_ram",
            route = "ram"
        ),
        DashboardModuleSpec(
            title = "Battery & Thermal Lab",
            subtitle = "${battery.percentage}% • $battFlowTag • $formattedBattTemp",
            infoText = "${battery.chargingSpeedTier} • ${battery.healthStatus}",
            badge = formattedBattTemp,
            badgeBg = if (battery.temperatureCelsius < 38f) InspectorTheme.NeonTeal else InspectorTheme.WarmCoral,
            icon = BatteryCellIcon,
            testTag = "btn_nav_battery",
            route = "battery"
        ),
        DashboardModuleSpec(
            title = "Storage Engine",
            subtitle = "Internal: ${formatBytes(storage.totalBytes)} (HW: ${formatBytes(storage.hardwareTotalBytes)})",
            infoText = "Free: ${formatBytes(storage.freeBytes)}$volLabel",
            badge = "$storagePercent% Used",
            badgeBg = InspectorTheme.AmberGlow,
            icon = StorageDriveIcon,
            testTag = "btn_nav_storage",
            route = "storage"
        ),
        DashboardModuleSpec(
            title = "Network & Speed Check",
            subtitle = "DL / UL / Ping Probe • ${network.wifiSsid}",
            infoText = "IP: ${network.ipAddress} • Link: ${network.wifiLinkSpeedMbps} Mbps",
            badge = "Speed Test",
            badgeBg = InspectorTheme.NeonCyan,
            icon = WifiIcon,
            testTag = "btn_nav_network",
            route = "network"
        ),
        DashboardModuleSpec(
            title = "Physical Sensors",
            subtitle = "${sensors.size} Hardware Sensors",
            infoText = "Accelerometer, Gyroscope, Magnetometer...",
            badge = "Live Scope",
            badgeBg = InspectorTheme.NeonBlue,
            icon = SensorPulseIcon,
            testTag = "btn_nav_sensors",
            route = "sensors"
        ),
        DashboardModuleSpec(
            title = "Display & Panel",
            subtitle = "${display.resolution} • ${display.dpi} DPI",
            infoText = "Size: ${String.format(Locale.getDefault(), "%.1f\"", display.screenSizeInches)} • ${display.refreshRate.toInt()} Hz",
            badge = "${display.refreshRate.toInt()} Hz",
            badgeBg = InspectorTheme.NeonTeal,
            icon = PhoneDeviceIcon,
            testTag = "btn_nav_display",
            route = "display"
        ),
        DashboardModuleSpec(
            title = "Android OS & Build",
            subtitle = "${osDetails.androidVersion} • ${osDetails.codeName}",
            infoText = "API ${osDetails.sdkInt} • Patch: ${osDetails.securityPatch}",
            badge = osDetails.buildType.uppercase(Locale.getDefault()),
            badgeBg = InspectorTheme.NeonPurple,
            icon = Icons.Default.Settings,
            testTag = "btn_nav_os",
            route = "os"
        ),
        DashboardModuleSpec(
            title = "Compute Benchmark",
            subtitle = "Multi-core & memory stress suite",
            infoText = "Single/Multi CPU, cache & array speed probe",
            badge = "Benchmark",
            badgeBg = InspectorTheme.AmberGlow,
            icon = Icons.Default.Star,
            testTag = "btn_nav_benchmark",
            route = "benchmark"
        ),
        DashboardModuleSpec(
            title = "System & Sensor Tests",
            subtitle = "Hardware diagnostics & driver check",
            infoText = diagInfoText,
            badge = diagBadge,
            badgeBg = diagBadgeBg,
            icon = Icons.Default.CheckCircle,
            testTag = "btn_nav_system_test",
            route = "system_test"
        )
    )

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InspectorTheme.DarkBg)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_art),
                            contentDescription = "Device Inspector Icon",
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, InspectorTheme.NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Device Inspector",
                                fontSize = 21.sp,
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = InspectorTheme.TextWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TelemetryActiveDot(color = InspectorTheme.NeonTeal)
                                Text(
                                    text = "${summary.deviceName} • Live",
                                    fontSize = 12.sp,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    color = InspectorTheme.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { InspectorTheme.isDark = !InspectorTheme.isDark },
                            modifier = Modifier.testTag("dashboard_theme_switcher")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(InspectorTheme.SurfaceElevated)
                                    .border(1.dp, InspectorTheme.DividerBg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemeToggleIcon(
                                    isDark = InspectorTheme.isDark,
                                    tint = InspectorTheme.NeonCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                manualTrigger++
                                viewModel.refreshDashboard()
                            },
                            modifier = Modifier.testTag("dashboard_refresh_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(InspectorTheme.SurfaceElevated)
                                    .border(1.dp, InspectorTheme.DividerBg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh System",
                                    tint = InspectorTheme.NeonCyan,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .graphicsLayer {
                                            rotationZ = rotationAnim
                                        }
                                )
                            }
                        }
                    }
                }
            }
        },
        containerColor = InspectorTheme.DarkBg
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refreshDashboard() },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("dashboard_swipe_refresh")
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 600.dp

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Hero Device Identity Card
                    item {
                        val heroBrush = if (InspectorTheme.isDark) {
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF131B2E), Color(0xFF0E1525))
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFFFFFFF), Color(0xFFEFF6FF))
                            )
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.navigateTo("os") }
                                .testTag("btn_overview_os"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                            border = BorderStroke(1.dp, InspectorTheme.NeonCyan.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(heroBrush)
                                    .padding(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(InspectorTheme.NeonCyan.copy(alpha = 0.14f))
                                                .border(1.dp, InspectorTheme.NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = PhoneDeviceIcon,
                                                contentDescription = "Device Overview",
                                                tint = InspectorTheme.NeonCyan,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = summary.manufacturer,
                                                fontSize = 19.sp,
                                                fontFamily = DisplayFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = InspectorTheme.TextWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${summary.modelNumber} • ${cpu.model}",
                                                fontSize = 12.sp,
                                                fontFamily = BodyFontFamily,
                                                color = InspectorTheme.TextMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(InspectorTheme.NeonTeal.copy(alpha = 0.14f))
                                            .border(1.dp, InspectorTheme.NeonTeal.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "API ${summary.sdkLevel}",
                                            fontSize = 11.sp,
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = InspectorTheme.NeonTeal
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 14.dp),
                                    color = InspectorTheme.DividerBg
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "OPERATING SYSTEM",
                                            fontSize = 10.sp,
                                            fontFamily = MonoFontFamily,
                                            color = InspectorTheme.TextMuted
                                        )
                                        Text(
                                            text = summary.androidVersion,
                                            fontSize = 13.sp,
                                            fontFamily = DisplayFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InspectorTheme.TextWhite
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "PATCH",
                                            fontSize = 10.sp,
                                            fontFamily = MonoFontFamily,
                                            color = InspectorTheme.TextMuted
                                        )
                                        Text(
                                            text = summary.securityPatch,
                                            fontSize = 13.sp,
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InspectorTheme.NeonCyan
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "UPTIME",
                                            fontSize = 10.sp,
                                            fontFamily = MonoFontFamily,
                                            color = InspectorTheme.TextMuted
                                        )
                                        Text(
                                            text = summary.uptime,
                                            fontSize = 13.sp,
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InspectorTheme.TextWhite
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Live System Vitals Strip (4 compact interactive summary tiles)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                QuickVitalTile(
                                    label = "CPU LOAD",
                                    value = "$cpuLoadPct%",
                                    detail = "${cpu.onlineCoreCount}/${cpu.coreCount} cores",
                                    progress = cpu.currentLoad,
                                    accent = InspectorTheme.NeonTeal,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.navigateTo("cpu") }
                                )
                                QuickVitalTile(
                                    label = "RAM USED",
                                    value = "$ramPercent%",
                                    detail = formatBytes(ram.usedBytes),
                                    progress = ramPercent / 100f,
                                    accent = InspectorTheme.NeonCyan,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.navigateTo("ram") }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val battColor = if (battery.isPluggedIn) InspectorTheme.NeonTeal else InspectorTheme.AmberGlow
                                QuickVitalTile(
                                    label = "BATTERY & TEMP",
                                    value = "${battery.percentage}%",
                                    detail = "$battFlowTag • $formattedBattTemp",
                                    progress = battery.percentage / 100f,
                                    accent = battColor,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.navigateTo("battery") }
                                )
                                QuickVitalTile(
                                    label = "STORAGE",
                                    value = "$storagePercent%",
                                    detail = "${formatBytes(storage.freeBytes)} free",
                                    progress = storagePercent / 100f,
                                    accent = InspectorTheme.NeonBlue,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.navigateTo("storage") }
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "HARDWARE & DIAGNOSTIC MODULES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = MonoFontFamily,
                            letterSpacing = 1.4.sp,
                            color = InspectorTheme.TextMuted,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }

                    if (isWide) {
                        val rows = moduleSpecs.chunked(2)
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { spec ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        DashboardLinkCard(
                                            title = spec.title,
                                            subtitle = spec.subtitle,
                                            infoText = spec.infoText,
                                            badge = spec.badge,
                                            badgeBg = spec.badgeBg,
                                            icon = spec.icon,
                                            testTag = spec.testTag,
                                            onClick = { viewModel.navigateTo(spec.route) }
                                        )
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        items(moduleSpecs, key = { it.route }) { spec ->
                            DashboardLinkCard(
                                title = spec.title,
                                subtitle = spec.subtitle,
                                infoText = spec.infoText,
                                badge = spec.badge,
                                badgeBg = spec.badgeBg,
                                icon = spec.icon,
                                testTag = spec.testTag,
                                onClick = { viewModel.navigateTo(spec.route) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickVitalTile(
    label: String,
    value: String,
    detail: String,
    progress: Float,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
        border = BorderStroke(1.dp, InspectorTheme.DividerBg)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = InspectorTheme.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    fontSize = 16.sp,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = accent,
                trackColor = InspectorTheme.DividerBg
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = detail,
                fontSize = 11.sp,
                fontFamily = BodyFontFamily,
                color = InspectorTheme.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DashboardLinkCard(
    title: String,
    subtitle: String,
    infoText: String,
    badge: String,
    badgeBg: Color,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1.0f,
        animationSpec = tween(90),
        label = "clickScale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
        border = BorderStroke(1.dp, InspectorTheme.DividerBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(badgeBg.copy(alpha = 0.12f))
                    .border(1.dp, badgeBg.copy(alpha = 0.28f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeBg,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = InspectorTheme.TextWhite,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeBg.copy(alpha = 0.14f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badge,
                            fontSize = 10.sp,
                            fontFamily = MonoFontFamily,
                            color = badgeBg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    fontFamily = BodyFontFamily,
                    color = InspectorTheme.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = infoText,
                    fontSize = 11.sp,
                    fontFamily = BodyFontFamily,
                    color = InspectorTheme.TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            RightChevron(
                tint = InspectorTheme.TextMuted.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// ================= CPU DETAIL SCREEN =================

@Composable
fun CpuDetailScreen(viewModel: DeviceViewModel) {
    val cpu by viewModel.cpuInfo.collectAsState()

    Scaffold(
        topBar = {
            SubScreenTopBar("Central Processor", onBack = { viewModel.navigateBack() })
        },
        containerColor = InspectorTheme.DarkBg
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Loading circular gauge
            item {
                StaggeredFadeInContainer(delayMillis = 40) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressGauge(
                            percentage = cpu.currentLoad,
                            label = String.format(Locale.getDefault(), "%.0f%%", cpu.currentLoad * 100),
                            subLabel = "Total Load",
                            gaugeColor = InspectorTheme.NeonCyan,
                            size = 180.dp
                        )
                    }
                }
            }

            // Specs Card
            item {
                StaggeredFadeInContainer(delayMillis = 120) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cpu_system_api_specs_card"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                        border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "ANDROID BUILD & CPU TELEMETRY",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = InspectorTheme.NeonCyan
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            DetailRow("SoC / Processor Model", cpu.model, highlight = true)
                            DetailRow("SoC Manufacturer", cpu.socManufacturer)
                            DetailRow("Instruction Set", "${cpu.architecture} (${if (cpu.is64Bit) "64-bit" else "32-bit"})")
                            if (cpu.supportedAbis.isNotEmpty()) {
                                DetailRow("Supported ABIs", cpu.supportedAbis.joinToString(", "))
                            }
                            DetailRow("Cores (Online / Total)", "${cpu.onlineCoreCount} / ${cpu.coreCount}")
                            if (cpu.governor != "N/A") {
                                DetailRow("CPU Governor", cpu.governor, valueColor = InspectorTheme.NeonTeal)
                            }
                            if (cpu.maxFrequencyMhz > 0L) {
                                DetailRow(
                                    "Frequency Range",
                                    "${cpu.minFrequencyMhz} – ${cpu.maxFrequencyMhz} MHz"
                                )
                            }
                            DetailRow("Operating Temp", cpu.temperature, valueColor = InspectorTheme.WarmCoral)
                            DetailRow(
                                "Thermal Status (PowerMgr)",
                                cpu.thermalStatus,
                                valueColor = if (cpu.thermalStatus.startsWith("Normal")) InspectorTheme.NeonTeal else InspectorTheme.AmberGlow
                            )
                            DetailRow("App Process CPU Time", "${cpu.processCpuTimeMs} ms")
                            DetailRow("Kernel Clock Ticks", "${cpu.clockTicksHz} Hz")
                        }
                    }
                }
            }

            // Core list heading
            item {
                Text(
                    text = "HARDWARE CORE REGISTER",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = InspectorTheme.TextMuted,
                    letterSpacing = 1.sp
                )
            }

            // Core Chips list
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    cpu.coreFrequencies.forEachIndexed { idx, freq ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                            border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(InspectorTheme.DarkBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "C$idx",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = InspectorTheme.NeonTeal
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "CPU Core #$idx",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InspectorTheme.TextWhite
                                    )
                                }
                                Text(
                                    text = freq,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (freq == "Offline" || freq == "Kernel Restricted") InspectorTheme.TextMuted else InspectorTheme.TextWhite
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

// ================= RAM DETAIL SCREEN =================

@Composable
fun RamDetailScreen(viewModel: DeviceViewModel) {
    val ram by viewModel.ramInfo.collectAsState()
    val ramHistory by viewModel.ramHistory.collectAsState()
    val isOptimizingRam by viewModel.isOptimizingRam.collectAsState()
    val ramNotice by viewModel.ramNotice.collectAsState()
    val ramPercent = (ram.usedBytes.toDouble() / ram.totalBytes.toDouble().coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)

    Scaffold(
        topBar = {
            SubScreenTopBar("System RAM Memory", onBack = { viewModel.navigateBack() })
        },
        containerColor = InspectorTheme.DarkBg
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Circular RAM gauge
            item {
                StaggeredFadeInContainer(delayMillis = 40) {
                    CircularProgressGauge(
                        percentage = ramPercent,
                        label = String.format(Locale.getDefault(), "%.0f%%", ramPercent * 100),
                        subLabel = "Memory Allocation",
                        gaugeColor = InspectorTheme.NeonCyan,
                        size = 180.dp
                    )
                }
            }

            // Real-Time RAM Monitor Card with waveform graph & live allocation bar
            item {
                StaggeredFadeInContainer(delayMillis = 100) {
                    RealtimeRamMonitorCard(
                        ram = ram,
                        ramHistory = ramHistory,
                        isOptimizing = isOptimizingRam,
                        noticeMessage = ramNotice,
                        onOptimizeClick = { viewModel.optimizeRam() }
                    )
                }
            }

            // Hardware RAM Specification Card
            item {
                StaggeredFadeInContainer(delayMillis = 160) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ram_system_api_specs_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                        border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "ACTIVITYMANAGER & HEAP SPECIFICATIONS",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = InspectorTheme.NeonCyan
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            DetailRow("Total RAM Capacity", formatBytes(ram.totalBytes), highlight = true)
                            DetailRow("Current Consumed Memory", formatBytes(ram.usedBytes), valueColor = InspectorTheme.NeonCyan)
                            DetailRow("Available Free Memory", formatBytes(ram.freeBytes), valueColor = InspectorTheme.NeonTeal)
                            DetailRow("Low Memory Warning Flag", if (ram.isLowMemory) "ACTIVE WARNING" else "NORMAL (SAFE)", valueColor = if (ram.isLowMemory) InspectorTheme.WarmCoral else InspectorTheme.NeonTeal)
                            if (ram.thresholdBytes > 0) {
                                DetailRow("Low Memory Threshold", formatBytes(ram.thresholdBytes), valueColor = InspectorTheme.AmberGlow)
                            }
                            if (ram.memoryClassMb > 0) {
                                DetailRow("App Heap Limit (Normal / Large)", "${ram.memoryClassMb} MB / ${ram.largeMemoryClassMb} MB")
                            }
                            DetailRow("Low-RAM Device Profile", if (ram.isLowRamDevice) "Yes (Android Go)" else "Standard")
                            DetailRow("App JVM Heap Used / Max", "${formatBytes(ram.appHeapUsedBytes)} / ${formatBytes(ram.appHeapMaxBytes)}")
                            DetailRow("Native Heap Allocated", formatBytes(ram.nativeHeapAllocatedBytes))
                            if (ram.cachedKernelBytes > 0L) {
                                DetailRow("Kernel Page Cache & Buffers", formatBytes(ram.cachedKernelBytes))
                            }
                            if (ram.swapTotalBytes > 0L) {
                                val swapUsed = (ram.swapTotalBytes - ram.swapFreeBytes).coerceAtLeast(0L)
                                DetailRow("ZRAM / Swap Used", "${formatBytes(swapUsed)} / ${formatBytes(ram.swapTotalBytes)}")
                            }
                        }
                    }
                }
            }

            // RAM performance & diagnostics tips
            item {
                StaggeredFadeInContainer(delayMillis = 220) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, InspectorTheme.DividerBg, RoundedCornerShape(12.dp))
                            .background(InspectorTheme.PanelBg)
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Tips",
                                tint = InspectorTheme.NeonCyan
                            )
                            Column {
                                Text(
                                    text = "System RAM Architecture Note",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.TextWhite
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Android dynamically retains cached application processes in available memory to guarantee fast switching and low latency. High allocation is standard system behavior until memory pressure triggers kernel trimming.",
                                    fontSize = 12.sp,
                                    color = InspectorTheme.TextMuted,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

// ================= BATTERY OVERVIEW SCREEN =================

fun formatTemperature(tempC: Float, useFahrenheit: Boolean): String {
    return if (useFahrenheit) {
        val tempF = (tempC * 9f / 5f) + 32f
        String.format(Locale.getDefault(), "%.1f °F", tempF)
    } else {
        String.format(Locale.getDefault(), "%.1f °C", tempC)
    }
}

@Composable
fun BatteryDetailScreen(viewModel: DeviceViewModel) {
    val battery by viewModel.batteryInfo.collectAsState()
    val sessionStats by viewModel.batterySessionStats.collectAsState()
    val thermalZones by viewModel.thermalZones.collectAsState()
    val tempHistory by viewModel.tempHistory.collectAsState()
    val isScanning by viewModel.isThermalScanning.collectAsState()
    val scanProgress by viewModel.thermalScanProgress.collectAsState()
    val thermalScore by viewModel.thermalScore.collectAsState()

    val isCoolingDown by viewModel.isCoolingDown.collectAsState()
    val coolingProgress by viewModel.coolingProgress.collectAsState()
    val coolingStage by viewModel.coolingStage.collectAsState()
    val tempDropAmount by viewModel.tempDropAmount.collectAsState()
    val initialPeakTemp by viewModel.initialPeakTemp.collectAsState()
    val useF = sessionStats.useFahrenheit

    Scaffold(
        topBar = {
            SubScreenTopBar("Battery & Thermal Lab", onBack = { viewModel.navigateBack() })
        },
        containerColor = InspectorTheme.DarkBg
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Graphic Custom Battery Drawing
            item {
                BatteryVisualIndicator(
                    percentage = battery.percentage,
                    statusText = "${battery.chargingStatus} • ${battery.chargingSpeedTier}"
                )
            }

            // BATTERY & THERMAL OPTIONS CONTROL BAR (°C/°F, Charge Target Alert, Reset Session)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("battery_options_bar"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "POWER & THERMAL OPTIONS",
                                fontSize = 11.sp,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = InspectorTheme.NeonCyan,
                                letterSpacing = 1.sp
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.toggleTemperatureUnit() },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("btn_toggle_temp_unit"),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    border = BorderStroke(1.dp, InspectorTheme.NeonCyan.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = if (useF) "UNIT: °F" else "UNIT: °C",
                                        fontSize = 11.sp,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = InspectorTheme.NeonCyan
                                    )
                                }

                                OutlinedButton(
                                    onClick = { viewModel.resetBatterySession() },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("btn_reset_battery_session"),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                                ) {
                                    Text(
                                        text = "RESET SESSION",
                                        fontSize = 11.sp,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = InspectorTheme.TextMuted
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "CHARGE LIMIT ALERT TARGET (${sessionStats.chargeAlertLimitPct}%)",
                            fontSize = 10.sp,
                            fontFamily = MonoFontFamily,
                            color = InspectorTheme.TextMuted
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(80, 85, 90, 100).forEach { target ->
                                val selected = sessionStats.chargeAlertLimitPct == target
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { viewModel.setChargeLimitTarget(target) }
                                        .testTag("btn_charge_limit_$target"),
                                    color = if (selected) InspectorTheme.NeonTeal.copy(alpha = 0.16f) else InspectorTheme.SurfaceElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (selected) InspectorTheme.NeonTeal else InspectorTheme.DividerBg)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$target%",
                                            fontSize = 12.sp,
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) InspectorTheme.NeonTeal else InspectorTheme.TextMuted
                                        )
                                    }
                                }
                            }
                        }

                        if (battery.isPluggedIn && sessionStats.chargeAlertLimitPct < 100 && battery.percentage >= sessionStats.chargeAlertLimitPct) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(InspectorTheme.AmberGlow.copy(alpha = 0.14f))
                                    .border(1.dp, InspectorTheme.AmberGlow.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Charge Target Reached: ${battery.percentage}% >= ${sessionStats.chargeAlertLimitPct}% limit. Unplug to preserve cell health.",
                                    fontSize = 11.sp,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InspectorTheme.AmberGlow
                                )
                            }
                        }
                    }
                }
            }

            // POWER FLOW PORTS CARD: CURRENT INCOMING VS CURRENT OUTGOING
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("battery_current_io_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, if (battery.isPluggedIn) InspectorTheme.NeonTeal.copy(alpha = 0.45f) else InspectorTheme.WarmCoral.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CURRENT IN & OUT PORTS",
                                fontSize = 11.sp,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = InspectorTheme.TextMuted,
                                letterSpacing = 1.sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background((if (battery.isPluggedIn) InspectorTheme.NeonTeal else InspectorTheme.WarmCoral).copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = battery.chargingSpeedTier,
                                    fontSize = 10.sp,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (battery.isPluggedIn) InspectorTheme.NeonTeal else InspectorTheme.WarmCoral
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Port 1: Current Incoming
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(InspectorTheme.SurfaceElevated)
                                    .border(
                                        1.dp,
                                        if (battery.incomingCurrentMa > 0) InspectorTheme.NeonTeal.copy(alpha = 0.45f) else InspectorTheme.DividerBg,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "PORT IN • CHARGING",
                                    fontSize = 9.sp,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.NeonTeal
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "+${battery.incomingCurrentMa} mA",
                                    fontSize = 20.sp,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (battery.incomingCurrentMa > 0) InspectorTheme.NeonTeal else InspectorTheme.TextMuted
                                )
                                Text(
                                    text = String.format(Locale.getDefault(), "+%.2f W • Peak +%d mA", battery.incomingWatts, sessionStats.peakIncomingMa),
                                    fontSize = 11.sp,
                                    fontFamily = MonoFontFamily,
                                    color = InspectorTheme.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Port 2: Current Outgoing
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(InspectorTheme.SurfaceElevated)
                                    .border(
                                        1.dp,
                                        if (battery.outgoingCurrentMa > 0) InspectorTheme.WarmCoral.copy(alpha = 0.45f) else InspectorTheme.DividerBg,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "PORT OUT • DRAIN",
                                    fontSize = 9.sp,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.WarmCoral
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "-${battery.outgoingCurrentMa} mA",
                                    fontSize = 20.sp,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (battery.outgoingCurrentMa > 0) InspectorTheme.WarmCoral else InspectorTheme.TextMuted
                                )
                                Text(
                                    text = String.format(Locale.getDefault(), "-%.2f W • Peak -%d mA", battery.outgoingWatts, sessionStats.peakOutgoingMa),
                                    fontSize = 11.sp,
                                    fontFamily = MonoFontFamily,
                                    color = InspectorTheme.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val totalMag = (battery.incomingCurrentMa + battery.outgoingCurrentMa).coerceAtLeast(1)
                        val inShare = (battery.incomingCurrentMa.toFloat() / totalMag.toFloat()).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(InspectorTheme.DividerBg)
                        ) {
                            if (inShare > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .weight(inShare.coerceAtLeast(0.01f))
                                        .background(InspectorTheme.NeonTeal)
                                )
                            }
                            if (1f - inShare > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .weight((1f - inShare).coerceAtLeast(0.01f))
                                        .background(InspectorTheme.WarmCoral)
                                )
                            }
                        }
                    }
                }
            }

            // CHARGE PERCENT & DRAIN PERCENT LIVE RATES + SESSION ACCUMULATOR
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("battery_charge_drain_percent_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "CHARGE % & DRAIN % TELEMETRY",
                            fontSize = 11.sp,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = InspectorTheme.NeonCyan,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(InspectorTheme.SurfaceElevated)
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "CHARGE RATE", fontSize = 9.sp, fontFamily = MonoFontFamily, color = InspectorTheme.TextMuted)
                                Text(
                                    text = String.format(Locale.getDefault(), "+%.1f%%/hr", battery.chargePercentPerHour),
                                    fontSize = 17.sp,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.NeonTeal
                                )
                                Text(
                                    text = "+${battery.incomingCurrentMa} mAh/hr",
                                    fontSize = 11.sp,
                                    fontFamily = MonoFontFamily,
                                    color = InspectorTheme.TextMuted
                                )
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text(text = "DRAIN RATE", fontSize = 9.sp, fontFamily = MonoFontFamily, color = InspectorTheme.TextMuted)
                                Text(
                                    text = String.format(Locale.getDefault(), "-%.1f%%/hr", battery.drainPercentPerHour),
                                    fontSize = 17.sp,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.WarmCoral
                                )
                                Text(
                                    text = "-${battery.outgoingCurrentMa} mAh/hr",
                                    fontSize = 11.sp,
                                    fontFamily = MonoFontFamily,
                                    color = InspectorTheme.TextMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(InspectorTheme.SurfaceElevated)
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "SESSION CHARGED %", fontSize = 9.sp, fontFamily = MonoFontFamily, color = InspectorTheme.TextMuted)
                                Text(
                                    text = String.format(Locale.getDefault(), "+%.2f%%", sessionStats.sessionChargedPercent),
                                    fontSize = 16.sp,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.NeonTeal
                                )
                                Text(
                                    text = String.format(Locale.getDefault(), "+%.1f mAh gained", sessionStats.sessionChargedMah),
                                    fontSize = 11.sp,
                                    fontFamily = MonoFontFamily,
                                    color = InspectorTheme.TextMuted
                                )
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text(text = "SESSION DRAINED %", fontSize = 9.sp, fontFamily = MonoFontFamily, color = InspectorTheme.TextMuted)
                                Text(
                                    text = String.format(Locale.getDefault(), "-%.2f%%", sessionStats.sessionDrainedPercent),
                                    fontSize = 16.sp,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.WarmCoral
                                )
                                Text(
                                    text = String.format(Locale.getDefault(), "-%.1f mAh used", sessionStats.sessionDrainedMah),
                                    fontSize = 11.sp,
                                    fontFamily = MonoFontFamily,
                                    color = InspectorTheme.TextMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        DetailRow("Session Start Level", "${sessionStats.sessionStartPercentage}% (Now ${battery.percentage}%)")
                        DetailRow("Charge Needed to 100%", "${100 - battery.percentage}% (${String.format(Locale.getDefault(), "%.0f mAh", battery.chargeNeededToFullMah)})", valueColor = InspectorTheme.NeonCyan)
                    }
                }
            }

            // BATTERY 1 HERO TIME & RATE ESTIMATE BANNER
            item {
                val accentColor = if (battery.isPluggedIn) InspectorTheme.NeonTeal else InspectorTheme.NeonCyan
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("battery_1_time_banner_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(accentColor.copy(alpha = 0.14f))
                                        .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = BatteryCellIcon,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "EXPECTED BATTERY TIMING",
                                        fontSize = 10.sp,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = InspectorTheme.TextMuted,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = battery.expectedTimeRemainingStr,
                                        fontSize = 16.sp,
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = InspectorTheme.TextWhite
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(accentColor.copy(alpha = 0.15f))
                                    .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = String.format(Locale.getDefault(), "%+d mA", battery.currentAmperageMa),
                                    fontSize = 12.sp,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(InspectorTheme.SurfaceElevated)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "NET RATE (%/HR)", fontSize = 9.sp, fontFamily = MonoFontFamily, color = InspectorTheme.TextMuted)
                                Text(
                                    text = String.format(Locale.getDefault(), "%+.1f%%/h", battery.chargeRatePercentPerHour),
                                    fontSize = 14.sp,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (battery.chargeRatePercentPerHour >= 0) InspectorTheme.NeonTeal else InspectorTheme.WarmCoral
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "RATE (MAH/HR)", fontSize = 9.sp, fontFamily = MonoFontFamily, color = InspectorTheme.TextMuted)
                                Text(
                                    text = String.format(Locale.getDefault(), "%+.0f mAh/h", battery.chargeRateMahPerHour),
                                    fontSize = 14.sp,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.NeonCyan
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "POWER (W)", fontSize = 9.sp, fontFamily = MonoFontFamily, color = InspectorTheme.TextMuted)
                                Text(
                                    text = String.format(Locale.getDefault(), "%.2f W", battery.wattageWatts),
                                    fontSize = 14.sp,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.AmberGlow
                                )
                            }
                        }
                    }
                }
            }

            // DUAL-COLUMN HIGH-DENSITY METRICS ROW
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Temperature Card Group
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("battery_temp_card"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                        border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(InspectorTheme.WarmCoral.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = InspectorTheme.WarmCoral,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = "THERMAL CORE",
                                    fontSize = 10.sp,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.TextMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = formatTemperature(battery.temperatureCelsius, useF),
                                fontSize = 19.sp,
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = InspectorTheme.TextWhite
                            )
                            Text(
                                text = formatTemperature(battery.temperatureCelsius, !useF),
                                fontSize = 11.sp,
                                color = InspectorTheme.TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontFamily = MonoFontFamily
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            val progress = (battery.temperatureCelsius / 60f).coerceIn(0f, 1f)
                            val barColor = when {
                                battery.temperatureCelsius < 37f -> InspectorTheme.NeonTeal
                                battery.temperatureCelsius < 45f -> InspectorTheme.AmberGlow
                                else -> InspectorTheme.WarmCoral
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(InspectorTheme.DividerBg.copy(alpha = 0.5f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(progress)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(barColor)
                                )
                            }
                        }
                    }

                    // Power & Health Retention Card Group
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("battery_health_capacity_card"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                        border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(InspectorTheme.NeonCyan.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = InspectorTheme.NeonCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = "HEALTH RETENTION",
                                    fontSize = 10.sp,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.TextMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "${battery.healthEstimate}%",
                                fontSize = 19.sp,
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = InspectorTheme.TextWhite
                            )
                            Text(
                                text = battery.healthStatus.uppercase(Locale.getDefault()),
                                fontSize = 11.sp,
                                color = InspectorTheme.NeonTeal,
                                fontWeight = FontWeight.Bold,
                                fontFamily = MonoFontFamily
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(InspectorTheme.DividerBg.copy(alpha = 0.5f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(battery.healthEstimate / 100f)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(InspectorTheme.NeonCyan)
                                )
                            }
                        }
                    }
                }
            }

            // Section 1: Charging & Plugged Details
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "CHARGING & POWER SOURCE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = MonoFontFamily,
                            color = InspectorTheme.NeonCyan,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        DetailRow("Charging Status", battery.chargingStatus, highlight = true)
                        DetailRow("Plugged In", if (battery.isPluggedIn) "YES" else "NO", valueColor = if (battery.isPluggedIn) InspectorTheme.NeonTeal else InspectorTheme.TextMuted)
                        DetailRow("Connection Type", battery.plugTypeDetail)
                        DetailRow("Power Source", battery.powerSource)
                    }
                }
            }

            // Section 2: Electrical & Current Parameters (Voltage, Amperage, Wattage)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "ELECTRICAL PARAMETERS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = MonoFontFamily,
                            color = InspectorTheme.AmberGlow,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        DetailRow("Terminal Voltage", String.format(Locale.getDefault(), "%.3f V (%d mV)", battery.voltageVolts, battery.voltageMillivolts), highlight = true)
                        DetailRow("Net Amperage (Current)", String.format(Locale.getDefault(), "%+d mA", battery.currentAmperageMa), valueColor = if (battery.currentAmperageMa >= 0) InspectorTheme.NeonTeal else InspectorTheme.WarmCoral)
                        DetailRow("Average Amperage", String.format(Locale.getDefault(), "%+d mA", battery.averageAmperageMa))
                        DetailRow("Calculated Power Draw", String.format(Locale.getDefault(), "%.2f Watts", battery.wattageWatts), valueColor = InspectorTheme.AmberGlow)
                    }
                }
            }

            // Section 3: Battery Capacity & Energy Drain (mAh, mWh, Needed charge)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "CELL CAPACITY & ENERGY DRAIN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = MonoFontFamily,
                            color = InspectorTheme.NeonTeal,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        DetailRow("Current Remaining Capacity", String.format(Locale.getDefault(), "%.0f mAh", battery.remainingCapacityMah), highlight = true)
                        DetailRow("Charge Needed to 100%", String.format(Locale.getDefault(), "%.0f mAh", battery.chargeNeededToFullMah), valueColor = InspectorTheme.NeonCyan)
                        DetailRow("Design Capacity", String.format(Locale.getDefault(), "%.0f mAh", battery.designCapacityMah))
                        DetailRow("Stored Energy Counter", String.format(Locale.getDefault(), "%.2f Wh (%.0f mWh)", battery.energyCounterMwh / 1000.0, battery.energyCounterMwh))
                        DetailRow("Estimated Charge Cycles", "${battery.chargeCycleEstimate} cycles")
                    }
                }
            }

            // Section 4: Health, Tech & Temperature
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "HEALTH & CHEMISTRY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = MonoFontFamily,
                            color = InspectorTheme.TextMuted,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        DetailRow("Health Retention Rate", "${battery.healthEstimate}%", highlight = true)
                        DetailRow("Battery Health Status", battery.healthStatus, valueColor = InspectorTheme.NeonTeal)
                        DetailRow("Cell Technology", battery.technology)
                        DetailRow("Battery Temperature", "${formatTemperature(battery.temperatureCelsius, useF)} (${formatTemperature(battery.temperatureCelsius, !useF)})", valueColor = InspectorTheme.WarmCoral)
                        DetailRow("System Thermal Zone State", thermalZones.thermalState, valueColor = InspectorTheme.NeonTeal)
                    }
                }
            }

            // THERMAL MONITOR BREAKDOWN BANNER
            item {
                val stateColor = when (thermalZones.thermalState) {
                    "OPTIMAL" -> InspectorTheme.NeonTeal
                    "MODERATE" -> InspectorTheme.NeonCyan
                    "WARM" -> InspectorTheme.AmberGlow
                    else -> InspectorTheme.WarmCoral
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("phone_temperature_monitor_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, stateColor.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(stateColor.copy(alpha = 0.12f))
                                        .border(1.dp, stateColor.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = stateColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "PHONE THERMAL ZONE MONITOR",
                                        fontSize = 10.sp,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = InspectorTheme.TextMuted,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = "CORE THERMAL: ${thermalZones.thermalState}",
                                        fontSize = 14.sp,
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = stateColor
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(stateColor.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = formatTemperature(thermalZones.batteryTempC, useF),
                                    fontSize = 12.sp,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = stateColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.Start) {
                                Text(text = "BATTERY CELL", fontSize = 9.sp, fontFamily = MonoFontFamily, color = InspectorTheme.TextMuted)
                                Text(text = formatTemperature(thermalZones.batteryTempC, useF), fontSize = 14.sp, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, color = InspectorTheme.TextWhite)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "CPU / SOC CORE", fontSize = 9.sp, fontFamily = MonoFontFamily, color = InspectorTheme.TextMuted)
                                Text(text = formatTemperature(thermalZones.cpuTempC, useF), fontSize = 14.sp, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, color = InspectorTheme.AmberGlow)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "BOARD / AMBIENT", fontSize = 9.sp, fontFamily = MonoFontFamily, color = InspectorTheme.TextMuted)
                                Text(text = formatTemperature(thermalZones.boardTempC, useF), fontSize = 14.sp, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, color = InspectorTheme.NeonCyan)
                            }
                        }
                    }
                }
            }

            // REAL-TIME THERMAL OSCILLOSCOPE GRAPH
            item {
                RealtimeThermalGraph(tempHistory = tempHistory, useFahrenheit = useF)
            }

            // REAL-TIME TEMPERATURE DROP CONTROLLER CARD
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("temp_drop_controller_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, if (isCoolingDown) InspectorTheme.NeonTeal else InspectorTheme.DividerBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(InspectorTheme.NeonTeal.copy(alpha = 0.14f))
                                        .border(1.dp, InspectorTheme.NeonTeal.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        tint = InspectorTheme.NeonTeal,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "REAL-TIME TEMPERATURE DROP",
                                        fontSize = 10.sp,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = InspectorTheme.TextMuted,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = if (isCoolingDown) "ACTIVE COOLING IN PROGRESS" else "THERMAL DISSIPATION ENGINE",
                                        fontSize = 13.sp,
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCoolingDown) InspectorTheme.NeonTeal else InspectorTheme.TextWhite
                                    )
                                }
                            }

                            if (tempDropAmount > 0f) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(InspectorTheme.NeonTeal.copy(alpha = 0.18f))
                                        .border(1.dp, InspectorTheme.NeonTeal, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    val dropVal = if (useF) tempDropAmount * 9f / 5f else tempDropAmount
                                    val unitStr = if (useF) "°F" else "°C"
                                    Text(
                                        text = String.format(Locale.getDefault(), "-%.1f%s", dropVal, unitStr),
                                        fontSize = 12.sp,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = InspectorTheme.NeonTeal
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(InspectorTheme.SurfaceElevated)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "PEAK TEMP", fontSize = 9.sp, fontFamily = MonoFontFamily, color = InspectorTheme.TextMuted)
                                Text(
                                    text = formatTemperature(if (initialPeakTemp > 0f) initialPeakTemp else battery.temperatureCelsius, useF),
                                    fontSize = 14.sp,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.WarmCoral
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Drop Indicator",
                                tint = InspectorTheme.NeonTeal,
                                modifier = Modifier.size(22.dp)
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "CURRENT TEMP", fontSize = 9.sp, fontFamily = MonoFontFamily, color = InspectorTheme.TextMuted)
                                Text(
                                    text = formatTemperature(battery.temperatureCelsius, useF),
                                    fontSize = 14.sp,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.NeonCyan
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "DROP DELTA", fontSize = 9.sp, fontFamily = MonoFontFamily, color = InspectorTheme.TextMuted)
                                val dropVal = if (useF) tempDropAmount * 9f / 5f else tempDropAmount
                                val unitStr = if (useF) "°F" else "°C"
                                Text(
                                    text = String.format(Locale.getDefault(), "-%.1f%s", dropVal, unitStr),
                                    fontSize = 14.sp,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.NeonTeal
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (isCoolingDown) {
                            Text(
                                text = coolingStage,
                                fontSize = 11.sp,
                                fontFamily = MonoFontFamily,
                                color = InspectorTheme.NeonTeal,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { coolingProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = InspectorTheme.NeonTeal,
                                trackColor = InspectorTheme.DividerBg
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        Button(
                            onClick = { viewModel.startRealTimeCoolDown() },
                            enabled = !isCoolingDown,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_trigger_temp_drop"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = InspectorTheme.NeonTeal,
                                contentColor = InspectorTheme.DarkBg
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (isCoolingDown) "COOLING DOWN IN PROGRESS..." else "TRIGGER REAL-TIME TEMP DROP",
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = MonoFontFamily,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // THERMAL DIAGNOSTIC & HEALTH PROBE BUTTON
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Button(
                            onClick = { viewModel.runThermalTest() },
                            enabled = !isScanning,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_run_thermal_diagnostic"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = InspectorTheme.NeonCyan,
                                contentColor = InspectorTheme.DarkBg
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (isScanning) "SCANNING THERMAL ZONES..." else "RUN THERMAL & BATTERY DIAGNOSTIC",
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = MonoFontFamily,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (isScanning) {
                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { scanProgress },
                                modifier = Modifier.fillMaxWidth(),
                                color = InspectorTheme.NeonCyan,
                                trackColor = InspectorTheme.DividerBg
                            )
                        }

                        if (thermalScore != null && !isScanning) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "THERMAL EFFICIENCY RATING",
                                    fontSize = 11.sp,
                                    fontFamily = MonoFontFamily,
                                    color = InspectorTheme.TextMuted
                                )
                                Text(
                                    text = "$thermalScore / 100 EXCELLENT",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = MonoFontFamily,
                                    color = InspectorTheme.NeonTeal
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RealtimeThermalGraph(tempHistory: List<Float>, useFahrenheit: Boolean = false) {
    val history = if (tempHistory.isEmpty()) listOf(32f) else tempHistory
    val minTemp = (history.minOrNull() ?: 30f) - 1.5f
    val maxTemp = (history.maxOrNull() ?: 40f) + 1.5f
    val range = (maxTemp - minTemp).coerceAtLeast(1.0f)

    val neonColor = InspectorTheme.NeonCyan
    val dividerColor = InspectorTheme.DividerBg

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .testTag("realtime_thermal_graph_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
        border = BorderStroke(1.dp, InspectorTheme.DividerBg)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIVE THERMAL WAVEFORM",
                    fontSize = 10.sp,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = InspectorTheme.TextMuted
                )
                Text(
                    text = "CURRENT: ${formatTemperature(history.last(), useFahrenheit)}",
                    fontSize = 11.sp,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = InspectorTheme.NeonCyan
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                val gridLines = 3
                for (i in 0..gridLines) {
                    val y = h * (i.toFloat() / gridLines)
                    drawLine(
                        color = dividerColor.copy(alpha = 0.45f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                }

                if (history.size > 1) {
                    val points = history.mapIndexed { idx, valC ->
                        val x = w * (idx.toFloat() / (history.size - 1))
                        val y = h - (h * ((valC - minTemp) / range))
                        Offset(x, y)
                    }

                    for (i in 0 until points.size - 1) {
                        drawLine(
                            color = neonColor,
                            start = points[i],
                            end = points[i + 1],
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    points.forEach { pt ->
                        drawCircle(
                            color = neonColor,
                            radius = 3.dp.toPx(),
                            center = pt
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RealtimeRamGraph(ramHistory: List<Float>) {
    val history = if (ramHistory.isEmpty()) listOf(0.5f) else ramHistory
    val neonColor = InspectorTheme.NeonCyan
    val dividerColor = InspectorTheme.DividerBg

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .testTag("realtime_ram_graph_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
        border = BorderStroke(1.dp, InspectorTheme.DividerBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(InspectorTheme.NeonCyan)
                    )
                    Text(
                        text = "LIVE RAM CONSUMPTION WAVEFORM",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = InspectorTheme.TextMuted
                    )
                }
                val latestPct = (history.lastOrNull() ?: 0f) * 100f
                Text(
                    text = String.format(Locale.getDefault(), "%.1f%% LOAD", latestPct),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = InspectorTheme.NeonCyan
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val width = size.width
                val height = size.height

                // Draw background grid lines
                for (i in 1..3) {
                    val y = height * (i / 4f)
                    drawLine(
                        color = dividerColor.copy(alpha = 0.3f),
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                }

                if (history.size >= 2) {
                    val stepX = width / (history.size - 1)
                    val strokePath = Path()
                    val fillPath = Path()

                    fillPath.moveTo(0f, height)

                    for (i in history.indices) {
                        val pct = history[i].coerceIn(0f, 1f)
                        val x = i * stepX
                        // 0% at bottom, 100% at top
                        val y = height - (pct * height * 0.82f) - (height * 0.08f)

                        if (i == 0) {
                            strokePath.moveTo(x, y)
                            fillPath.lineTo(x, y)
                        } else {
                            val prevX = (i - 1) * stepX
                            val prevPct = history[i - 1].coerceIn(0f, 1f)
                            val prevY = height - (prevPct * height * 0.82f) - (height * 0.08f)

                            val cx = (prevX + x) / 2f
                            strokePath.cubicTo(cx, prevY, cx, y, x, y)
                            fillPath.cubicTo(cx, prevY, cx, y, x, y)
                        }
                    }

                    fillPath.lineTo(width, height)
                    fillPath.close()

                    // Fill under path
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                neonColor.copy(alpha = 0.25f),
                                neonColor.copy(alpha = 0.02f)
                            )
                        )
                    )

                    // Draw stroke path
                    drawPath(
                        path = strokePath,
                        color = neonColor,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Latest point pulse
                    val lastPct = history.last().coerceIn(0f, 1f)
                    val lastX = width
                    val lastY = height - (lastPct * height * 0.82f) - (height * 0.08f)

                    drawCircle(
                        color = neonColor.copy(alpha = 0.35f),
                        radius = 8.dp.toPx(),
                        center = Offset(lastX, lastY)
                    )
                    drawCircle(
                        color = neonColor,
                        radius = 4.dp.toPx(),
                        center = Offset(lastX, lastY)
                    )
                }
            }
        }
    }
}

@Composable
fun RealtimeRamMonitorCard(
    ram: RamInfo,
    ramHistory: List<Float>,
    isOptimizing: Boolean,
    noticeMessage: String?,
    onOptimizeClick: () -> Unit
) {
    val ramPercent = (ram.usedBytes.toDouble() / ram.totalBytes.toDouble().coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
    val totalGiga = ram.totalBytes / (1024.0 * 1024.0 * 1024.0)

    val statusText = when {
        ram.isLowMemory || ramPercent > 0.85f -> "HIGH CONSUMPTION"
        ramPercent > 0.70f -> "MODERATE ALLOCATION"
        else -> "HEALTHY ALLOCATION"
    }

    val statusColor = when {
        ram.isLowMemory || ramPercent > 0.85f -> InspectorTheme.WarmCoral
        ramPercent > 0.70f -> InspectorTheme.AmberGlow
        else -> InspectorTheme.NeonCyan
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .drawCyberCorners(statusColor, 0.9f)
            .testTag("realtime_ram_monitor_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
        border = BorderStroke(1.5.dp, statusColor.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .border(1.dp, statusColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "REAL-TIME RAM USAGE MONITOR",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = InspectorTheme.TextMuted,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "ACTIVE SYSTEM MEMORY TELEMETRY",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = InspectorTheme.TextWhite
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.18f))
                        .border(1.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusText,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3 Key Memory Readout Metrics
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(InspectorTheme.DarkBg.copy(alpha = 0.6f))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "TOTAL RAM", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = InspectorTheme.TextMuted)
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f GB", totalGiga),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InspectorTheme.TextWhite
                    )
                }

                Divider(
                    modifier = Modifier
                        .height(28.dp)
                        .width(1.dp),
                    color = InspectorTheme.DividerBg
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "CONSUMED", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = InspectorTheme.TextMuted)
                    Text(
                        text = "${formatBytes(ram.usedBytes)} (${(ramPercent * 100).toInt()}%)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InspectorTheme.NeonCyan
                    )
                }

                Divider(
                    modifier = Modifier
                        .height(28.dp)
                        .width(1.dp),
                    color = InspectorTheme.DividerBg
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "FREE CAPACITY", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = InspectorTheme.TextMuted)
                    Text(
                        text = formatBytes(ram.freeBytes),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InspectorTheme.NeonTeal
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Live Waveform Canvas Graph
            RealtimeRamGraph(ramHistory = ramHistory)

            Spacer(modifier = Modifier.height(14.dp))

            // Segmented Memory Breakdown Bar
            Text(
                text = "MEMORY ALLOCATION BREAKDOWN",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = InspectorTheme.TextMuted
            )
            Spacer(modifier = Modifier.height(6.dp))

            val totalBytesF = ram.totalBytes.toFloat().coerceAtLeast(1f)
            val cachedRatio = if (ram.cachedKernelBytes > 0L) {
                (ram.cachedKernelBytes.toFloat() / totalBytesF).coerceIn(0.02f, 0.45f)
            } else {
                0f
            }
            val freeRatio = (ram.freeBytes.toFloat() / totalBytesF).coerceIn(0.02f, 0.95f)
            val activeRatio = (1f - freeRatio - cachedRatio).coerceAtLeast(0.02f)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(InspectorTheme.DarkBg)
            ) {
                Box(modifier = Modifier.fillMaxHeight().weight(activeRatio).background(InspectorTheme.NeonCyan))
                if (cachedRatio > 0f) {
                    Box(modifier = Modifier.fillMaxHeight().weight(cachedRatio).background(InspectorTheme.NeonBlue))
                }
                Box(modifier = Modifier.fillMaxHeight().weight(freeRatio).background(InspectorTheme.NeonTeal))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RamBreakdownLegend(label = "Active", color = InspectorTheme.NeonCyan, valStr = "${(activeRatio * 100).toInt()}%")
                if (cachedRatio > 0f) {
                    RamBreakdownLegend(label = "Cached", color = InspectorTheme.NeonBlue, valStr = "${(cachedRatio * 100).toInt()}%")
                }
                RamBreakdownLegend(label = "Free RAM", color = InspectorTheme.NeonTeal, valStr = "${(freeRatio * 100).toInt()}%")
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (noticeMessage != null) {
                Text(
                    text = noticeMessage,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InspectorTheme.NeonTeal,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = onOptimizeClick,
                enabled = !isOptimizing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("btn_trim_ram_memory"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = InspectorTheme.NeonCyan,
                    contentColor = InspectorTheme.DarkBg
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (isOptimizing) "OPTIMIZING & TRIMMING HEAP..." else "TRIM CACHED RAM & RELEASE HEAP",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun RamBreakdownLegend(label: String, color: Color, valStr: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = "$label: $valStr",
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            color = InspectorTheme.TextMuted
        )
    }
}

@Composable
fun BatteryVisualIndicator(percentage: Int, statusText: String) {
    val animatedPercentage by animateFloatAsState(
        targetValue = percentage.toFloat(),
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label = "battery"
    )
    val isCharging = statusText.lowercase().contains("charge") || statusText.lowercase().contains("plugged")

    val infiniteTransition = rememberInfiniteTransition(label = "chargingAnim")
    val flowOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flowOffset"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Horizontal Battery Core Cylinder
            Box(
                modifier = Modifier
                    .width(180.dp)
                    .height(84.dp)
                    .border(3.dp, InspectorTheme.TextWhite, RoundedCornerShape(12.dp))
                    .padding(6.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                // Segmented 5-block fuel cell representation
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val segmentsCount = 5
                    val segmentThresholdPercent = 100f / segmentsCount
                    val barColor = when {
                        percentage < 20 -> InspectorTheme.WarmCoral
                        percentage < 45 -> InspectorTheme.AmberGlow
                        else -> InspectorTheme.NeonTeal
                    }
                    
                    for (i in 0 until segmentsCount) {
                        val segmentMinPercent = i * segmentThresholdPercent
                        val activeFraction = ((animatedPercentage - segmentMinPercent) / segmentThresholdPercent).coerceIn(0f, 1f)
                        
                        // If charging, make a traveling energy bubble wave
                        val waveGlowMultiplier = if (isCharging) {
                            val targetPos = flowOffset * segmentsCount
                            val distance = kotlin.math.abs(i.toFloat() - targetPos)
                            val factor = (1.5f - distance).coerceIn(0.4f, 1.5f)
                            factor
                        } else {
                            1f
                        }
                        
                        if (activeFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                barColor.copy(alpha = (activeFraction * 0.4f * waveGlowMultiplier).coerceIn(0f, 1f)),
                                                barColor.copy(alpha = (activeFraction * waveGlowMultiplier).coerceIn(0f, 1f))
                                            )
                                        )
                                    )
                            )
                        } else {
                            // If charging, maybe dim cells also show small flowing ghost energy!
                            val ghostAlpha = if (isCharging) {
                                val targetPos = flowOffset * segmentsCount
                                val distance = kotlin.math.abs(i.toFloat() - targetPos)
                                val factor = (1.5f - distance).coerceIn(0f, 1.5f)
                                (0.15f * factor).coerceIn(0.05f, 0.25f)
                            } else {
                                0.25f
                            }
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (isCharging) barColor.copy(alpha = ghostAlpha)
                                        else InspectorTheme.DividerBg.copy(alpha = 0.25f)
                                    )
                            )
                        }
                    }
                }

                // Centered text
                val amberColor = InspectorTheme.AmberGlow
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isCharging) {
                            Canvas(modifier = Modifier.size(16.dp)) {
                                val w = size.width
                                val h = size.height
                                val path = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(w * 0.55f, h * 0.05f)
                                    lineTo(w * 0.25f, h * 0.55f)
                                    lineTo(w * 0.55f, h * 0.55f)
                                    lineTo(w * 0.45f, h * 0.95f)
                                    lineTo(w * 0.75f, h * 0.45f)
                                    lineTo(w * 0.45f, h * 0.45f)
                                    close()
                                }
                                drawPath(path = path, color = amberColor)
                            }
                        }
                        Text(
                            text = "$percentage%",
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.White
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(10.dp))
            
            Text(
                text = "STATUS: ${statusText.uppercase()}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = InspectorTheme.TextMuted,
                letterSpacing = 1.sp
            )
        }
        
        // Positive terminal node drawn to the right of battery cylinder
        Box(
            modifier = Modifier
                .offset(x = 92.dp)
                .size(height = 24.dp, width = 8.dp)
                .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                .background(InspectorTheme.TextWhite)
        )
    }
}

// ================= STORAGE SHIELD SCREEN =================

@Composable
fun StorageDetailScreen(viewModel: DeviceViewModel) {
    val storage by viewModel.storageInfo.collectAsState()
    val storagePercent = (storage.usedBytes.toDouble() / storage.totalBytes.toDouble().coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)

    Scaffold(
        topBar = {
            SubScreenTopBar("Physical Storage", onBack = { viewModel.navigateBack() })
        },
        containerColor = InspectorTheme.DarkBg
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            item {
                StaggeredFadeInContainer(delayMillis = 40) {
                    CircularProgressGauge(
                        percentage = storagePercent,
                        label = String.format(Locale.getDefault(), "%.0f%%", storagePercent * 100),
                        subLabel = "Internal Usage",
                        gaugeColor = InspectorTheme.AmberGlow,
                        size = 180.dp
                    )
                }
            }

            item {
                val animStoragePercent by animateFloatAsState(
                    targetValue = storagePercent,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "storageProgress"
                )

                StaggeredFadeInContainer(delayMillis = 80) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "INTERNAL PARTITION RATIO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = InspectorTheme.TextMuted,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp)
                                .clip(CircleShape)
                                .background(InspectorTheme.PanelBg)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animStoragePercent)
                                    .clip(CircleShape)
                                    .background(InspectorTheme.AmberGlow)
                            )
                        }
                    }
                }
            }

            // Internal Data Partition (StatFs)
            item {
                StaggeredFadeInContainer(delayMillis = 120) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("storage_statfs_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                        border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "INTERNAL DATA PARTITION (StatFs)",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = InspectorTheme.AmberGlow
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            DetailRow("Partition Total", formatBytes(storage.totalBytes), highlight = true)
                            DetailRow("Allocated / Used", formatBytes(storage.usedBytes), valueColor = InspectorTheme.WarmCoral)
                            DetailRow("Available Free Space", formatBytes(storage.freeBytes), valueColor = InspectorTheme.NeonTeal)
                            if (storage.blockSizeBytes > 0L) {
                                DetailRow("Filesystem Block Size", "${storage.blockSizeBytes} bytes")
                                DetailRow("Available / Total Blocks", "${storage.availableBlocks} / ${storage.totalBlocks}")
                            }
                        }
                    }
                }
            }

            // StorageStatsManager & System Root Partition
            item {
                StaggeredFadeInContainer(delayMillis = 160) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("storage_system_api_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                        border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "STORAGE STATS & SYSTEM PARTITION",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = InspectorTheme.NeonCyan
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            DetailRow("Hardware Reported Capacity", formatBytes(storage.hardwareTotalBytes), highlight = true)
                            DetailRow("Hardware Reported Free", formatBytes(storage.hardwareFreeBytes), valueColor = InspectorTheme.NeonTeal)
                            if (storage.systemTotalBytes > 0L) {
                                DetailRow("System / Root Partition", "${formatBytes(storage.systemFreeBytes)} free / ${formatBytes(storage.systemTotalBytes)}")
                            }
                            DetailRow("External Storage State", storage.externalStorageState.uppercase(Locale.getDefault()))
                        }
                    }
                }
            }

            // Mounted Storage Volumes (StorageManager)
            if (storage.volumes.isNotEmpty()) {
                item {
                    Text(
                        text = "MOUNTED STORAGE VOLUMES (${storage.volumes.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = InspectorTheme.TextMuted,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        storage.volumes.forEach { vol ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                                border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = vol.description,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InspectorTheme.TextWhite,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(InspectorTheme.NeonTeal.copy(alpha = 0.15f))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = vol.state.uppercase(Locale.getDefault()),
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                color = InspectorTheme.NeonTeal
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    val flags = buildList {
                                        if (vol.isPrimary) add("Primary")
                                        if (vol.isRemovable) add("Removable") else add("Fixed")
                                        if (vol.isEmulated) add("Emulated") else add("Physical")
                                    }.joinToString(" • ")
                                    DetailRow("Volume Attributes", flags)
                                    if (vol.totalBytes > 0L) {
                                        DetailRow("Capacity", "${formatBytes(vol.freeBytes)} free / ${formatBytes(vol.totalBytes)}", valueColor = InspectorTheme.NeonCyan)
                                    }
                                    if (!vol.path.isNullOrBlank()) {
                                        DetailRow("Mount Path", vol.path)
                                    }
                                    if (!vol.uuid.isNullOrBlank()) {
                                        DetailRow("Volume UUID", vol.uuid)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

// ================= NETWORK TELEMETRY SCREEN =================

@Composable
fun NetworkDetailScreen(viewModel: DeviceViewModel) {
    val network by viewModel.networkInfo.collectAsState()
    val netHistory by viewModel.networkHistory.collectAsState()
    val pingLatency by viewModel.pingLatencyMs.collectAsState()
    val isPinging by viewModel.isPinging.collectAsState()
    val pingLogs by viewModel.pingLogs.collectAsState()
    val speedState by viewModel.speedTestState.collectAsState()

    Scaffold(
        topBar = {
            SubScreenTopBar("Network & Speed Test", onBack = { viewModel.navigateBack() })
        },
        containerColor = InspectorTheme.DarkBg
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // 1. INTERNET SPEED CHECK (DOWNLOAD, UPLOAD, PING) CARD
            item {
                InternetSpeedTestCard(
                    speedState = speedState,
                    onStartTest = { viewModel.runInternetSpeedTest() },
                    onCancelTest = { viewModel.cancelSpeedTest() }
                )
            }

            // 2. REAL-TIME NETWORK STATUS & WI-FI SSID CARD
            item {
                RealtimeNetworkStatusCard(network = network)
            }

            // 3. REAL-TIME NETWORK THROUGHPUT GRAPH CARD
            item {
                RealtimeNetworkGraphCard(network = network, history = netHistory)
            }

            // 4. NETWORK SPECIFICATIONS & GATEWAY DETAILS CARD
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = InspectorTheme.NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "CONNECTION SPECIFICATIONS",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = InspectorTheme.TextMuted,
                                letterSpacing = 1.sp
                            )
                        }

                        DetailRow("Active Wi-Fi SSID", network.wifiSsid, highlight = true)
                        DetailRow("BSSID (Access Point)", network.wifiBssid, valueColor = InspectorTheme.TextMuted)
                        DetailRow("Signal Quality", "${network.wifiSignalPercent}% (${network.wifiRssiDbm} dBm)", valueColor = InspectorTheme.NeonTeal)
                        DetailRow("Wi-Fi Frequency", network.wifiFrequencyGhz)
                        DetailRow("Link Negotiation Speed", "${network.wifiLinkSpeedMbps} Mbps", valueColor = InspectorTheme.NeonBlue)
                        DetailRow("IPv4 Gateway Address", network.ipAddress, valueColor = InspectorTheme.NeonTeal)
                        DetailRow("Cellular Carrier", network.cellularCarrier)
                        DetailRow("Cellular Signal", "${network.cellularSignalBars}/4 Bars")
                        DetailRow("Internet Reachability", if (network.isInternetAvailable) "ONLINE (ACTIVE)" else "LOCAL ONLY")
                    }
                }
            }

            // 4. LATENCY & ICMP PING DIAGNOSTICS UNIT
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawCyberCorners(InspectorTheme.NeonTeal, 0.8f)
                        .testTag("ping_diagnostics_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = InspectorTheme.NeonTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "ICMP LATENCY PROBE",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.TextMuted
                                )
                            }

                            if (pingLatency != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(InspectorTheme.NeonTeal.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${pingLatency} ms RTT",
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = InspectorTheme.NeonTeal
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.runNetworkPingTest() },
                            enabled = !isPinging,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("btn_ping_latency_test"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = InspectorTheme.NeonTeal,
                                contentColor = InspectorTheme.DarkBg
                            )
                        ) {
                            if (isPinging) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = InspectorTheme.DarkBg,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("PINGING 8.8.8.8...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("START LATENCY DIAGNOSTIC TEST", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        if (pingLogs.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(InspectorTheme.DarkBg)
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    pingLogs.forEach { logLine ->
                                        Text(
                                            text = logLine,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = if (logLine.contains("rtt") || logLine.contains("0%")) InspectorTheme.NeonTeal else InspectorTheme.TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun SpeedometerGauge(
    currentValue: Float,
    stage: SpeedTestStage,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val animatedValue by animateFloatAsState(
        targetValue = currentValue,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "gauge_val"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp),
        contentAlignment = Alignment.Center
    ) {
        val dividerBg = InspectorTheme.DividerBg
        val neonCyan = InspectorTheme.NeonCyan
        val neonTeal = InspectorTheme.NeonTeal
        val amberGlow = InspectorTheme.AmberGlow

        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.72f)
            val radius = size.width.coerceAtMost(size.height) * 0.42f
            val strokeWidth = 12.dp.toPx()

            // Track arc
            drawArc(
                color = dividerBg.copy(alpha = 0.5f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                size = Size(radius * 2, radius * 2),
                topLeft = Offset(center.x - radius, center.y - radius)
            )

            // Dynamic progress sweep arc
            val sweepRatio = (animatedValue / 300f).coerceIn(0f, 1f)
            val activeSweepAngle = 180f * sweepRatio
            val gaugeColor = when (stage) {
                SpeedTestStage.PING -> neonTeal
                SpeedTestStage.DOWNLOAD -> neonCyan
                SpeedTestStage.UPLOAD -> amberGlow
                SpeedTestStage.COMPLETE -> neonTeal
                else -> neonCyan
            }

            if (activeSweepAngle > 0f) {
                drawArc(
                    brush = Brush.horizontalGradient(
                        colors = listOf(neonTeal, neonCyan, amberGlow)
                    ),
                    startAngle = 180f,
                    sweepAngle = activeSweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth + 2.dp.toPx(), cap = StrokeCap.Round),
                    size = Size(radius * 2, radius * 2),
                    topLeft = Offset(center.x - radius, center.y - radius)
                )
            }

            // Ticks
            val tickCount = 10
            for (i in 0..tickCount) {
                val angleRad = Math.toRadians((180.0 + (i * 180.0 / tickCount)))
                val innerR = radius - 14.dp.toPx()
                val outerR = radius - 6.dp.toPx()
                val startX = center.x + innerR * Math.cos(angleRad).toFloat()
                val startY = center.y + innerR * Math.sin(angleRad).toFloat()
                val endX = center.x + outerR * Math.cos(angleRad).toFloat()
                val endY = center.y + outerR * Math.sin(angleRad).toFloat()
                drawLine(
                    color = if (i.toFloat() / tickCount <= sweepRatio) gaugeColor else dividerBg,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }

        // Center overlay text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 22.dp)
        ) {
            Text(
                text = when (stage) {
                    SpeedTestStage.PING -> "PINGING"
                    SpeedTestStage.DOWNLOAD -> "DOWNLOAD"
                    SpeedTestStage.UPLOAD -> "UPLOAD"
                    SpeedTestStage.COMPLETE -> "SPEED RATING"
                    else -> "READY"
                },
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = InspectorTheme.TextMuted,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (stage == SpeedTestStage.IDLE && currentValue == 0f) "0.0" else String.format(Locale.getDefault(), "%.1f", currentValue),
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                color = InspectorTheme.TextWhite
            )
            Text(
                text = "Mbps",
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = InspectorTheme.NeonCyan
            )
        }
    }
}

@Composable
fun InternetSpeedTestCard(
    speedState: SpeedTestState,
    onStartTest: () -> Unit,
    onCancelTest: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .drawCyberCorners(InspectorTheme.NeonCyan, 1.0f)
            .testTag("internet_speed_test_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
        border = BorderStroke(1.dp, InspectorTheme.DividerBg)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(InspectorTheme.NeonCyan.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Speed Check",
                            tint = InspectorTheme.NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "INTERNET SPEED CHECK",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = InspectorTheme.TextWhite,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = speedState.serverName,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = InspectorTheme.TextMuted
                        )
                    }
                }

                if (speedState.stage != SpeedTestStage.IDLE) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                when (speedState.stage) {
                                    SpeedTestStage.PING -> InspectorTheme.NeonTeal.copy(alpha = 0.2f)
                                    SpeedTestStage.DOWNLOAD -> InspectorTheme.NeonCyan.copy(alpha = 0.2f)
                                    SpeedTestStage.UPLOAD -> InspectorTheme.AmberGlow.copy(alpha = 0.2f)
                                    SpeedTestStage.COMPLETE -> InspectorTheme.NeonTeal.copy(alpha = 0.2f)
                                    else -> InspectorTheme.DividerBg
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = speedState.stage.name,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = when (speedState.stage) {
                                SpeedTestStage.PING -> InspectorTheme.NeonTeal
                                SpeedTestStage.DOWNLOAD -> InspectorTheme.NeonCyan
                                SpeedTestStage.UPLOAD -> InspectorTheme.AmberGlow
                                SpeedTestStage.COMPLETE -> InspectorTheme.NeonTeal
                                else -> InspectorTheme.TextMuted
                            }
                        )
                    }
                }
            }

            // Interactive Gauge Display
            val displayValue = if (speedState.stage == SpeedTestStage.COMPLETE) speedState.downloadMbps else speedState.currentMbps
            SpeedometerGauge(
                currentValue = displayValue,
                stage = speedState.stage,
                progress = speedState.progress
            )

            // Status message & linear progress indicator
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = speedState.statusText,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = InspectorTheme.NeonCyan,
                        fontWeight = FontWeight.Medium
                    )
                    if (speedState.stage != SpeedTestStage.IDLE && speedState.stage != SpeedTestStage.COMPLETE) {
                        Text(
                            text = "${(speedState.progress * 100).toInt()}%",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = InspectorTheme.TextMuted
                        )
                    }
                }

                if (speedState.stage != SpeedTestStage.IDLE && speedState.stage != SpeedTestStage.COMPLETE) {
                    LinearProgressIndicator(
                        progress = { speedState.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = when (speedState.stage) {
                            SpeedTestStage.PING -> InspectorTheme.NeonTeal
                            SpeedTestStage.DOWNLOAD -> InspectorTheme.NeonCyan
                            SpeedTestStage.UPLOAD -> InspectorTheme.AmberGlow
                            else -> InspectorTheme.NeonCyan
                        },
                        trackColor = InspectorTheme.DividerBg
                    )
                }
            }

            // 3 Real-time Metrics Cards (Ping, Download, Upload)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Ping & Jitter metric
                SpeedMetricTile(
                    title = "PING / LATENCY",
                    valueText = if (speedState.pingMs > 0) "${speedState.pingMs} ms" else "--",
                    subText = if (speedState.jitterMs > 0) "Jitter: ${speedState.jitterMs} ms" else "ICMP probe",
                    isActive = speedState.stage == SpeedTestStage.PING,
                    accentColor = InspectorTheme.NeonTeal,
                    modifier = Modifier.weight(1f)
                )

                // Download metric
                SpeedMetricTile(
                    title = "DOWNLOAD",
                    valueText = if (speedState.downloadMbps > 0f) String.format(Locale.getDefault(), "%.1f Mbps", speedState.downloadMbps) else "--",
                    subText = "Rx Speed",
                    isActive = speedState.stage == SpeedTestStage.DOWNLOAD,
                    accentColor = InspectorTheme.NeonCyan,
                    modifier = Modifier.weight(1f)
                )

                // Upload metric
                SpeedMetricTile(
                    title = "UPLOAD",
                    valueText = if (speedState.uploadMbps > 0f) String.format(Locale.getDefault(), "%.1f Mbps", speedState.uploadMbps) else "--",
                    subText = "Tx Speed",
                    isActive = speedState.stage == SpeedTestStage.UPLOAD,
                    accentColor = InspectorTheme.AmberGlow,
                    modifier = Modifier.weight(1f)
                )
            }

            // Live throughput wave canvas (if active testing with history)
            if (speedState.liveMbpsHistory.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(InspectorTheme.DarkBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    val lineGraphColor = when (speedState.stage) {
                        SpeedTestStage.DOWNLOAD -> InspectorTheme.NeonCyan
                        SpeedTestStage.UPLOAD -> InspectorTheme.AmberGlow
                        else -> InspectorTheme.NeonTeal
                    }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val points = speedState.liveMbpsHistory
                        if (points.size >= 2) {
                            val maxVal = (points.maxOrNull() ?: 100f).coerceAtLeast(10f)
                            val stepX = size.width / (points.size - 1)
                            val path = Path()

                            points.forEachIndexed { i, valMbps ->
                                val x = i * stepX
                                val y = size.height - (valMbps / maxVal * size.height)
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }

                            drawPath(
                                path = path,
                                color = lineGraphColor,
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }
                }
            }

            // Quality Rating Badge (when complete)
            if (speedState.stage == SpeedTestStage.COMPLETE && speedState.rating.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(InspectorTheme.NeonTeal.copy(alpha = 0.12f))
                        .border(1.dp, InspectorTheme.NeonTeal.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = InspectorTheme.NeonTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "CONNECTION PERFORMANCE RATING",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = InspectorTheme.TextMuted,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = speedState.rating,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = InspectorTheme.NeonTeal
                            )
                        }
                    }
                }
            }

            // Action Button
            val isTesting = speedState.stage != SpeedTestStage.IDLE && speedState.stage != SpeedTestStage.COMPLETE && speedState.stage != SpeedTestStage.ERROR
            Button(
                onClick = {
                    if (isTesting) onCancelTest() else onStartTest()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_internet_speed_check"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTesting) InspectorTheme.WarmCoral else InspectorTheme.NeonCyan,
                    contentColor = InspectorTheme.DarkBg
                )
            ) {
                if (isTesting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = InspectorTheme.DarkBg,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("CANCEL SPEED CHECK", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (speedState.stage == SpeedTestStage.COMPLETE) "RERUN INTERNET SPEED CHECK" else "START INTERNET SPEED CHECK",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            // Speed Test History section
            if (speedState.testHistory.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "SPEED TEST HISTORY",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = InspectorTheme.TextMuted,
                    letterSpacing = 1.sp
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    speedState.testHistory.take(3).forEach { item ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(InspectorTheme.DarkBg)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${item.timestamp} • ${item.connectionType}",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = InspectorTheme.TextMuted
                                    )
                                    Text(
                                        text = "Ping: ${item.pingMs} ms",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = InspectorTheme.NeonTeal
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "DL",
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = InspectorTheme.TextMuted
                                        )
                                        Text(
                                            text = String.format(Locale.getDefault(), "%.1f Mbps", item.downloadMbps),
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = InspectorTheme.NeonCyan
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "UL",
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = InspectorTheme.TextMuted
                                        )
                                        Text(
                                            text = String.format(Locale.getDefault(), "%.1f Mbps", item.uploadMbps),
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = InspectorTheme.AmberGlow
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpeedMetricTile(
    title: String,
    valueText: String,
    subText: String,
    isActive: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isActive) accentColor.copy(alpha = 0.15f) else InspectorTheme.DarkBg)
            .border(
                1.dp,
                if (isActive) accentColor else InspectorTheme.DividerBg,
                RoundedCornerShape(10.dp)
            )
            .padding(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = if (isActive) accentColor else InspectorTheme.TextMuted,
                letterSpacing = 0.5.sp
            )
            Text(
                text = valueText,
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = InspectorTheme.TextWhite
            )
            Text(
                text = subText,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                color = InspectorTheme.TextMuted
            )
        }
    }
}

@Composable
fun WifiSignalBarsIndicator(
    signalBars: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.testTag("wifi_signal_bars_indicator"),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val totalBars = 4
        val heights = listOf(10.dp, 16.dp, 22.dp, 28.dp)
        val clampedBars = signalBars.coerceIn(0, totalBars)

        for (i in 0 until totalBars) {
            val isActive = i < clampedBars
            val barColor = if (isActive) InspectorTheme.NeonCyan else InspectorTheme.DividerBg
            val alpha = if (isActive) 1f else 0.35f

            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(heights[i])
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor.copy(alpha = alpha))
            )
        }
    }
}

@Composable
fun RealtimeNetworkStatusCard(network: NetworkInfo) {
    val isWifi = network.isWifiConnected
    val isConnected = isWifi || network.isCellularConnected
    val accentColor = if (isConnected) InspectorTheme.NeonCyan else InspectorTheme.WarmCoral

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .drawCyberCorners(accentColor, 0.9f)
            .testTag("realtime_network_status_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Top Status Pill Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Text(
                        text = "REAL-TIME NETWORK STATUS",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = InspectorTheme.TextMuted,
                        letterSpacing = 0.5.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.15f))
                        .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isWifi) "ONLINE • WI-FI" else if (network.isCellularConnected) "ONLINE • CELLULAR" else "OFFLINE",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Wi-Fi SSID Title & Signal Display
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
                        Icon(
                            imageVector = WifiIcon,
                            contentDescription = "Wi-Fi Icon",
                            tint = InspectorTheme.NeonCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = if (isWifi) network.wifiSsid else "No Wi-Fi Network",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InspectorTheme.TextWhite
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isWifi) "BSSID: ${network.wifiBssid} • ${network.wifiFrequencyGhz}" else "Mobile Data: ${network.mobileDataStatus}",
                        fontSize = 12.sp,
                        color = InspectorTheme.TextMuted
                    )
                }

                // Visual Signal Strength Bars
                Column(horizontalAlignment = Alignment.End) {
                    WifiSignalBarsIndicator(signalBars = network.wifiSignalBars)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${network.wifiSignalBars}/4 Bars",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = InspectorTheme.NeonCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Signal Quality Progress & RSSI Metric
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SIGNAL STRENGTH (RSSI)",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = InspectorTheme.TextMuted
                    )
                    Text(
                        text = "${network.wifiRssiDbm} dBm (${network.wifiSignalPercent}% Quality)",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = InspectorTheme.NeonTeal
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (network.wifiSignalPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = InspectorTheme.NeonTeal,
                    trackColor = InspectorTheme.DividerBg
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Stats Grid: Link Speed, IP, Protocol
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(text = "LINK SPEED", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = InspectorTheme.TextMuted)
                    Text(text = "${network.wifiLinkSpeedMbps} Mbps", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InspectorTheme.TextWhite)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "IP ADDRESS", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = InspectorTheme.TextMuted)
                    Text(text = network.ipAddress, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InspectorTheme.NeonCyan)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "PROTOCOL", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = InspectorTheme.TextMuted)
                    Text(text = network.networkType, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InspectorTheme.NeonTeal)
                }
            }
        }
    }
}

@Composable
fun RealtimeNetworkGraphCard(network: NetworkInfo, history: List<Float>) {
    val h = if (history.isEmpty()) listOf(100f) else history
    val maxVal = (h.maxOrNull() ?: 1000f).coerceAtLeast(200f)
    val neonColor = InspectorTheme.NeonCyan
    val dividerColor = InspectorTheme.DividerBg

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .testTag("realtime_network_graph_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
        border = BorderStroke(1.dp, InspectorTheme.DividerBg)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = WifiIcon,
                        contentDescription = null,
                        tint = InspectorTheme.NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "LIVE THROUGHPUT WAVEFORM",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = InspectorTheme.TextMuted
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = String.format(Locale.getDefault(), "DL: %.1f KB/s", network.downloadSpeedKbps),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = InspectorTheme.NeonCyan
                    )
                    Text(
                        text = String.format(Locale.getDefault(), "UL: %.1f KB/s", network.uploadSpeedKbps),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = InspectorTheme.NeonTeal
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val canvasH = size.height

                // Draw background grid lines
                val gridLines = 3
                for (i in 0..gridLines) {
                    val y = canvasH * (i.toFloat() / gridLines)
                    drawLine(
                        color = dividerColor.copy(alpha = 0.3f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                }

                if (h.size > 1) {
                    val points = h.mapIndexed { idx, valSpeed ->
                        val x = w * (idx.toFloat() / (h.size - 1))
                        val y = canvasH - (canvasH * (valSpeed / maxVal)).coerceIn(4f, canvasH - 4f)
                        Offset(x, y)
                    }

                    // Fill area underneath
                    val fillPath = Path().apply {
                        moveTo(points.first().x, canvasH)
                        points.forEach { lineTo(it.x, it.y) }
                        lineTo(points.last().x, canvasH)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                neonColor.copy(alpha = 0.35f),
                                neonColor.copy(alpha = 0.0f)
                            )
                        )
                    )

                    // Draw line
                    for (i in 0 until points.size - 1) {
                        drawLine(
                            color = neonColor,
                            start = points[i],
                            end = points[i + 1],
                            strokeWidth = 2.5.dp.toPx()
                        )
                    }

                    // Pulse current end point
                    drawCircle(
                        color = neonColor,
                        radius = 4.dp.toPx(),
                        center = points.last()
                    )
                }
            }
        }
    }
}

// ================= INTERACTIVE SENSORS SCREEN =================

@Composable
fun SensorsDetailScreen(viewModel: DeviceViewModel) {
    val sensors by viewModel.sensorList.collectAsState()
    val activeSensorId by viewModel.activeSensorId.collectAsState()
    val liveValues by viewModel.liveSensorValues.collectAsState()

    Scaffold(
        topBar = {
            SubScreenTopBar("Hardware Sensors", onBack = { viewModel.navigateBack() })
        },
        containerColor = InspectorTheme.DarkBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Live display plot module if any sensor is active
            AnimatedVisibility(
                visible = activeSensorId != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                val activeSensorItem = sensors.find { it.id == activeSensorId }
                if (activeSensorItem != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                        border = BorderStroke(1.dp, InspectorTheme.NeonCyan.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🔴 LIVE GRAPH: ${activeSensorItem.name.uppercase()}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = InspectorTheme.WarmCoral
                                )
                                TextButton(onClick = { viewModel.stopSensorLogging() }) {
                                    Text("PAUSE STREAM", color = InspectorTheme.NeonCyan, fontSize = 11.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Draw continuous coordinates
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                CoordinateValueText("X-Axis", liveValues.getOrElse(0) { 0f })
                                CoordinateValueText("Y-Axis", liveValues.getOrElse(1) { 0f })
                                CoordinateValueText("Z-Axis", liveValues.getOrElse(2) { 0f })
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Graph waves
                            LiveScopePlotWaves(values = liveValues)
                        }
                    }
                }
            }

            Text(
                text = "AVAILABLE SENSOR REGISTER",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = InspectorTheme.TextMuted,
                modifier = Modifier.padding(bottom = 10.dp, start = 4.dp)
            )

            // Scrollable list
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(sensors) { sensor ->
                    val isActive = sensor.id == activeSensorId
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.startSensorLogging(sensor.sensorType, sensor.id)
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) InspectorTheme.PanelBg else InspectorTheme.PanelBg
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isActive) InspectorTheme.NeonCyan else InspectorTheme.DividerBg
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sensor.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InspectorTheme.TextWhite
                                )
                                Text(
                                    text = "Vendor: ${sensor.vendor} • Power: ${String.format(Locale.getDefault(), "%.3f", sensor.power)}mA",
                                    fontSize = 11.sp,
                                    color = InspectorTheme.TextMuted
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(InspectorTheme.DarkBg)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = sensor.typeString,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.NeonTeal
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CoordinateValueText(label: String, value: Float) {
    Column {
        Text(text = label, fontSize = 10.sp, color = InspectorTheme.TextMuted)
        Text(
            text = String.format(Locale.getDefault(), "%.4f", value),
            fontSize = 14.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = InspectorTheme.TextWhite
        )
    }
}

@Composable
fun LiveScopePlotWaves(values: List<Float>) {
    // Collect rolling history to plot nice waveform
    val rollingHistory = remember { mutableStateListOf<List<Float>>() }
    
    // Add current coordinates to history
    LaunchedEffect(values) {
        rollingHistory.add(values)
        if (rollingHistory.size > 24) {
            rollingHistory.removeAt(0)
        }
    }

    val cyanColor = InspectorTheme.NeonCyan
    val coralColor = InspectorTheme.WarmCoral
    val tealColor = InspectorTheme.NeonTeal

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(115.dp)
            .background(Color(0xFF04070F))
            .border(1.dp, InspectorTheme.DividerBg, RoundedCornerShape(4.dp))
    ) {
        val w = size.width
        val h = size.height
        val centerY = h / 2f
        
        // Draw elegant oscilloscope grid lines
        // 1. Horizontal gridlines
        val gridRows = 6
        for (row in 1 until gridRows) {
            val y = (h / gridRows) * row
            drawLine(
                color = if (row == gridRows / 2) Color(0xFF334155) else Color(0xFF1E293B),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = if (row == gridRows / 2) 1.5f else 1f
            )
        }
        
        // 2. Vertical gridlines
        val stepX = w / 24f
        for (col in 1..23) {
            val cx = col * stepX
            drawLine(
                color = Color(0xFF1E293B).copy(alpha = 0.5f),
                start = Offset(cx, 0f),
                end = Offset(cx, h),
                strokeWidth = 1f
            )
        }
        
        if (rollingHistory.size > 1) {
            // X Wave (Cyan)
            for (i in 0 until rollingHistory.size - 1) {
                val val1 = rollingHistory[i].getOrElse(0) { 0f }
                val val2 = rollingHistory[i+1].getOrElse(0) { 0f }
                
                drawLine(
                    color = cyanColor.copy(alpha = 0.85f),
                    start = Offset(i * stepX, centerY - (val1 * 5f).coerceIn(-centerY + 10f, centerY - 10f)),
                    end = Offset((i + 1) * stepX, centerY - (val2 * 5f).coerceIn(-centerY + 10f, centerY - 10f)),
                    strokeWidth = 2.dp.toPx()
                )
            }
            
            // Y Wave (Magenta/Coral)
            for (i in 0 until rollingHistory.size - 1) {
                val val1 = rollingHistory[i].getOrElse(1) { 0f }
                val val2 = rollingHistory[i+1].getOrElse(1) { 0f }
                
                drawLine(
                    color = coralColor.copy(alpha = 0.85f),
                    start = Offset(i * stepX, centerY - (val1 * 5f).coerceIn(-centerY + 10f, centerY - 10f)),
                    end = Offset((i + 1) * stepX, centerY - (val2 * 5f).coerceIn(-centerY + 10f, centerY - 10f)),
                    strokeWidth = 2.dp.toPx()
                )
            }

            // Z Wave (NeonTeal)
            for (i in 0 until rollingHistory.size - 1) {
                val val1 = rollingHistory[i].getOrElse(2) { 0f }
                val val2 = rollingHistory[i+1].getOrElse(2) { 0f }
                
                drawLine(
                    color = tealColor.copy(alpha = 0.85f),
                    start = Offset(i * stepX, centerY - (val1 * 5f).coerceIn(-centerY + 10f, centerY - 10f)),
                    end = Offset((i + 1) * stepX, centerY - (val2 * 5f).coerceIn(-centerY + 10f, centerY - 10f)),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }
    }
}

// ================= DISPLAY SHIELD SCREEN =================

@Composable
fun DisplayDetailScreen(viewModel: DeviceViewModel) {
    val display by viewModel.displayInfo.collectAsState()

    Scaffold(
        topBar = {
            SubScreenTopBar("Screen & Display", onBack = { viewModel.navigateBack() })
        },
        containerColor = InspectorTheme.DarkBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Phone schematic
            PhoneVisualSchematic(display = display)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    DetailRow("Physical Display Diagonal", String.format(Locale.getDefault(), "%.1f Inches", display.screenSizeInches), highlight = true)
                    DetailRow("Hardware Resolution", display.resolution)
                    DetailRow("Current Refresh Rate", "${display.refreshRate.toInt()} Hz", valueColor = InspectorTheme.NeonTeal)
                    DetailRow("Pixel Aspect Density", "${display.dpi} DPI")
                }
            }
        }
    }
}

@Composable
fun PhoneVisualSchematic(display: DisplayInfo) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanLine")
    val scanY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "yOffset"
    )

    val tealColor = InspectorTheme.NeonTeal

    Box(
        modifier = Modifier
            .size(width = 150.dp, height = 240.dp)
            .border(4.dp, InspectorTheme.TextWhite, RoundedCornerShape(18.dp))
            .background(InspectorTheme.DarkBg)
            .clip(RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Continuous neon sweeps visualizing refresh rate scanning lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            val currY = scanY * size.height
            
            // Draw horizontal scanning line line
            drawLine(
                color = tealColor.copy(alpha = 0.5f),
                start = Offset(0f, currY),
                end = Offset(size.width, currY),
                strokeWidth = 3.dp.toPx()
            )
            
            // Draw a trailing gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        tealColor.copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    startY = (currY - 80f).coerceAtLeast(0f),
                    endY = currY
                ),
                topLeft = Offset(0f, (currY - 80f).coerceAtLeast(0f)),
                size = androidx.compose.ui.geometry.Size(size.width, (80f).coerceAtMost(currY))
            )
        }

        // Mock notch hole
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
                .size(10.dp)
                .clip(CircleShape)
                .background(InspectorTheme.TextWhite)
        )

        // Prints inside Mock screen
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${display.resolution} Pixels",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = InspectorTheme.NeonCyan
            )
            Text(
                text = "${display.refreshRate.toInt()}Hz Screen",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = InspectorTheme.NeonTeal
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = String.format(Locale.getDefault(), "%.1f\"", display.screenSizeInches),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = InspectorTheme.TextWhite
            )
            Text(
                text = "DIAGONAL",
                fontSize = 9.sp,
                color = InspectorTheme.TextMuted,
                letterSpacing = 1.sp
            )
        }
    }
}

// ================= BENCHMARK SCREEN =================

@Composable
fun BenchmarkDetailScreen(viewModel: DeviceViewModel) {
    val benchmark by viewModel.benchmarkState.collectAsState()

    val infiniteTransitionGlob = rememberInfiniteTransition(label = "benchmarkPulseGlob")
    val glowColorFactor by infiniteTransitionGlob.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowColorFactor"
    )

    Scaffold(
        topBar = {
            SubScreenTopBar("Hardware Benchmark", onBack = { viewModel.navigateBack() })
        },
        containerColor = InspectorTheme.DarkBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            when (benchmark.status) {
                BenchmarkStatus.IDLE -> {
                    val idleColor = InspectorTheme.AmberGlow
                    val infiniteTransition = rememberInfiniteTransition(label = "benchmarkPulse")
                    val pulseScale by infiniteTransition.animateFloat(
                        initialValue = 1.0f,
                        targetValue = 1.15f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1500, easing = EaseInOutSine),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "starPulse"
                    )
                    val pulseAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.12f,
                        targetValue = 0.35f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1500, easing = EaseInOutSine),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "glowPulse"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(130.dp)
                                .clip(CircleShape)
                                .background(InspectorTheme.PanelBg)
                                .drawBehind {
                                    drawCircle(
                                        color = idleColor.copy(alpha = pulseAlpha),
                                        radius = (65 + (pulseScale - 1f) * 12f).dp.toPx()
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Benchmark IDLE",
                                tint = InspectorTheme.AmberGlow,
                                modifier = Modifier
                                    .size(54.dp)
                                    .graphicsLayer {
                                        scaleX = pulseScale
                                        scaleY = pulseScale
                                    }
                            )
                        }

                        Text(
                            text = "STRESS PERFORMANCE PROBE",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = InspectorTheme.TextWhite
                        )

                        Text(
                            text = "This utility performs multi-threaded mathematical calculations inside internal pipelines, copies memory blocks rapidly to evaluate RAM speed, and creates small files on disk to measure persistent sequential reading and writing speeds.",
                            fontSize = 13.sp,
                            color = InspectorTheme.TextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }

                    Button(
                        onClick = { viewModel.startBenchmarkTest() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("run_benchmark"),
                        colors = ButtonDefaults.buttonColors(containerColor = InspectorTheme.AmberGlow)
                    ) {
                        Text("LAUNCH BENCHMARK SUITE", color = InspectorTheme.DarkBg, fontWeight = FontWeight.Bold)
                    }
                }

                BenchmarkStatus.RUNNING -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        CircularProgressGauge(
                            percentage = benchmark.progress,
                            label = String.format(Locale.getDefault(), "%.0f%%", benchmark.progress * 100),
                            subLabel = benchmark.currentTestName,
                            gaugeColor = InspectorTheme.AmberGlow,
                            size = 170.dp
                        )

                        Text(
                            text = "DIAGNOSTIC PIPELINE CONSOLE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = InspectorTheme.AmberGlow,
                            modifier = Modifier.align(Alignment.Start)
                        )

                        // Terminal console display
                        DiagnosticConsoleLogger(logs = benchmark.logs)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(InspectorTheme.PanelBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("PROBING... KEEP APPLICATION ACTIVE", color = InspectorTheme.TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                BenchmarkStatus.COMPLETED -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Overall TIER Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawCyberCorners(InspectorTheme.AmberGlow, glowColorFactor),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                            border = BorderStroke(2.dp, InspectorTheme.AmberGlow)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "🎖️ OVERALL PERFORMANCE TIER",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.TextMuted,
                                    letterSpacing = 1.sp
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = benchmark.overallTier.uppercase(),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.AmberGlow,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = "${benchmark.overallScore}",
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.TextWhite
                                )

                                Text(
                                    text = "INSPECTOR INDEX RATING",
                                    fontSize = 10.sp,
                                    color = InspectorTheme.TextMuted,
                                    letterSpacing = 1.5.sp
                                )
                            }
                        }

                        // Module indices
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "DIAGNOSTIC SCORES",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.TextWhite,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                DetailRow("CPU Engine Test", "${benchmark.cpuScore} pts", valueColor = InspectorTheme.NeonTeal)
                                DetailRow("RAM Allocation", "${benchmark.ramScore} pts", valueColor = InspectorTheme.NeonCyan)
                                DetailRow("Storage Input/Output", "${benchmark.storageScore} pts", valueColor = InspectorTheme.AmberGlow)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.resetBenchmarkTest() },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = InspectorTheme.TextWhite),
                            border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                        ) {
                            Text("RESET TEST")
                        }

                        Button(
                            onClick = { viewModel.startBenchmarkTest() },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InspectorTheme.AmberGlow)
                        ) {
                            Text("PROBE AGAIN", color = InspectorTheme.DarkBg, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun DiagnosticConsoleLogger(logs: List<String>) {
    val scrollState = rememberScrollState()
    
    // Automatically scrolls with logs
    LaunchedEffect(logs.size) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "terminalCursor")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursorAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF060A10))
            .border(1.2.dp, InspectorTheme.DividerBg, RoundedCornerShape(12.dp))
            .drawBehind {
                // Phosphor scanline filter overlay
                val scanLineSpacing = 4.dp.toPx()
                var yOffset = 0f
                while (yOffset < size.height) {
                    drawLine(
                        color = Color(0x1800E5FF),
                        start = Offset(0f, yOffset),
                        end = Offset(size.width, yOffset),
                        strokeWidth = 1.dp.toPx()
                    )
                    yOffset += scanLineSpacing
                }
            }
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            logs.forEach { log ->
                Text(
                    text = log,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    color = if (log.contains("Score") || log.contains("Final") || log.contains("Complete")) {
                        InspectorTheme.AmberGlow
                    } else if (log.contains("⚡") || log.contains("✓") || log.contains("SUCCESS") || log.contains("PASSED")) {
                        InspectorTheme.NeonTeal
                    } else if (log.contains("ERROR") || log.contains("FAIL") || log.contains("✗") || log.contains("warning")) {
                        InspectorTheme.WarmCoral
                    } else {
                        Color(0xFF90A4AE)
                    }
                )
            }
            
            // Retro input caret prompt
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "sys@inspector:~# ",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InspectorTheme.NeonCyan.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(width = 6.dp, height = 11.dp)
                        .background(InspectorTheme.NeonCyan.copy(alpha = if (cursorAlpha > 0.5f) 0.8f else 0f))
                )
            }
        }
    }
}

// ================= SYSTEM & SENSORS DIAGNOSTICS SCREEN =================

@Composable
fun SystemTestScreen(viewModel: DeviceViewModel) {
    val diagState by viewModel.diagnosticState.collectAsState()
    val progress by viewModel.diagnosticProgress.collectAsState()
    val currentItem by viewModel.currentTestingItem.collectAsState()
    val tests by viewModel.diagnosticTests.collectAsState()

    val context = LocalContext.current

    val infiniteTransition = rememberInfiniteTransition(label = "diagPulse")
    val glowFactor by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "diagGlow"
    )

    val currentGlowColor = when (diagState) {
        DiagnosticState.IDLE -> InspectorTheme.NeonCyan
        DiagnosticState.RUNNING -> InspectorTheme.AmberGlow
        DiagnosticState.FINISHED -> InspectorTheme.NeonTeal
    }

    Scaffold(
        topBar = {
            SubScreenTopBar("System & Sensors", onBack = { viewModel.navigateBack() })
        },
        containerColor = InspectorTheme.DarkBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Main Gauge Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawCyberCorners(currentGlowColor, glowFactor),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                border = BorderStroke(1.dp, InspectorTheme.DividerBg)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Gauge visualization
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val activeColor = if (diagState == DiagnosticState.FINISHED) InspectorTheme.NeonTeal else InspectorTheme.AmberGlow
                        val trackColor = InspectorTheme.DividerBg.copy(alpha = 0.5f)
                        val animatedProgress by animateFloatAsState(
                            targetValue = progress,
                            animationSpec = tween(650, easing = LinearOutSlowInEasing),
                            label = "diagnosticProgress"
                        )

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 10.dp.toPx()
                            
                            // Draw track circle
                            drawArc(
                                color = trackColor,
                                startAngle = -225f,
                                sweepAngle = 270f,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            
                            // Glowing blooming under-glow arc
                            drawArc(
                                color = activeColor.copy(alpha = 0.2f),
                                startAngle = -225f,
                                sweepAngle = 270f * animatedProgress,
                                useCenter = false,
                                style = Stroke(width = strokeW * 1.8f, cap = StrokeCap.Round)
                            )
                            
                            // Draw active arc based on progress
                            drawArc(
                                color = activeColor,
                                startAngle = -225f,
                                sweepAngle = 270f * animatedProgress,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val scorePercentage = if (diagState == DiagnosticState.FINISHED) {
                                val passedCount = tests.count { it.status == "PASSED" }
                                val total = tests.size.coerceAtLeast(1)
                                ((passedCount.toFloat() / total.toFloat()) * 100).toInt()
                            } else {
                                (progress * 100).toInt()
                            }
                            
                            val labelText = when (diagState) {
                                DiagnosticState.IDLE -> "READY"
                                DiagnosticState.RUNNING -> "RUNNING"
                                DiagnosticState.FINISHED -> "HEALTH"
                            }

                            Text(
                                text = labelText,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = InspectorTheme.TextMuted
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$scorePercentage%",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = if (diagState == DiagnosticState.FINISHED) InspectorTheme.NeonTeal else InspectorTheme.TextWhite
                            )
                        }
                    }

                    // Display info text on status
                    val heading = when (diagState) {
                        DiagnosticState.IDLE -> "Ready for Diagnostic Probe"
                        DiagnosticState.RUNNING -> "Scanning Device Registers..."
                        DiagnosticState.FINISHED -> "Scan Completed Successfully!"
                    }
                    val body = when (diagState) {
                        DiagnosticState.IDLE -> "Initiates an automated diagnostic check across multi-core processors, memory speeds, cache blocks, local storage file trees, and native hardware sensor registers."
                        DiagnosticState.RUNNING -> "Evaluating module: ${currentItem ?: "System Components"}..."
                        DiagnosticState.FINISHED -> {
                            val passed = tests.count { it.status == "PASSED" }
                            val warnings = tests.count { it.status == "WARNING" }
                            "Scan complete. $passed components fully optimal. $warnings warnings or unpopulated registers detected."
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = heading,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = InspectorTheme.TextWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = body,
                            fontSize = 12.sp,
                            color = InspectorTheme.TextMuted,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }

                    // CTAs
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (diagState == DiagnosticState.RUNNING) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .background(InspectorTheme.DividerBg, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("DIAGNOSTICS IN PROGRESS...", color = InspectorTheme.TextMuted, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        } else {
                            if (diagState == DiagnosticState.FINISHED) {
                                Button(
                                    onClick = { viewModel.resetSystemAndSensorsTest() },
                                    colors = ButtonDefaults.buttonColors(containerColor = InspectorTheme.DividerBg),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("RESET", color = InspectorTheme.TextWhite, fontWeight = FontWeight.Bold)
                                }
                            }
                            Button(
                                onClick = { viewModel.startSystemAndSensorsTest() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (diagState == DiagnosticState.FINISHED) InspectorTheme.NeonCyan else InspectorTheme.NeonTeal
                                ),
                                modifier = Modifier.weight(1.8f).height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                val buttonText = if (diagState == DiagnosticState.FINISHED) "RE-TEST" else "START TEST"
                                Text(buttonText, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Results List Header
            if (tests.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DIAGNOSTICS DETAIL RECORD",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = InspectorTheme.TextMuted
                    )
                    Text(
                        text = "${tests.count { it.status == "PASSED" || it.status == "WARNING" }} / ${tests.size} Passed",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = InspectorTheme.NeonTeal
                    )
                }
            }

            // Lazy list of diagnostic items
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tests) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                        border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (item.type == "System") InspectorTheme.NeonBlue.copy(alpha = 0.2f) else InspectorTheme.NeonCyan.copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(item.type.uppercase(), fontSize = 8.sp, fontWeight = FontWeight.Black, color = if (item.type == "System") InspectorTheme.NeonBlue else InspectorTheme.NeonCyan)
                                    }
                                    Text(item.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InspectorTheme.TextWhite)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (item.status == "PENDING" || item.status == "TESTING") item.description else item.detail,
                                    fontSize = 11.sp,
                                    color = InspectorTheme.TextMuted
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Status Indicator Badge
                            when (item.status) {
                                "PENDING" -> {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .border(1.5.dp, InspectorTheme.DividerBg, CircleShape)
                                    )
                                }
                                "TESTING" -> {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = InspectorTheme.AmberGlow
                                    )
                                }
                                "PASSED" -> {
                                    val passedColor = InspectorTheme.NeonTeal
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(passedColor.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.size(10.dp)) {
                                            val path = androidx.compose.ui.graphics.Path().apply {
                                                moveTo(size.width * 0.18f, size.height * 0.5f)
                                                lineTo(size.width * 0.45f, size.height * 0.78f)
                                                lineTo(size.width * 0.85f, size.height * 0.22f)
                                            }
                                            drawPath(
                                                path = path,
                                                color = passedColor,
                                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Companion.Round)
                                            )
                                        }
                                    }
                                }
                                "WARNING" -> {
                                    val warningColor = InspectorTheme.AmberGlow
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(warningColor.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("!", color = warningColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                "FAILED" -> {
                                    val failedColor = InspectorTheme.WarmCoral
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(failedColor.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("✗", color = failedColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

// ================= COMMON REUSABLE COMPOSABLES =================

@Composable
fun SubScreenTopBar(title: String, onBack: () -> Unit) {
    val dividerColor = InspectorTheme.DividerBg
    val neonCyan = InspectorTheme.NeonCyan
    val panelBg = InspectorTheme.PanelBg
    val textWhite = InspectorTheme.TextWhite

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(panelBg)
            .statusBarsPadding()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f, fill = false),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .testTag("back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Return home",
                        tint = textWhite
                    )
                }
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DisplayFontFamily,
                    color = textWhite,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .weight(1f, fill = false),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(neonCyan.copy(alpha = 0.12f))
                    .border(1.dp, neonCyan.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "LIVE",
                    fontSize = 10.sp,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = neonCyan,
                    letterSpacing = 0.8.sp
                )
            }
        }

        HorizontalDivider(color = dividerColor, thickness = 1.dp)
    }
}

@Composable
fun DetailRow(label: String, value: String, highlight: Boolean = false, valueColor: Color = InspectorTheme.TextWhite) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontFamily = BodyFontFamily,
            color = InspectorTheme.TextMuted,
            modifier = Modifier.weight(1f, fill = false),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = if (highlight) 14.sp else 13.sp,
            fontFamily = if (highlight) DisplayFontFamily else BodyFontFamily,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.2f, fill = false),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CircularProgressGauge(
    percentage: Float,
    label: String,
    subLabel: String,
    gaugeColor: Color,
    size: androidx.compose.ui.unit.Dp
) {
    val animatedPercentage by animateFloatAsState(
        targetValue = percentage.coerceIn(0f, 1f),
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "gauge"
    )

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val sweep = animatedPercentage * 360f
            val strokeW = 10.dp.toPx()
            val radius = (size.toPx() - 40f) / 2f

            drawCircle(
                color = gaugeColor.copy(alpha = 0.12f),
                radius = radius,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )

            drawArc(
                color = gaugeColor.copy(alpha = 0.18f),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = strokeW * 1.6f, cap = StrokeCap.Round)
            )

            drawArc(
                color = gaugeColor,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )

            val orbitRadius = radius + 14.dp.toPx()
            drawCircle(
                color = gaugeColor.copy(alpha = 0.14f),
                radius = orbitRadius,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = DisplayFontFamily,
                color = InspectorTheme.TextWhite
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subLabel.uppercase(Locale.getDefault()),
                fontSize = 10.sp,
                fontFamily = MonoFontFamily,
                color = InspectorTheme.TextMuted,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt().coerceIn(0, units.size - 1)
    return String.format(Locale.getDefault(), "%.1f %s", bytes / Math.pow(1024.0, digitGroups.toDouble()), units[digitGroups])
}

// ================= OS DETAILS SCREEN =================

@Composable
fun OsDetailScreen(viewModel: DeviceViewModel) {
    val osDetails by viewModel.osDetails.collectAsState()

    Scaffold(
        topBar = {
            SubScreenTopBar("Android OS Details", onBack = { viewModel.navigateBack() })
        },
        containerColor = InspectorTheme.DarkBg
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Hero Banner Card for Android OS Version
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawCyberCorners(InspectorTheme.NeonCyan, 0.9f)
                        .testTag("os_hero_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.5.dp, InspectorTheme.NeonCyan.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(InspectorTheme.NeonCyan.copy(alpha = 0.15f))
                                    .border(1.dp, InspectorTheme.NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = InspectorTheme.NeonCyan,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = osDetails.androidVersion,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InspectorTheme.TextWhite
                                )
                                Text(
                                    text = "Codename: ${osDetails.codeName} • API Level ${osDetails.sdkInt}",
                                    fontSize = 13.sp,
                                    color = InspectorTheme.NeonCyan,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Divider(
                            modifier = Modifier.padding(vertical = 14.dp),
                            color = InspectorTheme.DividerBg
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "BUILD TYPE", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = InspectorTheme.TextMuted)
                                Text(text = osDetails.buildType, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InspectorTheme.NeonTeal)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "SECURITY PATCH", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = InspectorTheme.TextMuted)
                                Text(text = osDetails.securityPatch, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InspectorTheme.AmberGlow)
                            }
                        }
                    }
                }
            }

            // Section 1: Core System & Build Specification
            item {
                Text(
                    text = "CORE SYSTEM METADATA",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = InspectorTheme.TextMuted,
                    letterSpacing = 1.sp
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        DetailRow("Android Release Version", osDetails.androidVersion, highlight = true)
                        DetailRow("Version Codename", osDetails.codeName, valueColor = InspectorTheme.NeonCyan)
                        DetailRow("SDK / API Level", "API ${osDetails.sdkInt}", valueColor = InspectorTheme.NeonTeal)
                        DetailRow("Build ID / Display", osDetails.buildId)
                        DetailRow("Security Patch Date", osDetails.securityPatch, valueColor = InspectorTheme.AmberGlow)
                        DetailRow("Build Tags", osDetails.buildTags)
                        DetailRow("Build Type", osDetails.buildType)
                    }
                }
            }

            // Section 2: Firmware & Hardware Identifiers
            item {
                Text(
                    text = "FIRMWARE & HARDWARE IDENTIFIERS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = InspectorTheme.TextMuted,
                    letterSpacing = 1.sp
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        DetailRow("Brand", osDetails.brand)
                        DetailRow("Product / Board", osDetails.productBoard)
                        DetailRow("Bootloader Version", osDetails.bootloader)
                        DetailRow("Baseband / Radio Version", osDetails.radioVersion)
                        DetailRow("System Fingerprint", osDetails.fingerprint)
                    }
                }
            }

            // Section 3: Runtime & Kernel Architecture
            item {
                Text(
                    text = "RUNTIME & KERNEL ENVIRONMENT",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = InspectorTheme.TextMuted,
                    letterSpacing = 1.sp
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = InspectorTheme.PanelBg),
                    border = BorderStroke(1.dp, InspectorTheme.DividerBg)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        DetailRow("Linux Kernel Release", osDetails.kernelVersion, highlight = true)
                        DetailRow("Java Virtual Machine (ART)", osDetails.javaVmVersion, valueColor = InspectorTheme.NeonTeal)
                        DetailRow("OS Architecture", osDetails.osArch, valueColor = InspectorTheme.NeonCyan)
                        DetailRow("Locale & Timezone", osDetails.localeTimezone)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
