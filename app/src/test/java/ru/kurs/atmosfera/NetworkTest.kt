package ru.kurs.atmosfera

import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import ru.kurs.atmosfera.data.CityDirectory
import ru.kurs.atmosfera.data.OnlineWeatherRepository
import ru.kurs.atmosfera.data.network.*
import ru.kurs.atmosfera.domain.model.City
import ru.kurs.atmosfera.domain.model.Conditions

class NetworkTest {
    private val city = City("izhevsk", "Ижевск", 56.85, 53.21)
    private val response = Gson().fromJson(
        """
        {
          "current":{"time":"2026-12-28T23:45","weather_code":71,"temperature_2m":-10.6,
            "apparent_temperature":-14.2,"relative_humidity_2m":84,"wind_speed_10m":1.5,"surface_pressure":1000},
          "hourly":{"time":["2026-12-28T22:00","2026-12-28T23:00","2026-12-29T00:00","2026-12-29T01:00"],
            "temperature_2m":[-9,-10,-12,null],"weather_code":[3,71,2,null],"uv_index":[1,0,0,null]},
          "daily":{"time":["2026-12-28","2026-12-29"],"temperature_2m_min":[-14,null],
            "temperature_2m_max":[-7,null],"weather_code":[71,null],"sunrise":["2026-12-28T08:30"]}
        }
        """.trimIndent(), WeatherResponse::class.java
    )

    @Test
    fun mapsLocalMidnightAndMissingValues() {
        val forecast = response.toForecast(city)
        assertEquals(listOf(23, 0), forecast.hours.map { it.hour })
        assertEquals(-11, forecast.hours.first().temperature)
        assertNull(forecast.days.last().minimum)
        assertEquals(Conditions.SNOW, forecast.conditions)
        assertEquals("08:30", forecast.sunrise)
        assertEquals("—", forecast.sunset)
        assertEquals(750, forecast.pressure)
    }

    @Test
    fun malformedUpdateKeepsPreviousForecast() = runBlocking {
        var result = List(4) { response }
        val repo = OnlineWeatherRepository(object : OpenMeteoApi {
            override suspend fun forecast(latitude: String, longitude: String) = result
        })
        repo.refresh()
        repo.select("sochi")
        result = emptyList()
        assertTrue(runCatching { repo.refresh() }.isFailure)
        assertEquals(4, repo.forecasts.value.size)
        assertEquals("sochi", repo.selectedId.value)
    }

    @Test
    fun cityLookupRequiresKeyAndValidCoordinates() = runBlocking {
        var requests = 0
        val directory = CityDirectory(object : CityApi {
            override suspend fun find(name: String, key: String): List<CityResponse> {
                requests++
                assertEquals("Izhevsk", name)
                assertEquals("test", key)
                val match = CityResponse(name, 56.85, 53.21, "RU")
                return listOf(match, match, match.copy(latitude = 155.0))
            }
        })
        assertTrue(runCatching { directory.find("Izhevsk", "") }.isFailure)
        assertTrue(directory.find(" ", "test").isEmpty())
        assertEquals(0, requests)
        val match = directory.find(" Izhevsk ", "test").single()
        assertEquals(56.85, match.latitude, 0.0001)
        assertEquals(1, requests)
    }

    @Test
    fun distinguishesWeatherGroups() {
        assertEquals(Conditions.FOG, 45.conditions())
        assertEquals(Conditions.STORM, 95.conditions())
        assertEquals(Conditions.UNKNOWN, 100.conditions())
        assertEquals(Conditions.RAIN, 63.conditions())
    }
}
