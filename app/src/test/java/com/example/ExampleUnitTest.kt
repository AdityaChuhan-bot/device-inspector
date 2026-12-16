package com.example

import com.example.device.BatteryInfo
import com.example.device.BenchmarkRunRecord
import com.example.device.DiagnosticCategory
import com.example.device.formatBytes
import com.example.device.formatDurationMs
import com.example.device.formatTemperature
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun honestBatteryInfoPreservesNullUnavailableMetrics() {
        val info = BatteryInfo(
            percentage = 82,
            voltageVolts = 4.15f,
            voltageMillivolts = 4150,
            temperatureCelsius = 33.5f,
            temperatureFahrenheit = 92.3f,
            chargingStatus = "Charging",
            isPluggedIn = true,
            plugTypeDetail = "AC Power Connected",
            powerSource = "AC Adapter",
            healthStatus = "Good",
            technology = "Li-ion",
            designCapacityMah = null,
            chargeCounterMah = 4100.0,
            currentAmperageMa = null,
            averageAmperageMa = null,
            wattageWatts = null,
            energyCounterMwh = null,
            cycleCount = null,
            incomingCurrentMa = null,
            outgoingCurrentMa = 0,
            incomingWatts = null,
            outgoingWatts = null,
            chargePercentPerHour = null,
            drainPercentPerHour = null,
            chargingSpeedLabel = "Charging"
        )
        assertEquals(82, info.percentage)
        assertNull(info.cycleCount)
        assertNull(info.wattageWatts)
        assertNull(info.designCapacityMah)
    }

    @Test
    fun formattingHelpersProduceAccurateStrings() {
        assertTrue(formatTemperature(30.0f, useFahrenheit = false).contains("30.0"))
        assertTrue(formatTemperature(30.0f, useFahrenheit = true).contains("86.0"))
        assertEquals("1.0 GB", formatBytes(1024L * 1024L * 1024L))
        assertEquals("1h 1m", formatDurationMs(3_660_000L))
    }

    @Test
    fun diagnosticsCoversAllTenHardwareDomains() {
        assertEquals(10, DiagnosticCategory.entries.size)
        val record = BenchmarkRunRecord(
            id = 1L,
            timestampLabel = "12:00:00",
            overallScore = 2100,
            cpuScore = 2400,
            ramScore = 1800,
            storageScore = 1800,
            cpuSpeedKops = 512.0,
            ramSpeedMbs = 2100.0,
            storageSpeedMbs = 150.0,
            durationMs = 1800L
        )
        assertTrue(record.overallScore > 0)
    }
}
