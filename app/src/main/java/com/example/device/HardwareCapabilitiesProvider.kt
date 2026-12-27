package com.example.device

import android.app.ActivityManager
import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.util.DisplayMetrics
import android.view.Display
import android.view.WindowManager
import java.util.Locale
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLContext
import javax.microedition.khronos.opengles.GL10
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class GpuInfo(
    val renderer: String,
    val vendor: String,
    val version: String,
    val glEsVersion: String,
    val extensionCount: Int?,
    val isAvailable: Boolean
)

data class CameraLensInfo(
    val id: String,
    val facing: String,
    val megapixels: String,
    val pixelArray: String,
    val physicalSizeMm: String,
    val apertures: String,
    val focalLengthsMm: String,
    val hasFlash: Boolean,
    val hardwareLevel: String,
    val capabilities: List<String>,
    val isLogicalMultiCamera: Boolean = false,
    val isPhysicalSubCamera: Boolean = false,
    val parentLogicalId: String? = null,
    val physicalCameraIds: List<String> = emptyList(),
    val equivalentFocalLength35mm: String = "Unavailable",
    val lensRole: String = "Standard",
    val zoomRatioRange: String = "Unavailable",
    val isFromPublicCameraList: Boolean = true,
    val maxJpegResolution: String = "Unavailable",
    val activeArraySize: String = "Unavailable",
    val hasOis: Boolean? = null,
    val focusInfo: String = "Unavailable",
    val sensorOrientationDeg: Int? = null
)

data class CameraEnumerationSummary(
    val publicCameraIds: List<String> = emptyList(),
    val concurrentCameraSets: List<List<String>> = emptyList(),
    val physicalSubIds: List<String> = emptyList(),
    val probedAuxiliaryIds: List<String> = emptyList()
)

data class ExtendedDisplayInfo(
    val resolution: String,
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val xdpi: Float?,
    val ydpi: Float?,
    val refreshRateHz: Float,
    val supportedRefreshRatesHz: List<Float>,
    val diagonalInches: Double?,
    val hdrTypes: List<String>,
    val maxLuminanceNits: Float?,
    val minLuminanceNits: Float?,
    val isWideColorGamut: Boolean?
)

class HardwareCapabilitiesProvider(private val context: Context) {

    fun getGpuInfo(): GpuInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val glEsVersion = try {
            am?.deviceConfigurationInfo?.glEsVersion ?: "Unknown"
        } catch (_: Throwable) {
            "Unknown"
        }

        var renderer = "Unavailable"
        var vendor = "Unavailable"
        var version = "Unavailable"
        var extCount: Int? = null
        var available = false

        var egl: EGL10? = null
        var display = EGL10.EGL_NO_DISPLAY
        var eglContext = EGL10.EGL_NO_CONTEXT
        var surface = EGL10.EGL_NO_SURFACE

        try {
            egl = EGLContext.getEGL() as? EGL10
            if (egl != null) {
                display = egl.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY)
                if (display != EGL10.EGL_NO_DISPLAY && egl.eglInitialize(display, IntArray(2))) {
                    val configSpec = intArrayOf(
                        EGL10.EGL_RENDERABLE_TYPE, 4, // EGL_OPENGL_ES2_BIT
                        EGL10.EGL_SURFACE_TYPE, EGL10.EGL_PBUFFER_BIT,
                        EGL10.EGL_RED_SIZE, 8,
                        EGL10.EGL_GREEN_SIZE, 8,
                        EGL10.EGL_BLUE_SIZE, 8,
                        EGL10.EGL_NONE
                    )
                    val configs = arrayOfNulls<EGLConfig>(1)
                    val numConfig = IntArray(1)
                    if (egl.eglChooseConfig(display, configSpec, configs, 1, numConfig) && numConfig[0] > 0) {
                        val config = configs[0]
                        val attribList = intArrayOf(0x3098 /* EGL_CONTEXT_CLIENT_VERSION */, 2, EGL10.EGL_NONE)
                        eglContext = egl.eglCreateContext(display, config, EGL10.EGL_NO_CONTEXT, attribList)
                        val surfAttrib = intArrayOf(EGL10.EGL_WIDTH, 1, EGL10.EGL_HEIGHT, 1, EGL10.EGL_NONE)
                        surface = egl.eglCreatePbufferSurface(display, config, surfAttrib)
                        if (eglContext != EGL10.EGL_NO_CONTEXT && surface != EGL10.EGL_NO_SURFACE) {
                            if (egl.eglMakeCurrent(display, surface, surface, eglContext)) {
                                val gl = eglContext.gl as? GL10
                                if (gl != null) {
                                    renderer = gl.glGetString(GL10.GL_RENDERER)?.takeIf { it.isNotBlank() } ?: "Unavailable"
                                    vendor = gl.glGetString(GL10.GL_VENDOR)?.takeIf { it.isNotBlank() } ?: "Unavailable"
                                    version = gl.glGetString(GL10.GL_VERSION)?.takeIf { it.isNotBlank() } ?: "Unavailable"
                                    val exts = gl.glGetString(GL10.GL_EXTENSIONS)
                                    extCount = exts?.trim()?.split("\\s+".toRegex())?.count { it.isNotBlank() }
                                    available = renderer != "Unavailable"
                                }
                            }
                        }
                    }
                }
            }
        } catch (_: Throwable) {
            // Gracefully report unavailable in headless/restricted environments
        } finally {
            try {
                if (egl != null && display != EGL10.EGL_NO_DISPLAY) {
                    egl.eglMakeCurrent(display, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT)
                    if (surface != EGL10.EGL_NO_SURFACE) egl.eglDestroySurface(display, surface)
                    if (eglContext != EGL10.EGL_NO_CONTEXT) egl.eglDestroyContext(display, eglContext)
                    egl.eglTerminate(display)
                }
            } catch (_: Throwable) {
            }
        }

        return GpuInfo(
            renderer = renderer,
            vendor = vendor,
            version = version,
            glEsVersion = "OpenGL ES $glEsVersion",
            extensionCount = extCount,
            isAvailable = available
        )
    }

    private data class RawCameraRecord(
        val id: String,
        val facingInt: Int?,
        val facing: String,
        val megapixels: String,
        val pixelArray: String,
        val physicalSizeMm: String,
        val apertures: String,
        val focalLengthsMm: String,
        val equiv35mmVal: Double?,
        val equiv35mmStr: String,
        val hasFlash: Boolean,
        val hardwareLevel: String,
        val capabilities: List<String>,
        val physicalCameraIds: List<String>,
        val isLogicalMultiCamera: Boolean,
        val zoomRatioRange: String,
        val isFromPublicList: Boolean,
        val maxJpegResolution: String,
        val activeArraySize: String,
        val hasOis: Boolean?,
        val minFocusDiopters: Float?,
        val focusInfo: String,
        val sensorOrientationDeg: Int?
    )

    @Volatile
    var lastCameraSummary: CameraEnumerationSummary = CameraEnumerationSummary()
        private set

    fun getCameraModules(): List<CameraLensInfo> {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return emptyList()
        return try {
            val publicIds = try { cm.cameraIdList.toList() } catch (_: Throwable) { emptyList() }
            val publicIdSet = publicIds.toSet()

            // Gather concurrent camera IDs (API 30+) as additional valid seeds
            val concurrentSets = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                try {
                    cm.concurrentCameraIds.map { set -> set.toList().sorted() }
                } catch (_: Throwable) {
                    emptyList()
                }
            } else {
                emptyList()
            }
            val concurrentIds = concurrentSets.flatten().distinct()

            // BFS over all public IDs, concurrent IDs, recursive physicalCameraIds,
            // and common OEM auxiliary IDs omitted from cameraIdList.
            val auxiliaryCandidates = (0..11).map { it.toString() } + listOf("20", "21", "22", "23", "50", "52", "54", "56", "58")
            val queue = ArrayDeque<String>()
            val queuedOrVisited = linkedSetOf<String>()
            val records = linkedMapOf<String, RawCameraRecord>()

            fun enqueue(id: String) {
                if (id.isNotBlank() && queuedOrVisited.add(id)) {
                    queue.addLast(id)
                }
            }

            publicIds.forEach(::enqueue)
            concurrentIds.forEach(::enqueue)
            auxiliaryCandidates.forEach(::enqueue)

            while (queue.isNotEmpty()) {
                val id = queue.removeFirst()
                val rec = readRawCameraRecord(cm, id, isFromPublicList = id in publicIdSet) ?: continue
                records[id] = rec
                rec.physicalCameraIds.forEach(::enqueue)
            }

            // Build accurate parent-logical -> child-physical mapping regardless of enumeration order
            val parentLogicalByPhysical = mutableMapOf<String, String>()
            for (rec in records.values) {
                for (physId in rec.physicalCameraIds) {
                    parentLogicalByPhysical.putIfAbsent(physId, rec.id)
                }
            }

            // Convert to CameraLensInfo with exact logical/physical status and lens role
            val modules = records.values.map { rec ->
                val parentId = parentLogicalByPhysical[rec.id]
                val isPhysicalSub = parentId != null || (!rec.isFromPublicList && !rec.isLogicalMultiCamera)
                val isMacroHint = rec.minFocusDiopters != null && rec.minFocusDiopters >= 10f &&
                    (rec.megapixels.substringBefore(" ").toDoubleOrNull() ?: 99.0) <= 5.5
                val lensRole = when {
                    rec.isLogicalMultiCamera && parentId == null -> "Logical Multi-Camera Array"
                    rec.facingInt == CameraCharacteristics.LENS_FACING_FRONT -> "Selfie / Front"
                    rec.facingInt == CameraCharacteristics.LENS_FACING_EXTERNAL -> "External Lens"
                    rec.capabilities.contains("Depth") -> "Depth Sensor"
                    isMacroHint -> "Macro / Close-Focus"
                    rec.equiv35mmVal != null && rec.equiv35mmVal < 20.0 -> "Ultra-Wide"
                    rec.equiv35mmVal != null && rec.equiv35mmVal > 45.0 -> "Telephoto"
                    rec.equiv35mmVal != null -> "Wide / Main"
                    else -> if (isPhysicalSub) "Auxiliary Lens" else "Standard"
                }

                CameraLensInfo(
                    id = rec.id,
                    facing = rec.facing,
                    megapixels = rec.megapixels,
                    pixelArray = rec.pixelArray,
                    physicalSizeMm = rec.physicalSizeMm,
                    apertures = rec.apertures,
                    focalLengthsMm = rec.focalLengthsMm,
                    hasFlash = rec.hasFlash,
                    hardwareLevel = rec.hardwareLevel,
                    capabilities = rec.capabilities,
                    isLogicalMultiCamera = rec.isLogicalMultiCamera,
                    isPhysicalSubCamera = isPhysicalSub,
                    parentLogicalId = parentId,
                    physicalCameraIds = rec.physicalCameraIds,
                    equivalentFocalLength35mm = rec.equiv35mmStr,
                    lensRole = lensRole,
                    zoomRatioRange = rec.zoomRatioRange,
                    isFromPublicCameraList = rec.isFromPublicList,
                    maxJpegResolution = rec.maxJpegResolution,
                    activeArraySize = rec.activeArraySize,
                    hasOis = rec.hasOis,
                    focusInfo = rec.focusInfo,
                    sensorOrientationDeg = rec.sensorOrientationDeg
                )
            }

            lastCameraSummary = CameraEnumerationSummary(
                publicCameraIds = publicIds,
                concurrentCameraSets = concurrentSets,
                physicalSubIds = modules.filter { it.parentLogicalId != null }.map { it.id },
                probedAuxiliaryIds = modules.filter { !it.isFromPublicCameraList && it.parentLogicalId == null }.map { it.id }
            )

            // Deterministic ordering: Rear (logical then children by focal eq.), Front, External, ID
            modules.sortedWith(
                compareBy<CameraLensInfo>(
                    { facingSortRank(it.facing) },
                    { if (it.isLogicalMultiCamera && !it.isPhysicalSubCamera) 0 else 1 },
                    { it.parentLogicalId ?: it.id },
                    { parseNumericEquivFocal(it.equivalentFocalLength35mm) },
                    { it.id.toIntOrNull() ?: Int.MAX_VALUE },
                    { it.id }
                )
            )
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun facingSortRank(facing: String): Int = when {
        facing.startsWith("Rear") -> 0
        facing.startsWith("Front") -> 1
        facing.startsWith("External") -> 2
        else -> 3
    }

    private fun parseNumericEquivFocal(equiv: String): Double {
        val match = Regex("""\d+(?:\.\d+)?""").find(equiv)
        return match?.value?.toDoubleOrNull() ?: Double.MAX_VALUE
    }

    private fun readRawCameraRecord(
        cm: CameraManager,
        id: String,
        isFromPublicList: Boolean
    ): RawCameraRecord? {
        return try {
            val chars = cm.getCameraCharacteristics(id)
            val facingInt = chars.get(CameraCharacteristics.LENS_FACING)
            val facing = when (facingInt) {
                CameraCharacteristics.LENS_FACING_BACK -> "Rear Camera"
                CameraCharacteristics.LENS_FACING_FRONT -> "Front Camera"
                CameraCharacteristics.LENS_FACING_EXTERNAL -> "External Camera"
                else -> "Camera #$id"
            }

            val pixelSize = chars.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE)
            val activeRect = chars.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE)
            val widthPx = when {
                pixelSize != null && pixelSize.width > 0 -> pixelSize.width
                activeRect != null && activeRect.width() > 0 -> activeRect.width()
                else -> 0
            }
            val heightPx = when {
                pixelSize != null && pixelSize.height > 0 -> pixelSize.height
                activeRect != null && activeRect.height() > 0 -> activeRect.height()
                else -> 0
            }
            val mpStr: String
            val arrayStr: String
            if (widthPx > 0 && heightPx > 0) {
                val mp = (widthPx.toLong() * heightPx.toLong()) / 1_000_000.0
                mpStr = String.format(Locale.getDefault(), "%.1f MP", mp)
                arrayStr = "$widthPx × $heightPx"
            } else {
                mpStr = "Unavailable"
                arrayStr = "Unavailable"
            }

            val physSize = chars.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)
            val physStr = if (physSize != null && physSize.width > 0f && physSize.height > 0f) {
                String.format(Locale.getDefault(), "%.2f × %.2f mm", physSize.width, physSize.height)
            } else {
                "Unavailable"
            }

            val apertures = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES)
            val apertureStr = if (apertures != null && apertures.isNotEmpty()) {
                apertures.joinToString(", ") { String.format(Locale.getDefault(), "f/%.2f", it) }
            } else {
                "Unavailable"
            }

            val focals = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
            val focalStr = if (focals != null && focals.isNotEmpty()) {
                focals.joinToString(", ") { String.format(Locale.getDefault(), "%.2f mm", it) }
            } else {
                "Unavailable"
            }

            val equiv35mmVal: Double? = if (
                focals != null && focals.isNotEmpty() &&
                physSize != null && physSize.width > 0f && physSize.height > 0f
            ) {
                val sensorDiag = sqrt(
                    physSize.width.toDouble() * physSize.width.toDouble() +
                        physSize.height.toDouble() * physSize.height.toDouble()
                )
                if (sensorDiag > 0.1) focals[0].toDouble() * (43.2666 / sensorDiag) else null
            } else {
                null
            }
            val equiv35mmStr = equiv35mmVal?.let {
                String.format(Locale.getDefault(), "~%.0f mm (35mm eq.)", it)
            } ?: "Unavailable"

            val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) ?: false

            val hwLevel = when (chars.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)) {
                CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_3 -> "LEVEL_3 (Full + RAW/YUV)"
                CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_FULL -> "FULL"
                CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED -> "LIMITED"
                CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY -> "LEGACY"
                CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_EXTERNAL -> "EXTERNAL"
                else -> "Standard"
            }

            val capsRaw = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
            val caps = capsRaw?.toList()?.mapNotNull { cap ->
                when (cap) {
                    CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW -> "RAW"
                    CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR -> "Manual Sensor"
                    CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_POST_PROCESSING -> "Manual ISP"
                    CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_DEPTH_OUTPUT -> "Depth"
                    CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA -> "Multi-Camera"
                    CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MOTION_TRACKING -> "Motion Tracking"
                    else -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                        cap == CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_SYSTEM_CAMERA
                    ) "System Camera" else null
                }
            }?.distinct() ?: emptyList()

            val physicalIds = try {
                chars.physicalCameraIds?.toList()?.sortedWith(
                    compareBy({ it.toIntOrNull() ?: Int.MAX_VALUE }, { it })
                ) ?: emptyList()
            } catch (_: Throwable) {
                emptyList()
            }
            val isLogicalMulti = physicalIds.isNotEmpty() || caps.contains("Multi-Camera")

            val zoomRangeStr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                try {
                    chars.get(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE)?.let { range ->
                        String.format(Locale.getDefault(), "%.1f× – %.1f×", range.lower, range.upper)
                    } ?: "Unavailable"
                } catch (_: Throwable) {
                    "Unavailable"
                }
            } else {
                "Unavailable"
            }

            val activeArrayStr = activeRect?.let { "${it.width()} × ${it.height()}" } ?: "Unavailable"

            val maxJpegStr = try {
                val streamMap = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
                val bestDefault = streamMap?.getOutputSizes(ImageFormat.JPEG)
                    ?.maxByOrNull { it.width.toLong() * it.height.toLong() }
                val bestMaxRes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    try {
                        chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP_MAXIMUM_RESOLUTION)
                            ?.getOutputSizes(ImageFormat.JPEG)
                            ?.maxByOrNull { it.width.toLong() * it.height.toLong() }
                    } catch (_: Throwable) {
                        null
                    }
                } else {
                    null
                }
                val defaultArea = bestDefault?.let { it.width.toLong() * it.height.toLong() } ?: 0L
                val maxResArea = bestMaxRes?.let { it.width.toLong() * it.height.toLong() } ?: 0L
                when {
                    bestMaxRes != null && maxResArea > defaultArea && bestDefault != null -> {
                        val defMp = defaultArea / 1_000_000.0
                        val fullMp = maxResArea / 1_000_000.0
                        String.format(
                            Locale.getDefault(),
                            "%.1f MP default · %.1f MP max (%d × %d)",
                            defMp,
                            fullMp,
                            bestMaxRes.width,
                            bestMaxRes.height
                        )
                    }
                    bestDefault != null && defaultArea > 0L -> {
                        val mp = defaultArea / 1_000_000.0
                        String.format(Locale.getDefault(), "%.1f MP (%d × %d)", mp, bestDefault.width, bestDefault.height)
                    }
                    else -> "Unavailable"
                }
            } catch (_: Throwable) {
                "Unavailable"
            }

            val hasOis = try {
                val oisModes = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_OPTICAL_STABILIZATION)
                oisModes?.contains(CameraCharacteristics.LENS_OPTICAL_STABILIZATION_MODE_ON)
            } catch (_: Throwable) {
                null
            }

            val minFocusDiopters = try {
                chars.get(CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE)
            } catch (_: Throwable) {
                null
            }

            val focusInfo = when {
                minFocusDiopters == null -> "Unavailable"
                minFocusDiopters <= 0.001f -> "Fixed Focus (FF)"
                else -> {
                    val minDistCm = (100f / minFocusDiopters)
                    String.format(Locale.getDefault(), "Auto Focus (min ~%.0f cm)", minDistCm)
                }
            }

            val orientationDeg = try {
                chars.get(CameraCharacteristics.SENSOR_ORIENTATION)
            } catch (_: Throwable) {
                null
            }

            RawCameraRecord(
                id = id,
                facingInt = facingInt,
                facing = facing,
                megapixels = mpStr,
                pixelArray = arrayStr,
                physicalSizeMm = physStr,
                apertures = apertureStr,
                focalLengthsMm = focalStr,
                equiv35mmVal = equiv35mmVal,
                equiv35mmStr = equiv35mmStr,
                hasFlash = hasFlash,
                hardwareLevel = hwLevel,
                capabilities = caps,
                physicalCameraIds = physicalIds,
                isLogicalMultiCamera = isLogicalMulti,
                zoomRatioRange = zoomRangeStr,
                isFromPublicList = isFromPublicList,
                maxJpegResolution = maxJpegStr,
                activeArraySize = activeArrayStr,
                hasOis = hasOis,
                minFocusDiopters = minFocusDiopters,
                focusInfo = focusInfo,
                sensorOrientationDeg = orientationDeg
            )
        } catch (_: Throwable) {
            null
        }
    }

    fun getExtendedDisplayInfo(): ExtendedDisplayInfo {
        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager

        val display: Display? = try {
            displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        } catch (_: Throwable) {
            @Suppress("DEPRECATION")
            try { windowManager?.defaultDisplay } catch (_: Throwable) { null }
        }

        val metrics = DisplayMetrics()
        try {
            @Suppress("DEPRECATION")
            display?.getRealMetrics(metrics)
        } catch (_: Throwable) {
        }

        var widthPx = metrics.widthPixels
        var heightPx = metrics.heightPixels
        if ((widthPx <= 0 || heightPx <= 0) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && windowManager != null) {
            try {
                val bounds = windowManager.maximumWindowMetrics.bounds
                widthPx = bounds.width()
                heightPx = bounds.height()
            } catch (_: Throwable) {
            }
        }

        val densityDpi = metrics.densityDpi
        val xdpi = metrics.xdpi.takeIf { it > 0f && !it.isNaN() }
        val ydpi = metrics.ydpi.takeIf { it > 0f && !it.isNaN() }

        val diagonal = if (widthPx > 0 && heightPx > 0 && xdpi != null && ydpi != null) {
            val xi = widthPx.toDouble() / xdpi
            val yi = heightPx.toDouble() / ydpi
            val diag = sqrt(xi * xi + yi * yi)
            if (!diag.isNaN() && !diag.isInfinite() && diag in 2.0..20.0) diag else null
        } else {
            null
        }

        val refreshRate = display?.refreshRate ?: 60f
        val supportedRates = try {
            display?.supportedModes
                ?.map { (it.refreshRate * 10f).roundToInt() / 10f }
                ?.distinct()
                ?.sorted()
                ?: listOf((refreshRate * 10f).roundToInt() / 10f)
        } catch (_: Throwable) {
            listOf((refreshRate * 10f).roundToInt() / 10f)
        }

        val hdrCaps = try { display?.hdrCapabilities } catch (_: Throwable) { null }
        @Suppress("DEPRECATION")
        val hdrTypes = hdrCaps?.supportedHdrTypes?.map { type ->
            when (type) {
                Display.HdrCapabilities.HDR_TYPE_DOLBY_VISION -> "Dolby Vision"
                Display.HdrCapabilities.HDR_TYPE_HDR10 -> "HDR10"
                Display.HdrCapabilities.HDR_TYPE_HLG -> "HLG"
                Display.HdrCapabilities.HDR_TYPE_HDR10_PLUS -> "HDR10+"
                else -> "HDR ($type)"
            }
        }?.distinct().orEmpty()

        val maxLum = hdrCaps?.desiredMaxLuminance?.takeIf { it > 0f && !it.isNaN() }
        val minLum = hdrCaps?.desiredMinLuminance?.takeIf { it >= 0f && !it.isNaN() }
        val wideGamut = try { display?.isWideColorGamut } catch (_: Throwable) { null }

        return ExtendedDisplayInfo(
            resolution = if (widthPx > 0 && heightPx > 0) "$widthPx × $heightPx" else "Unavailable",
            widthPx = widthPx,
            heightPx = heightPx,
            densityDpi = densityDpi,
            xdpi = xdpi,
            ydpi = ydpi,
            refreshRateHz = refreshRate,
            supportedRefreshRatesHz = supportedRates,
            diagonalInches = diagonal,
            hdrTypes = hdrTypes,
            maxLuminanceNits = maxLum,
            minLuminanceNits = minLum,
            isWideColorGamut = wideGamut
        )
    }
}
