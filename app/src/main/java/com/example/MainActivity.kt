package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.device.DeviceInspectorApp
import com.example.device.DeviceViewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ThemeModePreference

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: DeviceViewModel = viewModel()
            val prefs by viewModel.userPreferences.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDark = when (prefs.themeMode) {
                ThemeModePreference.DARK -> true
                ThemeModePreference.LIGHT -> false
                ThemeModePreference.SYSTEM -> systemDark
            }

            MyApplicationTheme(
                darkTheme = useDark,
                accentPreset = prefs.accentPreset
            ) {
                DeviceInspectorApp(viewModel)
            }
        }
    }
}
