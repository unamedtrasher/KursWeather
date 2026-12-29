package ru.kurs.atmosfera

import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import ru.kurs.atmosfera.data.local.ForecastConverter
import ru.kurs.atmosfera.data.CityDirectory
import ru.kurs.atmosfera.data.OnlineWeatherRepository
import ru.kurs.atmosfera.data.network.*
import ru.kurs.atmosfera.domain.model.upcoming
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
        assertEquals(listOf(23, 0), forecast.upcoming().map { it.hour })
        assertEquals(-11, forecast.upcoming().first().temperature)
        assertNull(forecast.days.last().minimum)
        assertEquals(Conditions.SNOW, forecast.conditions)
        assertEquals("08:30", forecast.sunrise)
        assertEquals("—", forecast.sunset)
        assertEquals(750, forecast.pressure)
    }

    @Test
    fun extendedMetricsFollowSelectedHour() {
        val forecast = response.copy(hourly = response.hourly!!.copy(
            wind_speed_10m = listOf(null, null, 2.8),
            relative_humidity_2m = listOf(null, null, 76.0),
            surface_pressure = listOf(null, null, 1002.0),
            dew_point_2m = listOf(null, null, -15.1),
            precipitation_probability = listOf(null, null, 55.0)
        )).toForecast(city)
        val midnight = forecast.hours.last()
        assertEquals(2.8, midnight.wind)
        assertEquals(76, midnight.humidity)
        assertEquals(752, midnight.pressure)
        assertEquals(-15, midnight.dew)
        assertEquals(55, midnight.precipitation)
        assertEquals("08:30", forecast.days.first().sunrise)
        assertNull(forecast.days.last().sunset)
    }

    @Test
    fun malformedUpdateKeepsPreviousForecast() = runBlocking {
        var result = List(4) { response }
        val dao = TestDao()
        val api = object : OpenMeteoApi {
            override suspend fun forecast(latitude: String, longitude: String) = result
        }
        val repo = OnlineWeatherRepository(api, dao)
        repo.refresh()
        val stored = repo.snapshot.value
        assertEquals(4, stored.forecasts.size)
        assertTrue(stored.savedAt > 0)
        result = listOf(response, response, response.copy(current = null), response)
        assertTrue(runCatching { repo.refresh() }.isFailure)
        assertEquals(stored, repo.snapshot.value)
        assertEquals(stored.forecasts, dao.forecasts().map { it.forecast })
    }

    @Test
    fun offlineRestartRestoresBeforeRequest() = runBlocking {
        val dao = TestDao()
        val online = object : OpenMeteoApi {
            override suspend fun forecast(latitude: String, longitude: String) = List(4) { response }
        }
        val first = OnlineWeatherRepository(online, dao)
        first.refresh()
        lateinit var restarted: OnlineWeatherRepository
        restarted = OnlineWeatherRepository(object : OpenMeteoApi {
            override suspend fun forecast(latitude: String, longitude: String): List<WeatherResponse> {
                assertEquals(first.snapshot.value, restarted.snapshot.value)
                throw java.io.IOException()
            }
        }, dao)
        assertTrue(runCatching { restarted.refresh() }.exceptionOrNull() is java.io.IOException)
        assertEquals(first.snapshot.value, restarted.snapshot.value)
    }

    @Test
    fun emptyCacheWithoutNetworkDoesNotInventValues() = runBlocking {
        val repo = OnlineWeatherRepository(object : OpenMeteoApi {
            override suspend fun forecast(latitude: String, longitude: String) = emptyList<WeatherResponse>()
        }, TestDao())
        assertTrue(runCatching { repo.refresh() }.isFailure)
        assertTrue(repo.snapshot.value.forecasts.isEmpty())
    }

    @Test
    fun serializedForecastPreservesNullableDaysAndHours() {
        val converter = ForecastConverter()
        val forecast = response.toForecast(city)
        assertEquals(forecast, converter.decode(converter.encode(forecast)))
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
    private fun repository(dao: TestDao) = OnlineWeatherRepository(object : OpenMeteoApi {
        override suspend fun forecast(latitude: String, longitude: String) =
            List(latitude.split(',').size) { response }
    }, dao)

    @Test
    fun cityListPersistsAndLastCityCannotBeDeleted() = runBlocking {
        val dao = TestDao()
        val repo = repository(dao)
        repo.refresh()
        for (id in listOf("izhevsk", "sochi", "kazan")) assertTrue(repo.remove(id))
        assertFalse(repo.remove("moscow"))
        assertEquals("moscow", dao.forecasts().single().cityId)
        val reopened = repository(dao)
        reopened.refresh()
        assertEquals("moscow", reopened.snapshot.value.forecasts.single().cityId)
        assertTrue(reopened.add(city))
        assertFalse(reopened.add(city))
        assertEquals(listOf("moscow", "izhevsk"), dao.cities().map { it.city.id })
        assertEquals(2, dao.forecasts().size)
    }

    @Test
    fun failedAdditionKeepsBothTablesUnchanged() = runBlocking {
        val dao = TestDao()
        repository(dao).refresh()
        val before = dao.forecasts()
        val broken = OnlineWeatherRepository(object : OpenMeteoApi {
            override suspend fun forecast(latitude: String, longitude: String) = emptyList<WeatherResponse>()
        }, dao)
        assertTrue(runCatching { broken.add(City("new", "Berlin", 52.52, 13.41, "DE")) }.isFailure)
        assertEquals(4, dao.cities().size)
        assertEquals(before, dao.forecasts())
    }

    @Test
    fun apiCityCanBeAddedAndRestored() = runBlocking {
        val dao = TestDao()
        val repo = repository(dao)
        repo.refresh()
        val directory = CityDirectory(object : CityApi {
            override suspend fun find(name: String, key: String) =
                listOf(CityResponse(name, 52.52, 13.41, "DE"))
        })
        val result = directory.find("Berlin", "test").single()
        assertTrue(repo.add(result))
        assertFalse(repo.add(result))
        val next = repository(dao)
        next.refresh()
        assertEquals("Berlin", next.snapshot.value.forecasts.last().city)
        assertEquals("DE", dao.cities().last().city.country)
    }

    @Test
    fun singleAndMultipleWeatherResponsesHaveSameShape() {
        val type = com.google.gson.reflect.TypeToken.getParameterized(List::class.java, WeatherResponse::class.java).type
        val body = Gson().toJson(response)
        assertEquals(listOf(response), Services.gson.fromJson<List<WeatherResponse>>(body, type))
        assertEquals(listOf(response, response), Services.gson.fromJson<List<WeatherResponse>>("[$body,$body]", type))
    }

    @Test
    fun starterLookupUsesRussianOrLatinNames() {
        assertEquals("sochi", ru.kurs.atmosfera.domain.model.starterMatches(" сочИ ").single().id)
        assertEquals("sochi", ru.kurs.atmosfera.domain.model.starterMatches("Sochi").single().id)
        assertTrue(ru.kurs.atmosfera.domain.model.starterMatches("   ").isEmpty())
    }

    @Test
    fun invalidFutureDateCannotReplaceSavedWeather() = runBlocking {
        val dao = TestDao()
        val repo = repository(dao)
        repo.refresh()
        val saved = dao.forecasts()
        val invalid = response.copy(daily = response.daily!!.copy(time = listOf("2026-12-28", "2026-02-30")))
        val broken = OnlineWeatherRepository(object : OpenMeteoApi {
            override suspend fun forecast(latitude: String, longitude: String) = List(4) { invalid }
        }, dao)
        assertTrue(runCatching { broken.refresh() }.isFailure)
        assertEquals(saved, dao.forecasts())
    }

    @Test
    fun invalidTimesAreRejected() {
        val invalid = response.copy(current = response.current!!.copy(time = "2026-12-28T23:90"))
        assertTrue(runCatching { invalid.toForecast(city) }.isFailure)
        val hours = response.hourly!!.copy(time = listOf("2026-12-28T23:00", "2026-12-29T25:00"))
        assertTrue(runCatching { response.copy(hourly = hours).toForecast(city) }.isFailure)
    }

    @Test
    fun malformedSunTimesDoNotProduceDaylight() {
        assertNull(ru.kurs.atmosfera.domain.model.daylightMinutes("08", "19:32"))
        assertNull(ru.kurs.atmosfera.domain.model.daylightMinutes("08:60", "19:32"))
        assertNull(ru.kurs.atmosfera.domain.model.daylightMinutes("06:30", "25:00"))
    }
}
