package ru.kurs.atmosfera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.kurs.atmosfera.data.DemoWeatherRepository
import ru.kurs.atmosfera.domain.model.TemperatureUnit
import ru.kurs.atmosfera.ui.WeatherState

class WeatherTest {
    private val repo = DemoWeatherRepository()
    private val celsius = TemperatureUnit.CELSIUS

    @Test
    fun startsWithIzhevsk() {
        assertEquals("izhevsk", repo.selectedId.value)
    }

    @Test
    fun selectionSurvivesInvalidIdAndReordering() {
        repo.select("sochi")
        repo.select("unknown")
        val state = WeatherState(repo.forecasts.value.reversed(), repo.selectedId.value, celsius)
        assertEquals("sochi", state.current?.cityId)
    }

    @Test
    fun emptyForecastIsSafe() {
        assertNull(WeatherState(emptyList(), "", celsius).current)
    }

    @Test
    fun convertsPositiveAndNegativeTemperatures() {
        assertEquals(-10, celsius.convert(-10))
        assertEquals(-40, TemperatureUnit.FAHRENHEIT.convert(-40))
        assertEquals(32, TemperatureUnit.FAHRENHEIT.convert(0))
        assertEquals(73, TemperatureUnit.FAHRENHEIT.convert(23))
    }

    @Test
    fun forecastsHaveConsistentHoursAndUniqueCities() {
        val cities = repo.forecasts.value
        assertEquals(4, cities.map { it.cityId }.distinct().size)
        cities.forEach { city ->
            assertEquals(city.temperature, city.hours.first().temperature)
            assertEquals((14..19).toList(), city.hours.map { it.hour })
            assertTrue(city.hours.all { it.temperature in city.minimum..city.maximum })
        }
    }
}
