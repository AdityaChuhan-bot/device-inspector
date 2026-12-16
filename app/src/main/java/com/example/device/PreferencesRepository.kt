package com.example.device

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.ThemeModePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.inspectorDataStore: DataStore<Preferences> by preferencesDataStore(name = "device_inspector_prefs")

data class UserPreferences(
    val themeMode: ThemeModePreference = ThemeModePreference.DARK,
    val accentPreset: AccentPreset = AccentPreset.ELECTRIC_LIME,
    val refreshIntervalMs: Long = 2000L, // 0L = Paused
    val hapticsEnabled: Boolean = true,
    val useFahrenheit: Boolean = false
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val REFRESH_INTERVAL_MS = longPreferencesKey("refresh_interval_ms")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val USE_FAHRENHEIT = booleanPreferencesKey("use_fahrenheit")
    }

    val preferencesFlow: Flow<UserPreferences> = context.inspectorDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeModePreference.valueOf(it) }.getOrNull()
            } ?: ThemeModePreference.DARK

            val accentPreset = prefs[Keys.ACCENT_PRESET]?.let {
                runCatching { AccentPreset.valueOf(it) }.getOrNull()
            } ?: AccentPreset.ELECTRIC_LIME

            val interval = prefs[Keys.REFRESH_INTERVAL_MS] ?: 2000L
            val haptics = prefs[Keys.HAPTICS_ENABLED] ?: true
            val fahrenheit = prefs[Keys.USE_FAHRENHEIT] ?: false

            UserPreferences(
                themeMode = themeMode,
                accentPreset = accentPreset,
                refreshIntervalMs = interval,
                hapticsEnabled = haptics,
                useFahrenheit = fahrenheit
            )
        }

    suspend fun setThemeMode(mode: ThemeModePreference) {
        context.inspectorDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.inspectorDataStore.edit { it[Keys.ACCENT_PRESET] = preset.name }
    }

    suspend fun setRefreshIntervalMs(intervalMs: Long) {
        context.inspectorDataStore.edit { it[Keys.REFRESH_INTERVAL_MS] = intervalMs }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.inspectorDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setUseFahrenheit(useFahrenheit: Boolean) {
        context.inspectorDataStore.edit { it[Keys.USE_FAHRENHEIT] = useFahrenheit }
    }
}
