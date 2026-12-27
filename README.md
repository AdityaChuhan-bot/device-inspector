# 📱 Device Inspector

<p align="center">

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android)
![Min SDK](https://img.shields.io/badge/Min%20SDK-29-blue)
![Target SDK](https://img.shields.io/badge/Target%20SDK-36-success)
![Kotlin](https://img.shields.io/badge/Kotlin-2.x-purple?logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4)
[![Build Status](https://github.com/AdityaChuhan-bot/device-inspector/actions/workflows/android-build.yml/badge.svg)](https://github.com/AdityaChuhan-bot/device-inspector/actions)
![License](https://img.shields.io/badge/License-MIT-green)

</p>

---

## Overview

**Device Inspector** is a modern Android application built with **Kotlin** and **Jetpack Compose** that delivers precision hardware diagnostics, live telemetry visualization, and honest OS-level device inspection without requiring root access.

Designed as a sleek hardware instrument panel with selective **Liquid Glass** surfaces, real-time animated gauges, tabular monospace readouts, and explicit provenance tags (`MEASURED`, `CALCULATED`, `UNAVAILABLE`) so restricted Android metrics are never guessed or fabricated.

---

## 📥 Download APK

You can download the latest pre-compiled APK directly from the [GitHub Releases](https://github.com/AdityaChuhan-bot/device-inspector/releases) page.

- **File Name:** `DeviceInspector-v1.0.0.apk`
- **Supported Android:** Android 10 (API 29) and above

---

## Screenshots

*Rendered directly from the Jetpack Compose UI using [Roborazzi](https://github.com/takahirom/roborazzi) with representative sample telemetry.*

### Core Instrument Views

| Overview | Hardware Explorer | Performance Center |
|:---:|:---:|:---:|
| <img src="docs/screenshots/overview.png" width="240" alt="Overview Dashboard" /> | <img src="docs/screenshots/hardware.png" width="240" alt="Hardware Explorer" /> | <img src="docs/screenshots/performance.png" width="240" alt="Performance Benchmark" /> |

### Battery, Sensors & Diagnostics

| Battery Intelligence | Battery Health & Wear | Sensor Lab (Oscilloscope) |
|:---:|:---:|:---:|
| <img src="docs/screenshots/battery.png" width="240" alt="Battery Intelligence" /> | <img src="docs/screenshots/battery_health.png" width="240" alt="Battery Health & Wear Diagnostic" /> | <img src="docs/screenshots/sensors.png" width="240" alt="Multi-Axis Sensor Oscilloscope" /> |

### Diagnostics, Storage & Appearance

| Diagnostics Lab | Storage & Network | Settings & Liquid Glass |
|:---:|:---:|:---:|
| <img src="docs/screenshots/diagnostics.png" width="240" alt="Diagnostics Lab" /> | <img src="docs/screenshots/storage_network.png" width="240" alt="Storage & Network" /> | <img src="docs/screenshots/settings.png" width="240" alt="Settings & Liquid Glass Preview" /> |

---

## Features

- **Overview Dashboard:** Hero device identity card, staggered animated `ArcGauge` telemetry cards (CPU, RAM, Battery, Storage), live network throughput sparkline, and quick-access tiles.
- **Battery Health & Wear Diagnostic:** Dedicated card displaying estimated health percentage, wear percentage, full vs. design capacity, OS cycle count (honestly tagged when API 34+ or vendor data is restricted), and an animated condition scale bar.
- **Multi-Axis Sensor Lab:** Live multi-axis oscilloscope with per-axis toggles, measured Hz readout, `UI ~15 Hz` / `GAME ~50 Hz` sampling modes (safely under Android 12+ 200 Hz permission limits), Pause/Clear/Stop controls, and full hardware bounds.
- **Camera2 Enumeration Diagnostics:** Discovers public, logical multi-camera, concurrent, physical sub-camera, and auxiliary lenses, reporting apertures, focal lengths, 35mm equivalents, OIS, focus mode, and max JPEG output streams.
- **Hardware Explorer:** Expandable spec sheets for SoC/CPU, RAM/heaps, GPU (OpenGL ES), display refresh/HDR/luminance, storage partitions, and OS/kernel details with tap-to-copy haptic feedback.
- **Performance Center:** On-device multi-core CPU, RAM bandwidth, and cache sequential I/O benchmark with weighted composite scoring, execution logs, and run history sparkline.
- **Diagnostics Lab:** Interactive and automated hardware checks covering Display uniformity, 16-zone Touch grid, Sensors, Camera2 subsystem, Microphone RMS, Battery bounds, and Storage SHA-256 cache integrity.
- **Storage & Network Telemetry:** Volume breakdowns via `StatFs` / `StorageStatsManager` plus active `ConnectivityManager` / `WifiManager` link telemetry and throughput history.
- **Selective Liquid Glass UI:** Zero-dependency Jetpack Compose glass adapter providing layered translucent cards, directional specular rim borders, navigation chrome styling, and a live `Standard Glass` vs. `Elevated Glass` preview in Settings.
- **Customization & Adaptive Layouts:** Dark, Light, and System themes; 4 accent presets (`Electric Lime`, `Emerald`, `Ice Blue`, `Amber`); configurable polling interval (`1s`, `2s`, `5s`, `10s`); `°C / °F` toggle; and automatic `NavigationRail` on wide screens.

---

## Notes on Camera2 Megapixels

On modern phones with Quad Pixel / Tetra / Nona pixel-binning sensors (for example, a 50 MP main or 32 MP selfie camera), Android's Camera2 driver (`SENSOR_INFO_PIXEL_ARRAY_SIZE`) frequently reports the **default binned output dimensions** (such as ~12.5–12.7 MP or 8 MP) to third-party apps while keeping full unbinned capture restricted to the stock camera app or Android 12+ max-resolution streams. Device Inspector always displays the exact raw values reported by the OS driver rather than guessing marketing specs.

---

## Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Architecture | MVVM + `StateFlow` |
| Persistence | Jetpack DataStore (Preferences) |
| Concurrency | Kotlin Coroutines & Flow |
| Screenshot Testing | Robolectric + Roborazzi |
| Build System | Gradle Kotlin DSL |
| Minimum Android | API 29 (Android 10) |
| Target Android | API 36 |

---

## Project Structure

```
device-inspector/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/
│   │   │   │   ├── device/          # ViewModel, hardware providers, diagnostics, benchmark
│   │   │   │   └── ui/
│   │   │   │       ├── components/  # LiquidGlass, ArcGauge, Oscilloscope, SpecRow
│   │   │   │       ├── screens/     # Overview, Hardware, Performance, Diagnostics, Battery, Sensors, Storage & Network, Settings
│   │   │   │       └── theme/       # Dark/Light palettes, Accent presets, Typography
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   └── test/
│   │       └── java/com/example/    # Unit, Robolectric & Roborazzi screenshot tests
│   └── build.gradle.kts
├── docs/
│   └── screenshots/                 # App screenshots rendered via Roborazzi
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## Installation

Clone the repository:

```bash
git clone https://github.com/AdityaChuhan-bot/device-inspector.git
```

Open in Android Studio, build, and run on an Android device running **Android 10 (API 29)** or above.

### Regenerating Screenshots

```bash
./gradlew :app:recordRoborazziDebug --tests "com.example.DocsScreenshotsTest"
```

---

## Requirements

- Android Studio
- JDK 17+
- Android SDK 36
- Gradle (included via wrapper)

---

## Architecture

The application follows the **MVVM** architecture with unidirectional state flow:

```
Jetpack Compose UI (Liquid Glass + Material 3)
        │
        ▼
  DeviceViewModel (StateFlow)
        │
        ▼
  Device Modules, Diagnostics & Hardware Providers
        │
        ▼
  Android Framework APIs (Camera2, SensorManager, BatteryManager, ConnectivityManager, StatFs)
```

---

## Roadmap

- [x] Dark / Light / System themes with custom accent presets
- [x] Benchmark suite with composite scoring & run history
- [x] GPU OpenGL ES inspection
- [x] Thermal monitoring & readable sysfs thermal zones
- [x] Live multi-axis sensor oscilloscope
- [x] Battery health & wear diagnostic card
- [ ] Export device report as PDF
- [ ] Share diagnostics summary
- [ ] Storage analyzer
- [ ] Network speed test
- [ ] Wear OS companion support

---

## Privacy

Device Inspector is designed with privacy in mind:

- No root access required.
- No personal data collection.
- No tracking or analytics.
- No advertising.
- All device telemetry is processed strictly on-device.

---

## Contributing

Contributions are welcome. If you have ideas for improvements, bug fixes, or new features, feel free to:

- Fork the repository
- Create a feature branch
- Commit your changes
- Open a Pull Request

---

## Credits

### Project Owner

**Aditya Chauhan**
GitHub: https://github.com/AdityaChuhan-bot

### Development

Project architecture, implementation, and ongoing development by **Aditya Chauhan**.

### AI Assistance

This project was developed with assistance from AI development tools, including Google AI Studio and OpenAI ChatGPT, to accelerate development, documentation, debugging, and UI improvements. Final implementation, review, testing, and project decisions remain the responsibility of the project owner.

### Open Source Libraries

- Kotlin & Coroutines
- Android Jetpack Compose & Material 3
- AndroidX Lifecycle & DataStore
- Robolectric & Roborazzi
- Gradle

---

## License

This project is licensed under the MIT License. See the `LICENSE` file for details.

---

## Support

If you find this project useful, consider giving it a ⭐ on GitHub. Feedback, feature requests, and pull requests are always welcome.

<p align="center">
Made with ❤️ using Kotlin, Jetpack Compose, and Android.
</p>
