package ru.kurs.atmosfera

import org.junit.Assert.*
import org.junit.Test
import ru.kurs.atmosfera.domain.model.PressureUnit
import ru.kurs.atmosfera.domain.model.WindUnit
import ru.kurs.atmosfera.domain.model.UpdateRate

class DisplayOptionsTest {
    @Test
    fun windUsesMetersPerSecondAsInput() {
        assertEquals(36.0, WindUnit.KMH.convert(10.0), 0.0001)
        assertEquals(22.36936, WindUnit.MPH.convert(10.0), 0.0001)
        assertEquals(10.0, WindUnit.MS.convert(10.0), 0.0001)
    }

    @Test
    fun pressureConvertsBackToHectopascals() {
        assertEquals(1013, PressureUnit.HPA.convert(760))
        assertEquals(760, PressureUnit.MMHG.convert(760))
    }

    @Test
    fun manualModeOnlyBootstrapsEmptyCache() {
        assertNull(UpdateRate.MANUAL.nextDelay(1, 200000000))
        assertEquals(0L, UpdateRate.MANUAL.nextDelay(0, 1000))
    }

    @Test
    fun automaticRefreshUsesRemainingTime() {
        assertEquals(1799000L, UpdateRate.HALF_HOUR.nextDelay(1000, 2000))
        assertEquals(3600000L, UpdateRate.HOURLY.nextDelay(1000, 1000))
        assertEquals(10800000L, UpdateRate.THREE_HOURS.nextDelay(1000, 1000))
        assertEquals(0L, UpdateRate.HOURLY.nextDelay(1000, 3601000))
        assertEquals(0L, UpdateRate.HOURLY.nextDelay(1000, 900))
    }
}
