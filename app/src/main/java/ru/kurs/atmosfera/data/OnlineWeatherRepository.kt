package ru.kurs.atmosfera.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import ru.kurs.atmosfera.data.network.OpenMeteoApi
import ru.kurs.atmosfera.data.network.toForecast
import ru.kurs.atmosfera.domain.model.City
import ru.kurs.atmosfera.domain.model.starterCities
import ru.kurs.atmosfera.domain.model.samePlace
import ru.kurs.atmosfera.data.local.CityRow
import ru.kurs.atmosfera.data.local.ForecastRow
import ru.kurs.atmosfera.data.local.WeatherDao
import ru.kurs.atmosfera.domain.repository.Snapshot
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.kurs.atmosfera.domain.repository.WeatherRepository

class OnlineWeatherRepository(private val api: OpenMeteoApi, private val dao: WeatherDao) : WeatherRepository {
    private val data = MutableStateFlow(Snapshot())
    private val mutex = Mutex()
    override val snapshot = data.asStateFlow()

    private suspend fun readCache() {
        if (data.value.forecasts.isEmpty()) {
            val rows = dao.forecasts()
            if (rows.isNotEmpty()) {
                data.value = Snapshot(rows.map { it.forecast }, rows.minOf { it.savedAt })
            }
        }
    }

    override suspend fun restore() = withContext(Dispatchers.IO) {
        mutex.withLock { readCache() }
    }

    override suspend fun refresh() = withContext(Dispatchers.IO) {
        mutex.withLock {
            val cities = dao.initialize(starterCities.mapIndexed { i, city -> CityRow(city, i) }).map { it.city }
            readCache()
            update(cities, null)
        }
    }

    override suspend fun add(city: City): Boolean = withContext(Dispatchers.IO) {
        mutex.withLock {
            val rows = dao.cities()
            if (rows.any { it.city.samePlace(city) }) return@withLock false
            val next = CityRow(city, (rows.maxOfOrNull { it.position } ?: -1) + 1)
            update(rows.map { it.city } + city, next)
            true
        }
    }

    override suspend fun remove(cityId: String): Boolean = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (dao.remove(cityId) == 0) return@withLock false
            data.value = data.value.copy(forecasts = data.value.forecasts.filterNot { it.cityId == cityId })
            true
        }
    }

    private suspend fun update(cities: List<City>, addition: CityRow?) {
        val response = api.forecast(
            cities.joinToString(",") { it.latitude.toString() },
            cities.joinToString(",") { it.longitude.toString() }
        )
        require(response.size == cities.size)
        val forecasts = response.zip(cities) { item, city -> item.toForecast(city) }
        val savedAt = System.currentTimeMillis()
        val rows = forecasts.map { ForecastRow(it.cityId, it, savedAt) }
        if (addition == null) dao.save(rows) else dao.addWithForecast(addition, rows)
        data.value = Snapshot(forecasts, savedAt)
    }
}
