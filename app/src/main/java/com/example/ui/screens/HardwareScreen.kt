package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.device.CameraEnumerationSummary
import com.example.device.CameraLensInfo
import com.example.device.CpuInfo
import com.example.device.ExtendedDisplayInfo
import com.example.device.GpuInfo
import com.example.device.OsDetails
import com.example.device.RamInfo
import com.example.device.StorageInfo
import com.example.device.formatBytes
import com.example.ui.components.ExpandableHardwareSection
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecRow
import com.example.ui.theme.InspectorTheme
import java.util.Locale

@Composable
fun HardwareScreen(
    cpuInfo: CpuInfo,
    ramInfo: RamInfo,
    gpuInfo: GpuInfo,
    displayInfo: ExtendedDisplayInfo,
    storageInfo: StorageInfo,
    cameraModules: List<CameraLensInfo>,
    osDetails: OsDetails,
    hapticsEnabled: Boolean,
    cameraSummary: CameraEnumerationSummary = CameraEnumerationSummary()
) {
    val colors = InspectorTheme.colors

    var cpuExpanded by rememberSaveable { mutableStateOf(true) }
    var ramExpanded by rememberSaveable { mutableStateOf(true) }
    var gpuExpanded by rememberSaveable { mutableStateOf(false) }
    var displayExpanded by rememberSaveable { mutableStateOf(false) }
    var storageExpanded by rememberSaveable { mutableStateOf(false) }
    var cameraExpanded by rememberSaveable { mutableStateOf(false) }
    var osExpanded by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("hardware_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Hardware Explorer",
                subtitle = "Tap any value row to copy technical specifications"
            )
        }

        // 1. Processor
        item {
            ExpandableHardwareSection(
                title = "Processor (SoC)",
                summaryValue = "${cpuInfo.model} · ${cpuInfo.onlineCoreCount}/${cpuInfo.coreCount} Cores",
                badge = "${(cpuInfo.currentLoad * 100).toInt()}%",
                expanded = cpuExpanded,
                onToggle = { cpuExpanded = !cpuExpanded },
                testTag = "hw_section_cpu"
            ) {
                SpecRow("SoC Model", cpuInfo.model, hapticsEnabled = hapticsEnabled)
                SpecRow("SoC Manufacturer", cpuInfo.socManufacturer, hapticsEnabled = hapticsEnabled)
                SpecRow("Architecture", cpuInfo.architecture, hapticsEnabled = hapticsEnabled)
                SpecRow("64-bit Instruction Set", if (cpuInfo.is64Bit) "Supported (64-bit)" else "32-bit", hapticsEnabled = hapticsEnabled)
                SpecRow("Supported ABIs", cpuInfo.supportedAbis.joinToString(", ").ifBlank { "Unavailable" }, hapticsEnabled = hapticsEnabled)
                SpecRow("Cores (Online / Total)", "${cpuInfo.onlineCoreCount} / ${cpuInfo.coreCount}", hapticsEnabled = hapticsEnabled)
                SpecRow(
                    "Clock Range",
                    if (cpuInfo.maxFrequencyMhz > 0L) "${cpuInfo.minFrequencyMhz} – ${cpuInfo.maxFrequencyMhz} MHz" else "Restricted by kernel",
                    isUnavailable = cpuInfo.maxFrequencyMhz == 0L,
                    hapticsEnabled = hapticsEnabled
                )
                SpecRow("CPU Governor", cpuInfo.governor, isUnavailable = cpuInfo.governor == "Unavailable", hapticsEnabled = hapticsEnabled)
                SpecRow("CPU Thermal (sysfs)", cpuInfo.temperatureDisplay, isUnavailable = cpuInfo.temperatureCelsius == null, hapticsEnabled = hapticsEnabled)
                SpecRow("OS Thermal State", cpuInfo.thermalStatus, hapticsEnabled = hapticsEnabled)
                cpuInfo.coreFrequencies.forEachIndexed { idx, freq ->
                    SpecRow(
                        label = "Core #$idx",
                        value = freq,
                        isUnavailable = freq.contains("Restricted", true),
                        hapticsEnabled = hapticsEnabled,
                        showDivider = idx < cpuInfo.coreFrequencies.lastIndex
                    )
                }
            }
        }

        // 2. Memory
        item {
            ExpandableHardwareSection(
                title = "Memory (RAM)",
                summaryValue = "${formatBytes(ramInfo.usedBytes)} used of ${formatBytes(ramInfo.totalBytes)}",
                expanded = ramExpanded,
                onToggle = { ramExpanded = !ramExpanded },
                testTag = "hw_section_ram"
            ) {
                SpecRow("Total Physical RAM", formatBytes(ramInfo.totalBytes), hapticsEnabled = hapticsEnabled)
                SpecRow("Used Memory", formatBytes(ramInfo.usedBytes), hapticsEnabled = hapticsEnabled)
                SpecRow("Available Memory", formatBytes(ramInfo.freeBytes), hapticsEnabled = hapticsEnabled)
                SpecRow("Low Memory Threshold", formatBytes(ramInfo.thresholdBytes), hapticsEnabled = hapticsEnabled)
                SpecRow("Low RAM Device Flag", if (ramInfo.isLowRamDevice) "Yes" else "No", hapticsEnabled = hapticsEnabled)
                SpecRow("App Memory Class", "${ramInfo.memoryClassMb} MB (Large: ${ramInfo.largeMemoryClassMb} MB)", hapticsEnabled = hapticsEnabled)
                SpecRow("JVM Heap Used / Max", "${formatBytes(ramInfo.appHeapUsedBytes)} / ${formatBytes(ramInfo.appHeapMaxBytes)}", hapticsEnabled = hapticsEnabled)
                SpecRow("Native Heap Allocated", formatBytes(ramInfo.nativeHeapAllocatedBytes), hapticsEnabled = hapticsEnabled)
                SpecRow(
                    "Kernel Page Cache",
                    if (ramInfo.cachedKernelBytes > 0L) formatBytes(ramInfo.cachedKernelBytes) else "Restricted by OS",
                    isUnavailable = ramInfo.cachedKernelBytes <= 0L,
                    hapticsEnabled = hapticsEnabled
                )
                SpecRow(
                    "Swap Total / Free",
                    if (ramInfo.swapTotalBytes > 0L) "${formatBytes(ramInfo.swapTotalBytes)} / ${formatBytes(ramInfo.swapFreeBytes)}" else "None / Restricted",
                    isUnavailable = ramInfo.swapTotalBytes <= 0L,
                    hapticsEnabled = hapticsEnabled,
                    showDivider = false
                )
            }
        }

        // 3. Graphics (GPU)
        item {
            ExpandableHardwareSection(
                title = "Graphics (GPU)",
                summaryValue = if (gpuInfo.isAvailable) gpuInfo.renderer else gpuInfo.glEsVersion,
                expanded = gpuExpanded,
                onToggle = { gpuExpanded = !gpuExpanded },
                testTag = "hw_section_gpu"
            ) {
                SpecRow("GL Renderer", gpuInfo.renderer, isUnavailable = !gpuInfo.isAvailable, hapticsEnabled = hapticsEnabled)
                SpecRow("GL Vendor", gpuInfo.vendor, isUnavailable = !gpuInfo.isAvailable, hapticsEnabled = hapticsEnabled)
                SpecRow("GL Driver Version", gpuInfo.version, isUnavailable = !gpuInfo.isAvailable, hapticsEnabled = hapticsEnabled)
                SpecRow("System OpenGL ES", gpuInfo.glEsVersion, hapticsEnabled = hapticsEnabled)
                SpecRow(
                    "Extensions Count",
                    gpuInfo.extensionCount?.toString() ?: "Unavailable",
                    isUnavailable = gpuInfo.extensionCount == null,
                    hapticsEnabled = hapticsEnabled,
                    showDivider = false
                )
            }
        }

        // 4. Display & HDR
        item {
            ExpandableHardwareSection(
                title = "Display & HDR",
                summaryValue = "${displayInfo.resolution} · ${displayInfo.refreshRateHz.toInt()} Hz · ${displayInfo.densityDpi} dpi",
                expanded = displayExpanded,
                onToggle = { displayExpanded = !displayExpanded },
                testTag = "hw_section_display"
            ) {
                SpecRow("Resolution", displayInfo.resolution, hapticsEnabled = hapticsEnabled)
                SpecRow("Density DPI", "${displayInfo.densityDpi} dpi", hapticsEnabled = hapticsEnabled)
                SpecRow(
                    "Exact X / Y PPI",
                    if (displayInfo.xdpi != null && displayInfo.ydpi != null) {
                        String.format(Locale.getDefault(), "%.1f × %.1f ppi", displayInfo.xdpi, displayInfo.ydpi)
                    } else "Unavailable",
                    isUnavailable = displayInfo.xdpi == null,
                    hapticsEnabled = hapticsEnabled
                )
                SpecRow(
                    "Estimated Diagonal",
                    displayInfo.diagonalInches?.let { String.format(Locale.getDefault(), "%.2f in", it) } ?: "Unavailable",
                    isUnavailable = displayInfo.diagonalInches == null,
                    hapticsEnabled = hapticsEnabled
                )
                SpecRow("Active Refresh Rate", String.format(Locale.getDefault(), "%.1f Hz", displayInfo.refreshRateHz), hapticsEnabled = hapticsEnabled)
                SpecRow(
                    "Supported Refresh Modes",
                    displayInfo.supportedRefreshRatesHz.joinToString(", ") { "${it.toInt()} Hz" }.ifBlank { "Unavailable" },
                    hapticsEnabled = hapticsEnabled
                )
                SpecRow(
                    "HDR Capabilities",
                    if (displayInfo.hdrTypes.isNotEmpty()) displayInfo.hdrTypes.joinToString(", ") else "None reported",
                    isUnavailable = displayInfo.hdrTypes.isEmpty(),
                    hapticsEnabled = hapticsEnabled
                )
                SpecRow(
                    "HDR Luminance Bounds",
                    if (displayInfo.maxLuminanceNits != null && displayInfo.minLuminanceNits != null) {
                        String.format(Locale.getDefault(), "%.2f – %.0f nits", displayInfo.minLuminanceNits, displayInfo.maxLuminanceNits)
                    } else "Unavailable",
                    isUnavailable = displayInfo.maxLuminanceNits == null,
                    hapticsEnabled = hapticsEnabled
                )
                SpecRow(
                    "Wide Color Gamut",
                    when (displayInfo.isWideColorGamut) {
                        true -> "Supported"
                        false -> "Standard sRGB"
                        null -> "Unavailable"
                    },
                    isUnavailable = displayInfo.isWideColorGamut == null,
                    hapticsEnabled = hapticsEnabled,
                    showDivider = false
                )
            }
        }

        // 5. Storage Partitions
        item {
            ExpandableHardwareSection(
                title = "Storage Architecture",
                summaryValue = "${formatBytes(storageInfo.freeBytes)} free of ${formatBytes(storageInfo.totalBytes)}",
                expanded = storageExpanded,
                onToggle = { storageExpanded = !storageExpanded },
                testTag = "hw_section_storage"
            ) {
                SpecRow("Internal Data Total", formatBytes(storageInfo.totalBytes), hapticsEnabled = hapticsEnabled)
                SpecRow("Internal Data Used", formatBytes(storageInfo.usedBytes), hapticsEnabled = hapticsEnabled)
                SpecRow("Internal Data Free", formatBytes(storageInfo.freeBytes), hapticsEnabled = hapticsEnabled)
                SpecRow("Hardware Physical Volume", formatBytes(storageInfo.hardwareTotalBytes), hapticsEnabled = hapticsEnabled)
                SpecRow(
                    "System Partition",
                    if (storageInfo.systemTotalBytes > 0L) formatBytes(storageInfo.systemTotalBytes) else "Unavailable",
                    isUnavailable = storageInfo.systemTotalBytes <= 0L,
                    hapticsEnabled = hapticsEnabled
                )
                SpecRow("Block Size", "${storageInfo.blockSizeBytes} bytes", hapticsEnabled = hapticsEnabled)
                SpecRow("External Media State", storageInfo.externalStorageState, hapticsEnabled = hapticsEnabled, showDivider = storageInfo.volumes.isNotEmpty())

                storageInfo.volumes.forEachIndexed { idx, vol ->
                    SpecRow(
                        label = vol.description,
                        value = "${vol.state} · ${if (vol.totalBytes > 0L) formatBytes(vol.totalBytes) else "Size N/A"}",
                        tag = if (vol.isRemovable) "Removable" else "Internal",
                        hapticsEnabled = hapticsEnabled,
                        showDivider = idx < storageInfo.volumes.lastIndex
                    )
                }
            }
        }

        // 6. Camera Subsystems (CameraCharacteristics without needing CAMERA permission)
        item {
            val logicalCount = cameraModules.count { !it.isPhysicalSubCamera }
            val physicalCount = cameraModules.count { it.isPhysicalSubCamera }
            val cameraHeaderSummary = when {
                cameraModules.isEmpty() -> "No modules reported"
                physicalCount > 0 -> "${cameraModules.size} modules ($logicalCount logical · $physicalCount physical)"
                else -> "${cameraModules.size} Camera2 modules detected"
            }
            ExpandableHardwareSection(
                title = "Camera Subsystems",
                summaryValue = cameraHeaderSummary,
                expanded = cameraExpanded,
                onToggle = { cameraExpanded = !cameraExpanded },
                testTag = "hw_section_camera"
            ) {
                // Camera2 Enumeration Summary (exact raw API outputs for transparency)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 10.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surfaceSecondary,
                    border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(
                            text = "CAMERA2 ENUMERATION SUMMARY",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.accent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        SpecRow(
                            label = "Public IDs (cameraIdList)",
                            value = cameraSummary.publicCameraIds.joinToString(", ").ifBlank { "None" },
                            hapticsEnabled = hapticsEnabled,
                            showDivider = cameraSummary.concurrentCameraSets.isNotEmpty() ||
                                cameraSummary.physicalSubIds.isNotEmpty() ||
                                cameraSummary.probedAuxiliaryIds.isNotEmpty()
                        )
                        if (cameraSummary.concurrentCameraSets.isNotEmpty()) {
                            SpecRow(
                                label = "Concurrent Sets (API 30+)",
                                value = cameraSummary.concurrentCameraSets.joinToString(" · ") { set ->
                                    "[${set.joinToString(",")}]"
                                },
                                hapticsEnabled = hapticsEnabled,
                                showDivider = cameraSummary.physicalSubIds.isNotEmpty() ||
                                    cameraSummary.probedAuxiliaryIds.isNotEmpty()
                            )
                        }
                        if (cameraSummary.physicalSubIds.isNotEmpty()) {
                            SpecRow(
                                label = "Physical Sub-IDs Found",
                                value = cameraSummary.physicalSubIds.joinToString(", "),
                                hapticsEnabled = hapticsEnabled,
                                showDivider = cameraSummary.probedAuxiliaryIds.isNotEmpty()
                            )
                        }
                        if (cameraSummary.probedAuxiliaryIds.isNotEmpty()) {
                            SpecRow(
                                label = "Probed Auxiliary IDs",
                                value = cameraSummary.probedAuxiliaryIds.joinToString(", "),
                                hapticsEnabled = hapticsEnabled,
                                showDivider = false
                            )
                        }
                        if (cameraModules.size <= 2 && cameraSummary.physicalSubIds.isEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Android Camera2 only exposes these IDs to third-party apps on this device. No hidden lens specs are fabricated.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted
                            )
                        }
                    }
                }

                if (cameraModules.isEmpty()) {
                    Text(
                        text = "No Camera2 characteristics available on this device/environment.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted
                    )
                } else {
                    cameraModules.forEachIndexed { idx, cam ->
                        if (idx > 0) {
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        val roleBadge = when {
                            cam.isPhysicalSubCamera && cam.parentLogicalId != null -> "${cam.lensRole} · Sub-lens of ID ${cam.parentLogicalId}"
                            cam.isPhysicalSubCamera -> "${cam.lensRole} · Auxiliary"
                            cam.isLogicalMultiCamera -> cam.lensRole
                            else -> cam.lensRole
                        }
                        Text(
                            text = "${cam.facing.uppercase(Locale.getDefault())} (ID ${cam.id})",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accent
                        )
                        Text(
                            text = roleBadge,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        if (cam.physicalCameraIds.isNotEmpty()) {
                            SpecRow(
                                label = "Grouped Physical IDs",
                                value = cam.physicalCameraIds.joinToString(", "),
                                tag = "Logical Multi-Camera",
                                hapticsEnabled = hapticsEnabled
                            )
                        }
                        if (cam.zoomRatioRange != "Unavailable") {
                            SpecRow(
                                label = "Optical / Zoom Range",
                                value = cam.zoomRatioRange,
                                tag = "Measured",
                                hapticsEnabled = hapticsEnabled
                            )
                        }
                        SpecRow("Resolution", "${cam.megapixels} (${cam.pixelArray})", hapticsEnabled = hapticsEnabled)
                        SpecRow(
                            label = "Max JPEG Output",
                            value = cam.maxJpegResolution,
                            isUnavailable = cam.maxJpegResolution == "Unavailable",
                            tag = if (cam.maxJpegResolution != "Unavailable") "Measured" else null,
                            hapticsEnabled = hapticsEnabled
                        )
                        SpecRow(
                            label = "Active Array",
                            value = cam.activeArraySize,
                            isUnavailable = cam.activeArraySize == "Unavailable",
                            hapticsEnabled = hapticsEnabled
                        )
                        SpecRow("Physical Sensor", cam.physicalSizeMm, isUnavailable = cam.physicalSizeMm == "Unavailable", hapticsEnabled = hapticsEnabled)
                        SpecRow("Aperture / Focal", "${cam.apertures} · ${cam.focalLengthsMm}", hapticsEnabled = hapticsEnabled)
                        SpecRow(
                            label = "35mm Equiv. Focal",
                            value = cam.equivalentFocalLength35mm,
                            isUnavailable = cam.equivalentFocalLength35mm == "Unavailable",
                            tag = if (cam.equivalentFocalLength35mm != "Unavailable") "Calculated" else null,
                            hapticsEnabled = hapticsEnabled
                        )
                        SpecRow(
                            label = "Optical Stabilization (OIS)",
                            value = when (cam.hasOis) {
                                true -> "Supported"
                                false -> "None"
                                null -> "Unavailable"
                            },
                            isUnavailable = cam.hasOis == null,
                            hapticsEnabled = hapticsEnabled
                        )
                        SpecRow(
                            label = "Focus System",
                            value = cam.focusInfo,
                            isUnavailable = cam.focusInfo == "Unavailable",
                            hapticsEnabled = hapticsEnabled
                        )
                        SpecRow(
                            label = "Sensor Orientation",
                            value = cam.sensorOrientationDeg?.let { "$it°" } ?: "Unavailable",
                            isUnavailable = cam.sensorOrientationDeg == null,
                            hapticsEnabled = hapticsEnabled
                        )
                        SpecRow("Hardware Level", cam.hardwareLevel, hapticsEnabled = hapticsEnabled)
                        SpecRow("Flash Hardware", if (cam.hasFlash) "Present" else "None", hapticsEnabled = hapticsEnabled)
                        SpecRow(
                            label = "Capabilities",
                            value = cam.capabilities.joinToString(", ").ifBlank { "Basic" },
                            tag = if (cam.isFromPublicCameraList) "cameraIdList" else "Auxiliary Probe",
                            hapticsEnabled = hapticsEnabled,
                            showDivider = idx < cameraModules.lastIndex
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Note: Many phones group rear lenses under one logical Camera2 ID or restrict auxiliary sensors (macro, depth, telephoto) to the system camera app. Also, 48/50/64/108/200 MP sensors often use pixel binning, so Camera2 reports binned 12/12.5/16 MP dimensions by default unless the HAL exposes a max-resolution stream.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted
                    )
                }
            }
        }

        // 7. OS & Build Details
        item {
            ExpandableHardwareSection(
                title = "Operating System & Kernel",
                summaryValue = "${osDetails.androidVersion} (${osDetails.codeName}) · API ${osDetails.sdkInt}",
                expanded = osExpanded,
                onToggle = { osExpanded = !osExpanded },
                testTag = "hw_section_os"
            ) {
                SpecRow("Android Version", "${osDetails.androidVersion} (${osDetails.codeName})", hapticsEnabled = hapticsEnabled)
                SpecRow("API Level", "SDK ${osDetails.sdkInt}", hapticsEnabled = hapticsEnabled)
                SpecRow("Security Patch", osDetails.securityPatch, hapticsEnabled = hapticsEnabled)
                SpecRow("Build ID", osDetails.buildId, hapticsEnabled = hapticsEnabled)
                SpecRow("Bootloader", osDetails.bootloader, isUnavailable = osDetails.bootloader == "Unavailable", hapticsEnabled = hapticsEnabled)
                SpecRow("Baseband / Radio", osDetails.radioVersion, isUnavailable = osDetails.radioVersion == "Unavailable", hapticsEnabled = hapticsEnabled)
                SpecRow("Kernel Version", osDetails.kernelVersion, hapticsEnabled = hapticsEnabled)
                SpecRow("Runtime VM", osDetails.javaVmVersion, hapticsEnabled = hapticsEnabled)
                SpecRow("Board / Product", osDetails.productBoard, hapticsEnabled = hapticsEnabled)
                SpecRow("Fingerprint", osDetails.fingerprint, hapticsEnabled = hapticsEnabled, showDivider = false)
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
