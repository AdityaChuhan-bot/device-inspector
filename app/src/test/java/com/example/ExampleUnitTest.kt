package com.example

import com.example.device.BatteryInfo
import com.example.device.BatterySessionStats
import com.example.device.formatBytes
import com.example.device.formatTemperature
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun batteryInfoAndSessionStatsDefaultsWork() {
    val info = BatteryInfo(
      percentage = 82,
      voltageVolts = 4.15f,
      voltageMillivolts = 4150,
      temperatureCelsius = 33.5f,
      temperatureFahrenheit = 92.3f,
      chargingStatus = "Charging",
      isPluggedIn = true,
      plugTypeDetail = "Fast AC Charger Connected",
      powerSource = "AC Wall Adapter",
      healthEstimate = 96,
      healthStatus = "Health Good",
      technology = "Li-ion",
      designCapacityMah = 5000.0,
      currentCapacityMah = 4100.0,
      remainingCapacityMah = 4100.0,
      chargeNeededToFullMah = 900.0,
      currentAmperageMa = 2200,
      averageAmperageMa = 1950,
      wattageWatts = 9.13f,
      energyCounterMwh = 17000.0,
      expectedTimeRemainingStr = "25m until full",
      expectedTimeMinutes = 25,
      chargeRatePercentPerHour = 44.0f,
      chargeRateMahPerHour = 2200f,
      chargeCycleEstimate = 42,
      incomingCurrentMa = 2200,
      outgoingCurrentMa = 0,
      incomingWatts = 9.13f,
      outgoingWatts = 0f,
      chargePercentPerHour = 44.0f,
      drainPercentPerHour = 0f,
      chargingSpeedTier = "Fast Charge (9.1W)"
    )
    val stats = BatterySessionStats(sessionStartPercentage = 80, peakIncomingMa = info.incomingCurrentMa)
    assertEquals(2200, stats.peakIncomingMa)
    assertEquals(100, stats.chargeAlertLimitPct)
    assertEquals(0, info.outgoingCurrentMa)
  }

  @Test
  fun formatTemperatureAndBytesProduceExpectedOutput() {
    assertTrue(formatTemperature(30.0f, useFahrenheit = false).contains("30.0"))
    assertTrue(formatTemperature(30.0f, useFahrenheit = true).contains("86.0"))
    assertEquals("1.0 GB", formatBytes(1024L * 1024L * 1024L))
  }
}
