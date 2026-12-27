package com.example

import com.example.device.CameraOpticalCalculator
import com.example.device.CameraOutputClassification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraOpticalCalculatorTest {

    @Test
    fun `moto g85 main binned sensor pitch heuristic flags likely binned without guessing MP`() {
        val metrics = CameraOpticalCalculator.evaluate(
            widthPx = 4096,
            heightPx = 3096,
            physWidthMm = 6.56f,
            physHeightMm = 4.92f,
            maxResWidthPx = null,
            maxResHeightPx = null,
            binningX = null,
            binningY = null,
            hasMaxResJpegBiggerThanDefault = false,
            isLogicalVirtual = false,
            supportsUltraHighRes = false,
            isFrontFacing = false
        )

        assertEquals(12.68, metrics.reportedMp!!, 0.05)
        assertEquals(8.20, metrics.sensorDiagonalMm!!, 0.05)
        assertEquals("~1/1.95\"", metrics.opticalFormatClass)
        assertEquals(1.60, metrics.effectivePixelPitchUm!!, 0.02)
        assertEquals("1.60 µm", metrics.pixelPitchLabel)
        assertEquals(CameraOutputClassification.BINNED_SUSPECTED, metrics.outputClassification)
        assertFalse(metrics.binningFactorIsMeasured)
        assertNotNull(metrics.analysisNote)
    }

    @Test
    fun `moto g85 ultrawide 8mp sensor classified as native standard`() {
        val metrics = CameraOpticalCalculator.evaluate(
            widthPx = 3264,
            heightPx = 2488,
            physWidthMm = 3.66f,
            physHeightMm = 2.79f,
            maxResWidthPx = null,
            maxResHeightPx = null,
            binningX = null,
            binningY = null,
            hasMaxResJpegBiggerThanDefault = false,
            isLogicalVirtual = false,
            supportsUltraHighRes = false,
            isFrontFacing = false
        )

        assertEquals(8.12, metrics.reportedMp!!, 0.05)
        assertEquals(1.12, metrics.effectivePixelPitchUm!!, 0.02)
        assertEquals(CameraOutputClassification.NATIVE_STANDARD, metrics.outputClassification)
    }

    @Test
    fun `moto g85 selfie 8mp large pitch classified as likely binned`() {
        val metrics = CameraOpticalCalculator.evaluate(
            widthPx = 3264,
            heightPx = 2448,
            physWidthMm = 4.57f,
            physHeightMm = 3.43f,
            maxResWidthPx = null,
            maxResHeightPx = null,
            binningX = null,
            binningY = null,
            hasMaxResJpegBiggerThanDefault = false,
            isLogicalVirtual = false,
            supportsUltraHighRes = false,
            isFrontFacing = true
        )

        assertEquals(7.99, metrics.reportedMp!!, 0.05)
        assertEquals(1.40, metrics.effectivePixelPitchUm!!, 0.02)
        assertEquals(CameraOutputClassification.BINNED_SUSPECTED, metrics.outputClassification)
    }

    @Test
    fun `api 31 explicit binning factor and max resolution array report confirmed 4-in-1`() {
        val metrics = CameraOpticalCalculator.evaluate(
            widthPx = 4080,
            heightPx = 3072,
            physWidthMm = 6.53f,
            physHeightMm = 4.92f,
            maxResWidthPx = 8160,
            maxResHeightPx = 6144,
            binningX = 2,
            binningY = 2,
            hasMaxResJpegBiggerThanDefault = true,
            isLogicalVirtual = false,
            supportsUltraHighRes = true,
            isFrontFacing = false
        )

        assertEquals(50.14, metrics.unbinnedMp!!, 0.05)
        assertEquals("2×2 (4-in-1)", metrics.binningFactorLabel)
        assertTrue(metrics.binningFactorIsMeasured)
        assertEquals(CameraOutputClassification.BINNED_CONFIRMED, metrics.outputClassification)
    }

    @Test
    fun `logical multi-camera without binning is classified as virtual logical stream`() {
        val metrics = CameraOpticalCalculator.evaluate(
            widthPx = 4032,
            heightPx = 3024,
            physWidthMm = 7.56f,
            physHeightMm = 5.67f,
            maxResWidthPx = null,
            maxResHeightPx = null,
            binningX = null,
            binningY = null,
            hasMaxResJpegBiggerThanDefault = false,
            isLogicalVirtual = true,
            supportsUltraHighRes = false,
            isFrontFacing = false
        )

        assertEquals(CameraOutputClassification.VIRTUAL_LOGICAL, metrics.outputClassification)
        assertEquals("Virtual Composite", metrics.binningFactorLabel)
    }

    @Test
    fun `raw sensor larger than default array confirms binning and computes native pitch`() {
        val metrics = CameraOpticalCalculator.evaluate(
            widthPx = 4096,
            heightPx = 3072,
            physWidthMm = 6.55f,
            physHeightMm = 4.92f,
            maxResWidthPx = null,
            maxResHeightPx = null,
            binningX = null,
            binningY = null,
            hasMaxResJpegBiggerThanDefault = false,
            isLogicalVirtual = false,
            supportsUltraHighRes = false,
            isFrontFacing = false,
            maxRawWidthPx = 8192,
            maxRawHeightPx = 6144
        )

        assertEquals(50.33, metrics.unbinnedMp!!, 0.05)
        assertEquals(1.60, metrics.effectivePixelPitchUm!!, 0.02)
        assertEquals(0.80, metrics.nativePixelPitchUm!!, 0.02)
        assertEquals("0.80 µm", metrics.nativePixelPitchLabel)
        assertEquals("2×2 (4-in-1, calc.)", metrics.binningFactorLabel)
        assertEquals(CameraOutputClassification.BINNED_CONFIRMED, metrics.outputClassification)
    }

    @Test
    fun `cropped 16x9 array on 4x3 physical sensor flags aspect ratio mismatch`() {
        val metrics = CameraOpticalCalculator.evaluate(
            widthPx = 3840,
            heightPx = 2160,
            physWidthMm = 6.56f,
            physHeightMm = 4.92f,
            maxResWidthPx = null,
            maxResHeightPx = null,
            binningX = null,
            binningY = null,
            hasMaxResJpegBiggerThanDefault = false,
            isLogicalVirtual = false,
            supportsUltraHighRes = false,
            isFrontFacing = false
        )

        assertTrue(metrics.aspectRatioMismatch)
        assertTrue(metrics.analysisNote!!.contains("aspect ratio", ignoreCase = true))
    }
}
