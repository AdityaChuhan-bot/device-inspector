package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.PrecisionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetryStatus
import com.example.ui.components.ThermalTrendChart
import com.example.ui.components.computeThermalTrendStats
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.InspectorTheme
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class ThermalTrendChartTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun `computeThermalTrendStats computes min avg peak delta rate and high load alert`() {
        val samples = listOf(31.2f, 32.0f, 33.4f, 35.1f, 37.8f, 40.5f, 42.3f, 41.8f)
        val stats = computeThermalTrendStats(samples, sampleIntervalMs = 2000L)
        assertNotNull(stats)
        stats!!
        assertEquals(31.2f, stats.minC, 0.01f)
        assertEquals(42.3f, stats.maxC, 0.01f)
        assertEquals(6, stats.maxIndex)
        assertEquals(0, stats.minIndex)
        assertEquals(10.6f, stats.deltaC, 0.05f)
        assertEquals(TelemetryStatus.WARNING, stats.status)
        assertTrue(stats.isHighLoadAlert)
    }

    @Test
    fun capture_thermal_trend_preview() {
        val samples = listOf(
            31.2f, 31.5f, 32.0f, 32.4f, 33.1f, 34.0f, 35.2f, 36.1f,
            37.0f, 37.8f, 38.6f, 39.4f, 40.3f, 41.1f, 41.9f, 42.4f,
            42.1f, 41.5f, 40.9f, 40.4f, 39.8f, 39.5f, 39.2f, 39.0f
        )
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = true, accentPreset = AccentPreset.ELECTRIC_LIME) {
                LiquidGlassBackdrop {
                    val colors = InspectorTheme.colors
                    val stats = computeThermalTrendStats(samples, 2000L)!!
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        PrecisionCard(
                            elevated = true,
                            glassAccent = colors.warning,
                            shimmerEnabled = false
                        ) {
                            SectionHeader(
                                title = "Session Thermal History",
                                subtitle = "Drag or tap chart to inspect observed battery readings"
                            )
                            StatusPill(label = stats.statusLabel, status = stats.status)
                            ThermalTrendChart(
                                samplesC = samples,
                                useFahrenheit = false,
                                sampleIntervalMs = 2000L,
                                hapticsEnabled = false,
                                height = 148.dp
                            )
                        }
                    }
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(500L)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(
            filePath = "src/test/screenshots/battery_thermal_preview.png"
        )
    }
}
