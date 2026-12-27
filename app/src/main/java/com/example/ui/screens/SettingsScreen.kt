package com.example.ui.screens

import android.os.Build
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.BuildConfig
import com.example.device.UserPreferences
import com.example.ui.components.LiquidGlassVariant
import com.example.ui.components.PrecisionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecRow
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetryStatus
import com.example.ui.components.liquidGlassFill
import com.example.ui.components.rememberLiquidGlassTokens
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.InspectorTheme
import com.example.ui.theme.ThemeModePreference

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    onSetThemeMode: (ThemeModePreference) -> Unit,
    onSetAccentPreset: (AccentPreset) -> Unit,
    onSetRefreshIntervalMs: (Long) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetUseFahrenheit: (Boolean) -> Unit
) {
    val colors = InspectorTheme.colors
    var showLicensesDialog by remember { mutableStateOf(false) }
    var lastActiveIntervalMs by remember {
        mutableLongStateOf(if (prefs.refreshIntervalMs > 0L) prefs.refreshIntervalMs else 2000L)
    }
    if (prefs.refreshIntervalMs > 0L && lastActiveIntervalMs != prefs.refreshIntervalMs) {
        lastActiveIntervalMs = prefs.refreshIntervalMs
    }

    val intervalOptions = listOf(
        1000L to "1s",
        2000L to "2s",
        5000L to "5s",
        10000L to "10s"
    )
    val isLivePolling = prefs.refreshIntervalMs > 0L

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Settings",
                subtitle = "Appearance, telemetry polling & privacy"
            )
        }

        // Appearance (Theme Mode & Accent Color)
        item {
            PrecisionCard {
                SectionHeader(title = "Appearance")
                Spacer(modifier = Modifier.height(12.dp))
                Text("Theme Mode", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeModePreference.entries.forEach { mode ->
                        val selected = prefs.themeMode == mode
                        val chipShape = RoundedCornerShape(10.dp)
                        val chipTokens = rememberLiquidGlassTokens(
                            variant = LiquidGlassVariant.CONTROL,
                            selected = selected
                        )
                        Surface(
                            onClick = { onSetThemeMode(mode) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("theme_mode_${mode.name.lowercase()}"),
                            shape = chipShape,
                            color = Color.Transparent,
                            border = chipTokens.borderStroke
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .liquidGlassFill(chipShape, chipTokens)
                                    .padding(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) colors.accent else colors.textSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text("Accent Color", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccentPreset.entries.chunked(2).forEach { rowPresets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPresets.forEach { preset ->
                                val selected = prefs.accentPreset == preset
                                val swatchColor = if (colors.isDark) preset.darkColor else preset.lightColor
                                val swatchShape = RoundedCornerShape(10.dp)
                                val swatchTokens = rememberLiquidGlassTokens(
                                    variant = LiquidGlassVariant.CONTROL,
                                    accentHighlight = swatchColor,
                                    selected = selected
                                )
                                Surface(
                                    onClick = { onSetAccentPreset(preset) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("accent_${preset.name.lowercase()}"),
                                    shape = swatchShape,
                                    color = Color.Transparent,
                                    border = swatchTokens.borderStroke
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .liquidGlassFill(swatchShape, swatchTokens)
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(swatchColor)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text("Liquid Glass Surface Preview", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val previewShape = RoundedCornerShape(12.dp)
                    val stdTokens = rememberLiquidGlassTokens(LiquidGlassVariant.STANDARD)
                    val elevTokens = rememberLiquidGlassTokens(LiquidGlassVariant.ELEVATED)
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = previewShape,
                        color = Color.Transparent,
                        border = stdTokens.borderStroke
                    ) {
                        Column(
                            modifier = Modifier
                                .liquidGlassFill(previewShape, stdTokens)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text("Standard Glass", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
                            Text("Data & list cards", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = previewShape,
                        color = Color.Transparent,
                        border = elevTokens.borderStroke
                    ) {
                        Column(
                            modifier = Modifier
                                .liquidGlassFill(previewShape, elevTokens)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text("Elevated Glass", style = MaterialTheme.typography.labelMedium, color = colors.accent)
                            Text("Hero & diagnostic", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                        }
                    }
                }
            }
        }

        // Behavior Toggles
        item {
            PrecisionCard {
                SectionHeader(title = "Behavior")
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable {
                            if (isLivePolling) {
                                onSetRefreshIntervalMs(0L)
                            } else {
                                onSetRefreshIntervalMs(lastActiveIntervalMs)
                            }
                        }
                        .padding(vertical = 6.dp)
                        .testTag("live_polling_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Live Telemetry Polling", style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
                        Text(
                            text = if (isLivePolling) {
                                "Sampling every ${prefs.refreshIntervalMs / 1000}s while visible"
                            } else {
                                "Paused — manual refresh only"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Switch(
                        checked = isLivePolling,
                        onCheckedChange = { enable ->
                            onSetRefreshIntervalMs(if (enable) lastActiveIntervalMs else 0L)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onAccent,
                            checkedTrackColor = colors.accent
                        )
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { onSetHapticsEnabled(!prefs.hapticsEnabled) }
                        .padding(vertical = 6.dp)
                        .testTag("haptics_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Haptic Feedback", style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
                        Text("Tactile confirmation when copying specs", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    }
                    Switch(
                        checked = prefs.hapticsEnabled,
                        onCheckedChange = onSetHapticsEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onAccent,
                            checkedTrackColor = colors.accent
                        )
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { onSetUseFahrenheit(!prefs.useFahrenheit) }
                        .padding(vertical = 6.dp)
                        .testTag("fahrenheit_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Fahrenheit Temperature Scale", style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
                        Text("Show thermal readouts in °F instead of °C", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    }
                    Switch(
                        checked = prefs.useFahrenheit,
                        onCheckedChange = onSetUseFahrenheit,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onAccent,
                            checkedTrackColor = colors.accent
                        )
                    )
                }
            }
        }

        // Polling Interval Chips (1s / 2s / 5s / 10s)
        item {
            PrecisionCard {
                SectionHeader(
                    title = "Polling Interval",
                    subtitle = "Controls how often CPU, RAM, Battery, and Network counters refresh",
                    trailing = {
                        StatusPill(
                            label = if (isLivePolling) "${prefs.refreshIntervalMs / 1000}S LIVE" else "PAUSED",
                            status = if (isLivePolling) TelemetryStatus.OPTIMAL else TelemetryStatus.UNAVAILABLE
                        )
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    intervalOptions.forEach { (ms, label) ->
                        val selected = prefs.refreshIntervalMs == ms
                        val chipShape = RoundedCornerShape(10.dp)
                        val chipTokens = rememberLiquidGlassTokens(
                            variant = LiquidGlassVariant.CONTROL,
                            selected = selected
                        )
                        Surface(
                            onClick = {
                                lastActiveIntervalMs = ms
                                onSetRefreshIntervalMs(ms)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("polling_$label"),
                            shape = chipShape,
                            color = Color.Transparent,
                            border = chipTokens.borderStroke
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.liquidGlassFill(chipShape, chipTokens)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) colors.accent else colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Privacy Disclosure
        item {
            PrecisionCard {
                SectionHeader(title = "Privacy & Telemetry Integrity")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Device Inspector reads hardware and OS diagnostics strictly on-device. No hardware identifiers, sensor streams, or diagnostics are transmitted to external servers. Camera metadata uses read-only CameraCharacteristics without opening the camera sensor, and Microphone access is requested only if you explicitly start the Microphone diagnostic.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }

        // App Information & Licenses
        item {
            PrecisionCard {
                SectionHeader(title = "Application Info")
                Spacer(modifier = Modifier.height(6.dp))
                SpecRow("Application Name", "Device Inspector", hapticsEnabled = prefs.hapticsEnabled)
                SpecRow("Version", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", hapticsEnabled = prefs.hapticsEnabled)
                SpecRow("Package ID", BuildConfig.APPLICATION_ID, hapticsEnabled = prefs.hapticsEnabled)
                SpecRow("Target / Running SDK", "Target 36 · Device API ${Build.VERSION.SDK_INT}", hapticsEnabled = prefs.hapticsEnabled, showDivider = false)
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = { showLicensesDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_source_licenses_button")
                ) {
                    Text("View Open-Source Licenses & Credits", color = colors.accent)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showLicensesDialog) {
        AlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            containerColor = colors.surfacePrimary,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("Open-Source Licenses") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Kotlin & Kotlin Coroutines (Apache-2.0)")
                    Text("• AndroidX Jetpack Compose & Material 3 (Apache-2.0)")
                    Text("• AndroidX Lifecycle & DataStore Preferences (Apache-2.0)")
                    Text("• Plus Jakarta Sans Typography (SIL Open Font License 1.1)")
                    Text("• JetBrains Mono Typography (SIL Open Font License 1.1)")
                }
            },
            confirmButton = {
                TextButton(onClick = { showLicensesDialog = false }) {
                    Text("Close", color = colors.accent)
                }
            }
        )
    }
}
