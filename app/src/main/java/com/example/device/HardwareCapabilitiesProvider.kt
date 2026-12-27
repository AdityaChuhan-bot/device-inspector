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

enum class CameraLensKind(val label: String) {
    LOGICAL_VIRTUAL("Logical Multi-Camera (Virtual)"),
    PHYSICAL_STANDALONE("Physical Standalone Lens"),
    PHYSICAL_SUB("Physical Sub-Lens"),
    PHYSICAL_AUX("Physical Auxiliary Lens")
}

enum class CameraOutputClassification(val label: String) {
    UNBINNED_FULL("Full / Unbinned"),
    BINNED_CONFIRMED("Binned Output (HAL Verified)"),
    BINNED_SUSPECTED("Likely Binned (Pitch Heuristic)"),
    VIRTUAL_LOGICAL("Virtual / Multi-Lens Stream"),
    NATIVE_STANDARD("Native / Standard Array"),
    UNAVAILABLE("Unavailable")
}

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
    val sensorOrientationDeg: Int? = null,
    // --- Accurate Physical Sensor & Binning Telemetry ---
    val lensKind: CameraLensKind = CameraLensKind.PHYSICAL_STANDALONE,
    val outputClassification: CameraOutputClassification = CameraOutputClassification.UNAVAILABLE,
    val reportedMegapixelsVal: Double? = null,
    val unbinnedMaxPixelArray: String = "Unavailable",
    val unbinnedMaxMegapixelsVal: Double? = null,
    val unbinnedActiveArraySize: String = "Unavailable",
    val binningFactorLabel: String = "Unavailable",
    val binningFactorIsMeasured: Boolean = false,
    val supportsUltraHighRes: Boolean = false,
    val sensorDiagonalMm: Double? = null,
    val opticalFormatClass: String = "Unavailable",
    val effectivePixelPitchUm: Double? = null,
    val pixelPitchLabel: String = "Unavailable",
    val sensorAnalysisNote: String? = null,
    val activeArrayMegapixels: String = "Unavailable",
    val maxRawResolution: String = "Unavailable",
    val nativePixelPitchUm: Double? = null,
    val nativePixelPitchLabel: String = "Unavailable",
    val aspectRatioMismatch: Boolean = false,
    val duplicateOfCameraId: String? = null
)

data class CameraEnumerationSummary(
    val publicCameraIds: List<String> = emptyList(),
    val concurrentCameraSets: List<List<String>> = emptyList(),
    val physicalSubIds: List<String> = emptyList(),
    val probedAuxiliaryIds: List<String> = emptyList(),
    val logicalVirtualIds: List<String> = emptyList(),
    val physicalLensIds: List<String> = emptyList(),
    val duplicateAliasIds: List<String> = emptyList()
)

internal data class CameraOpticalMetrics(
    val reportedMp: Double?,
    val sensorDiagonalMm: Double?,
    val opticalFormatClass: String,
    val effectivePixelPitchUm: Double?,
    val pixelPitchLabel: String,
    val nativePixelPitchUm: Double?,
    val nativePixelPitchLabel: String,
    val unbinnedMp: Double?,
    val binningFactorLabel: String,
    val binningFactorIsMeasured: Boolean,
    val aspectRatioMismatch: Boolean,
    val outputClassification: CameraOutputClassification,
    val analysisNote: String?
)

internal object CameraOpticalCalculator {

    fun calculateMegapixels(widthPx: Int, heightPx: Int): Double? {
        if (widthPx <= 0 || heightPx <= 0) return null
        return (widthPx.toLong() * heightPx.toLong()) / 1_000_000.0
    }

    fun calculateSensorDiagonalMm(widthMm: Float, heightMm: Float): Double? {
        if (widthMm <= 0f || heightMm <= 0f) return null
        return sqrt(widthMm.toDouble() * widthMm.toDouble() + heightMm.toDouble() * heightMm.toDouble())
    }

    /**
     * Converts sensor diagonal in millimeters into approximate smartphone optical format class
     * (industry 16 mm ≈ 1"-type convention for sub-16 mm sensors).
     */
    fun calculateOpticalFormat(diagonalMm: Double?): String {
        if (diagonalMm == null || diagonalMm <= 0.1) return "Unavailable"
        return if (diagonalMm < 16.0) {
            val denom = 16.0 / diagonalMm
            String.format(Locale.US, "~1/%.2f\"", denom)
        } else {
            val ratio = diagonalMm / 16.0
            String.format(Locale.US, "~%.2f\"", ratio)
        }
    }

    fun calculateEffectivePixelPitchUm(
        widthMm: Float,
        heightMm: Float,
        widthPx: Int,
        heightPx: Int
    ): Double? {
        if (widthMm <= 0f || heightMm <= 0f || widthPx <= 0 || heightPx <= 0) return null
        val pitchW = (widthMm.toDouble() * 1000.0) / widthPx.toDouble()
        val pitchH = (heightMm.toDouble() * 1000.0) / heightPx.toDouble()
        return (pitchW + pitchH) / 2.0
    }

    fun isAspectRatioMismatched(
        widthMm: Float?,
        heightMm: Float?,
        widthPx: Int,
        heightPx: Int
    ): Boolean {
        if (widthMm == null || heightMm == null || widthMm <= 0f || heightMm <= 0f || widthPx <= 0 || heightPx <= 0) {
            return false
        }
        val sensorRatio = widthMm.toDouble() / heightMm.toDouble()
        val arrayRatio = widthPx.toDouble() / heightPx.toDouble()
        val diff = kotlin.math.abs(sensorRatio - arrayRatio) / sensorRatio
        return diff > 0.04
    }

    fun evaluate(
        widthPx: Int,
        heightPx: Int,
        physWidthMm: Float?,
        physHeightMm: Float?,
        maxResWidthPx: Int?,
        maxResHeightPx: Int?,
        binningX: Int?,
        binningY: Int?,
        hasMaxResJpegBiggerThanDefault: Boolean,
        isLogicalVirtual: Boolean,
        supportsUltraHighRes: Boolean,
        isFrontFacing: Boolean,
        maxRawWidthPx: Int? = null,
        maxRawHeightPx: Int? = null
    ): CameraOpticalMetrics {
        val reportedMp = calculateMegapixels(widthPx, heightPx)
        val effectiveMaxW = when {
            maxResWidthPx != null && maxResWidthPx > 0 && maxResHeightPx != null && maxResHeightPx > 0 -> maxResWidthPx
            maxRawWidthPx != null && maxRawWidthPx > 0 && maxRawHeightPx != null && maxRawHeightPx > 0 -> maxRawWidthPx
            else -> null
        }
        val effectiveMaxH = when {
            maxResWidthPx != null && maxResWidthPx > 0 && maxResHeightPx != null && maxResHeightPx > 0 -> maxResHeightPx
            maxRawWidthPx != null && maxRawWidthPx > 0 && maxRawHeightPx != null && maxRawHeightPx > 0 -> maxRawHeightPx
            else -> null
        }
        val unbinnedMp = if (effectiveMaxW != null && effectiveMaxH != null) {
            calculateMegapixels(effectiveMaxW, effectiveMaxH)
        } else {
            null
        }
        val diagMm = if (physWidthMm != null && physHeightMm != null) {
            calculateSensorDiagonalMm(physWidthMm, physHeightMm)
        } else {
            null
        }
        val opticalFormat = calculateOpticalFormat(diagMm)
        val pitchUm = if (physWidthMm != null && physHeightMm != null) {
            calculateEffectivePixelPitchUm(physWidthMm, physHeightMm, widthPx, heightPx)
        } else {
            null
        }
        val pitchLabel = pitchUm?.let {
            String.format(Locale.US, "%.2f µm", it)
        } ?: "Unavailable"

        val defaultArea = if (widthPx > 0 && heightPx > 0) widthPx.toLong() * heightPx.toLong() else 0L
        val maxResArea = if (effectiveMaxW != null && effectiveMaxH != null) {
            effectiveMaxW.toLong() * effectiveMaxH.toLong()
        } else {
            0L
        }
        val maxResLarger = maxResArea > defaultArea && defaultArea > 0L

        val nativePitchUm = if (maxResLarger && physWidthMm != null && physHeightMm != null && effectiveMaxW != null && effectiveMaxH != null) {
            calculateEffectivePixelPitchUm(physWidthMm, physHeightMm, effectiveMaxW, effectiveMaxH)
        } else {
            null
        }
        val nativePitchLabel = nativePitchUm?.let {
            String.format(Locale.US, "%.2f µm", it)
        } ?: "Unavailable"

        val aspectMismatch = isAspectRatioMismatched(physWidthMm, physHeightMm, widthPx, heightPx)

        // Priority 1: Explicit API 31+ SENSOR_INFO_BINNING_FACTOR
        val explicitBinning = binningX != null && binningY != null && (binningX > 1 || binningY > 1)

        val binningLabel: String
        val binningMeasured: Boolean
        val classification: CameraOutputClassification
        val note: String?

        when {
            explicitBinning -> {
                val factor = binningX * binningY
                binningLabel = "${binningX}×${binningY} (${factor}-in-1)"
                binningMeasured = true
                classification = CameraOutputClassification.BINNED_CONFIRMED
                note = if (unbinnedMp != null && reportedMp != null) {
                    String.format(
                        Locale.US,
                        "HAL confirms %dx%d binning: %.1f MP unbinned array outputs %.1f MP default frames.",
                        binningX,
                        binningY,
                        unbinnedMp,
                        reportedMp
                    )
                } else {
                    "HAL reports active ${binningX}×${binningY} (${factor}-in-1) pixel binning via SENSOR_INFO_BINNING_FACTOR."
                }
            }
            maxResLarger -> {
                val ratio = (maxResArea.toDouble() / defaultArea.toDouble()).roundToInt()
                val side = sqrt(ratio.toDouble()).roundToInt().coerceAtLeast(1)
                binningLabel = if (side * side == ratio && ratio > 1) {
                    "${side}×${side} (${ratio}-in-1, calc.)"
                } else {
                    "~${ratio}× area ratio (calc.)"
                }
                binningMeasured = false
                classification = CameraOutputClassification.BINNED_CONFIRMED
                note = if (unbinnedMp != null && reportedMp != null) {
                    String.format(
                        Locale.US,
                        "HAL exposes a larger %.1f MP max-resolution sensor array vs. the %.1f MP default binned readout.",
                        unbinnedMp,
                        reportedMp
                    )
                } else {
                    null
                }
            }
            hasMaxResJpegBiggerThanDefault || supportsUltraHighRes -> {
                binningLabel = "Ultra-High-Res Capable"
                binningMeasured = true
                classification = CameraOutputClassification.BINNED_CONFIRMED
                note = "Camera2 advertises an ultra-high-resolution stream exceeding the default binned JPEG output."
            }
            isLogicalVirtual -> {
                binningLabel = "Virtual Composite"
                binningMeasured = false
                classification = CameraOutputClassification.VIRTUAL_LOGICAL
                note = "Logical multi-camera ID combining multiple physical sensors; inspect grouped physical sub-IDs for native sensor specs."
            }
            reportedMp != null && pitchUm != null && pitchUm >= 1.48 && reportedMp in 10.0..17.5 -> {
                binningLabel = "Unverified (pitch suggests binning)"
                binningMeasured = false
                classification = CameraOutputClassification.BINNED_SUSPECTED
                note = String.format(
                    Locale.US,
                    "Effective pixel pitch (%.2f µm) is large relative to typical ~0.6–0.9 µm native pixels — consistent with default pixel binning (OEM HAL hides max-res array; native MP is not guessed).",
                    pitchUm
                )
            }
            reportedMp != null && pitchUm != null && pitchUm >= 1.32 && reportedMp in 7.0..9.5 && isFrontFacing -> {
                binningLabel = "Unverified (pitch suggests binning)"
                binningMeasured = false
                classification = CameraOutputClassification.BINNED_SUSPECTED
                note = String.format(
                    Locale.US,
                    "Effective pixel pitch (%.2f µm) on this front sensor is consistent with 4-in-1 Quad Pixel binning (OEM HAL hides max-res array; native MP is not guessed).",
                    pitchUm
                )
            }
            reportedMp != null && reportedMp >= 20.0 -> {
                binningLabel = "None reported (full res)"
                binningMeasured = false
                classification = CameraOutputClassification.UNBINNED_FULL
                note = "Reported pixel array is unbinned / high-resolution."
            }
            reportedMp != null -> {
                binningLabel = "None reported"
                binningMeasured = false
                classification = CameraOutputClassification.NATIVE_STANDARD
                note = null
            }
            else -> {
                binningLabel = "Unavailable"
                binningMeasured = false
                classification = CameraOutputClassification.UNAVAILABLE
                note = null
            }
        }

        val finalNote = when {
            aspectMismatch && note != null -> "$note Reported pixel array aspect ratio differs from physical sensor dimensions (>4%), indicating a cropped/processed readout."
            aspectMismatch -> "Reported pixel array aspect ratio differs from physical sensor dimensions (>4%), indicating a cropped or processed readout."
            else -> note
        }

        return CameraOpticalMetrics(
            reportedMp = reportedMp,
            sensorDiagonalMm = diagMm,
            opticalFormatClass = opticalFormat,
            effectivePixelPitchUm = pitchUm,
            pixelPitchLabel = pitchLabel,
            nativePixelPitchUm = nativePitchUm,
            nativePixelPitchLabel = nativePitchLabel,
            unbinnedMp = if (maxResLarger) unbinnedMp else null,
            binningFactorLabel = binningLabel,
            binningFactorIsMeasured = binningMeasured,
            aspectRatioMismatch = aspectMismatch,
            outputClassification = classification,
            analysisNote = finalNote
        )
    }
}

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
        val sensorOrientationDeg: Int?,
        val widthPx: Int,
        val heightPx: Int,
        val physWidthMm: Float?,
        val physHeightMm: Float?,
        val unbinnedMaxPixelArray: String,
        val unbinnedActiveArraySize: String,
        val supportsUltraHighRes: Boolean,
        val activeArrayMegapixels: String,
        val maxRawResolution: String,
        val sensorSignature: String?,
        val metrics: CameraOpticalMetrics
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

            // Detect duplicate virtual/alias IDs sharing an identical physical sensor signature
            val canonicalIdBySignature = mutableMapOf<String, String>()
            val duplicateOfById = mutableMapOf<String, String>()
            val signatureCandidates = records.values.sortedWith(
                compareBy(
                    { if (it.id in parentLogicalByPhysical) 0 else 1 },
                    { if (it.isLogicalMultiCamera) 1 else 0 },
                    { if (it.isFromPublicList) 0 else 1 },
                    { it.id.toIntOrNull() ?: Int.MAX_VALUE },
                    { it.id }
                )
            )
            for (rec in signatureCandidates) {
                val sig = rec.sensorSignature ?: continue
                val canonical = canonicalIdBySignature[sig]
                if (canonical == null) {
                    canonicalIdBySignature[sig] = rec.id
                } else if (canonical != rec.id) {
                    duplicateOfById[rec.id] = canonical
                }
            }

            // Convert to CameraLensInfo with exact logical/virtual vs physical lens classification
            val modules = records.values.map { rec ->
                val parentId = parentLogicalByPhysical[rec.id]
                val duplicateOf = duplicateOfById[rec.id]
                val lensKind = when {
                    parentId != null -> CameraLensKind.PHYSICAL_SUB
                    rec.isLogicalMultiCamera -> CameraLensKind.LOGICAL_VIRTUAL
                    !rec.isFromPublicList -> CameraLensKind.PHYSICAL_AUX
                    else -> CameraLensKind.PHYSICAL_STANDALONE
                }
                val isPhysicalSub = lensKind == CameraLensKind.PHYSICAL_SUB || lensKind == CameraLensKind.PHYSICAL_AUX
                val isMacroHint = rec.minFocusDiopters != null && rec.minFocusDiopters >= 10f &&
                    (rec.metrics.reportedMp ?: 99.0) <= 5.5
                val lensRole = when {
                    lensKind == CameraLensKind.LOGICAL_VIRTUAL -> "Logical Multi-Camera Array"
                    rec.facingInt == CameraCharacteristics.LENS_FACING_FRONT -> "Selfie / Front"
                    rec.facingInt == CameraCharacteristics.LENS_FACING_EXTERNAL -> "External Lens"
                    rec.capabilities.contains("Depth") -> "Depth Sensor"
                    isMacroHint -> "Macro / Close-Focus"
                    rec.equiv35mmVal != null && rec.equiv35mmVal < 20.0 -> "Ultra-Wide"
                    rec.equiv35mmVal != null && rec.equiv35mmVal > 45.0 -> "Telephoto"
                    rec.equiv35mmVal != null -> "Wide / Main"
                    else -> if (isPhysicalSub) "Auxiliary Lens" else "Standard"
                }

                val mergedNote = when {
                    duplicateOf != null && rec.metrics.analysisNote != null ->
                        "Shares identical physical sensor & focal signature with ID $duplicateOf (possible virtual alias). ${rec.metrics.analysisNote}"
                    duplicateOf != null ->
                        "Shares identical physical sensor & focal signature with ID $duplicateOf (possible virtual alias)."
                    else -> rec.metrics.analysisNote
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
                    sensorOrientationDeg = rec.sensorOrientationDeg,
                    lensKind = lensKind,
                    outputClassification = rec.metrics.outputClassification,
                    reportedMegapixelsVal = rec.metrics.reportedMp,
                    unbinnedMaxPixelArray = rec.unbinnedMaxPixelArray,
                    unbinnedMaxMegapixelsVal = rec.metrics.unbinnedMp,
                    unbinnedActiveArraySize = rec.unbinnedActiveArraySize,
                    binningFactorLabel = rec.metrics.binningFactorLabel,
                    binningFactorIsMeasured = rec.metrics.binningFactorIsMeasured,
                    supportsUltraHighRes = rec.supportsUltraHighRes,
                    sensorDiagonalMm = rec.metrics.sensorDiagonalMm,
                    opticalFormatClass = rec.metrics.opticalFormatClass,
                    effectivePixelPitchUm = rec.metrics.effectivePixelPitchUm,
                    pixelPitchLabel = rec.metrics.pixelPitchLabel,
                    sensorAnalysisNote = mergedNote,
                    activeArrayMegapixels = rec.activeArrayMegapixels,
                    maxRawResolution = rec.maxRawResolution,
                    nativePixelPitchUm = rec.metrics.nativePixelPitchUm,
                    nativePixelPitchLabel = rec.metrics.nativePixelPitchLabel,
                    aspectRatioMismatch = rec.metrics.aspectRatioMismatch,
                    duplicateOfCameraId = duplicateOf
                )
            }

            lastCameraSummary = CameraEnumerationSummary(
                publicCameraIds = publicIds,
                concurrentCameraSets = concurrentSets,
                physicalSubIds = modules.filter { it.parentLogicalId != null }.map { it.id },
                probedAuxiliaryIds = modules.filter { it.lensKind == CameraLensKind.PHYSICAL_AUX }.map { it.id },
                logicalVirtualIds = modules.filter { it.lensKind == CameraLensKind.LOGICAL_VIRTUAL }.map { it.id },
                physicalLensIds = modules.filter {
                    it.lensKind != CameraLensKind.LOGICAL_VIRTUAL && it.duplicateOfCameraId == null
                }.map { it.id },
                duplicateAliasIds = modules.filter { it.duplicateOfCameraId != null }.map { it.id }
            )

            // Deterministic ordering: Rear (logical then children by focal eq.), Front, External, ID
            modules.sortedWith(
                compareBy<CameraLensInfo>(
                    { facingSortRank(it.facing) },
                    { if (it.lensKind == CameraLensKind.LOGICAL_VIRTUAL) 0 else 1 },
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
                    else -> when {
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                            cap == CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_SYSTEM_CAMERA -> "System Camera"
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                            cap == CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_ULTRA_HIGH_RESOLUTION_SENSOR -> "Ultra-High-Res"
                        else -> null
                    }
                }
            }?.distinct() ?: emptyList()

            val supportsUltraHighRes = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                capsRaw?.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_ULTRA_HIGH_RESOLUTION_SENSOR) == true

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

            var hasMaxResJpegBigger = false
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
                hasMaxResJpegBigger = bestMaxRes != null && maxResArea > defaultArea && defaultArea > 0L
                when {
                    hasMaxResJpegBigger && bestMaxRes != null && bestDefault != null -> {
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

            // API 31+ ultra-high-resolution pixel array & binning factor
            val maxResPixelSize = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try {
                    chars.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE_MAXIMUM_RESOLUTION)
                } catch (_: Throwable) {
                    null
                }
            } else {
                null
            }
            val maxResActiveRect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try {
                    chars.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE_MAXIMUM_RESOLUTION)
                } catch (_: Throwable) {
                    null
                }
            } else {
                null
            }
            val binningFactor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try {
                    chars.get(CameraCharacteristics.SENSOR_INFO_BINNING_FACTOR)
                } catch (_: Throwable) {
                    null
                }
            } else {
                null
            }
            val unbinnedMaxArrayStr = if (maxResPixelSize != null && maxResPixelSize.width > 0 && maxResPixelSize.height > 0) {
                val mp = CameraOpticalCalculator.calculateMegapixels(maxResPixelSize.width, maxResPixelSize.height) ?: 0.0
                String.format(Locale.getDefault(), "%.1f MP (%d × %d)", mp, maxResPixelSize.width, maxResPixelSize.height)
            } else {
                "Unavailable"
            }
            val unbinnedActiveStr = maxResActiveRect?.let { "${it.width()} × ${it.height()}" } ?: "Unavailable"

            val activeArrayMpStr = activeRect?.let {
                val mp = CameraOpticalCalculator.calculateMegapixels(it.width(), it.height())
                mp?.let { v -> String.format(Locale.getDefault(), "%.1f MP", v) }
            } ?: "Unavailable"

            var bestRawW: Int? = null
            var bestRawH: Int? = null
            val maxRawStr = try {
                val streamMap = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
                val defaultRaw = streamMap?.getOutputSizes(ImageFormat.RAW_SENSOR)
                    ?.maxByOrNull { it.width.toLong() * it.height.toLong() }
                val maxResRaw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    try {
                        chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP_MAXIMUM_RESOLUTION)
                            ?.getOutputSizes(ImageFormat.RAW_SENSOR)
                            ?.maxByOrNull { it.width.toLong() * it.height.toLong() }
                    } catch (_: Throwable) {
                        null
                    }
                } else {
                    null
                }
                val bestRaw = listOfNotNull(defaultRaw, maxResRaw)
                    .maxByOrNull { it.width.toLong() * it.height.toLong() }
                if (bestRaw != null && bestRaw.width > 0 && bestRaw.height > 0) {
                    bestRawW = bestRaw.width
                    bestRawH = bestRaw.height
                    val rawMp = CameraOpticalCalculator.calculateMegapixels(bestRaw.width, bestRaw.height) ?: 0.0
                    String.format(Locale.getDefault(), "%.1f MP (%d × %d)", rawMp, bestRaw.width, bestRaw.height)
                } else {
                    "Unavailable"
                }
            } catch (_: Throwable) {
                "Unavailable"
            }

            val sensorSignature = if (physSize != null && physSize.width > 0f && physSize.height > 0f && focals != null && focals.isNotEmpty()) {
                String.format(
                    Locale.US,
                    "%d:%.2fx%.2f@%.2f",
                    facingInt ?: -1,
                    physSize.width,
                    physSize.height,
                    focals[0]
                )
            } else {
                null
            }

            val metrics = CameraOpticalCalculator.evaluate(
                widthPx = widthPx,
                heightPx = heightPx,
                physWidthMm = physSize?.width,
                physHeightMm = physSize?.height,
                maxResWidthPx = maxResPixelSize?.width,
                maxResHeightPx = maxResPixelSize?.height,
                binningX = binningFactor?.width,
                binningY = binningFactor?.height,
                hasMaxResJpegBiggerThanDefault = hasMaxResJpegBigger,
                isLogicalVirtual = isLogicalMulti,
                supportsUltraHighRes = supportsUltraHighRes,
                isFrontFacing = facingInt == CameraCharacteristics.LENS_FACING_FRONT,
                maxRawWidthPx = bestRawW,
                maxRawHeightPx = bestRawH
            )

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
                sensorOrientationDeg = orientationDeg,
                widthPx = widthPx,
                heightPx = heightPx,
                physWidthMm = physSize?.width,
                physHeightMm = physSize?.height,
                unbinnedMaxPixelArray = unbinnedMaxArrayStr,
                unbinnedActiveArraySize = unbinnedActiveStr,
                supportsUltraHighRes = supportsUltraHighRes,
                activeArrayMegapixels = activeArrayMpStr,
                maxRawResolution = maxRawStr,
                sensorSignature = sensorSignature,
                metrics = metrics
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
