package ru.kurs.atmosfera

import org.junit.Assert.*
import org.junit.Test
import ru.kurs.atmosfera.data.DemoWeatherRepository
import ru.kurs.atmosfera.domain.model.*

class TimelineTest {
    private val weather = DemoWeatherRepository().forecasts.value.first().copy(
        localTime = "2026-12-31T23:45",
        hours = listOf("2026-12-31", "2027-01-01").flatMap { day ->
            (0..23).map { Hour(it, it - 10, Conditions.CLOUDY, day + "T" + it.toString().padStart(2, '0') + ":00") }
        }
    )

    @Test
    fun upcomingStartsAtLocalHourAcrossNewYear() {
        val hours = weather.upcoming()
        assertEquals(24, hours.size)
        assertEquals("2026-12-31T23:00", hours.first().timestamp)
        assertEquals("2027-01-01T22:00", hours.last().timestamp)
    }

    @Test
    fun chartUsesFullDayIncludingEarlierHours() {
        val today = weather.onDate("2026-12-31")
        assertEquals(24, today.size)
        assertEquals(0, today.first().hour)
        assertEquals(23, today.preferred(null, weather.currentHour)?.hour)
    }

    @Test
    fun explicitHourTakesPriorityAndFutureDayDefaultsToNoon() {
        val tomorrow = weather.onDate("2027-01-01")
        assertEquals(12, tomorrow.preferred(null, weather.currentHour)?.hour)
        assertEquals(17, tomorrow.preferred("2027-01-01T17:00", weather.currentHour)?.hour)
    }

    @Test
    fun handlesMissingHours() {
        assertNull(weather.onDate("2027-01-02").preferred(null, weather.currentHour))
        val partial = weather.onDate("2027-01-01").take(5)
        assertEquals(4, partial.preferred(null, weather.currentHour)?.hour)
    }

    @Test
    fun daylightHandlesMissingSunriseAndSunset() {
        assertEquals(589, daylightMinutes("08:14", "18:03"))
        assertNull(daylightMinutes("—", "18:00"))
        assertNull(daylightMinutes("08:00", null))
    }
}
