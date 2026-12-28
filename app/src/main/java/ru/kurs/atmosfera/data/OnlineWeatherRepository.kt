package ru.kurs.atmosfera.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import ru.kurs.atmosfera.data.network.OpenMeteoApi
import ru.kurs.atmosfera.data.network.toForecast
import ru.kurs.atmosfera.domain.model.City
import ru.kurs.atmosfera.data.local.CityRow
import ru.kurs.atmosfera.data.local.ForecastRow
import ru.kurs.atmosfera.data.local.WeatherDao
import ru.kurs.atmosfera.domain.repository.Snapshot
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.kurs.atmosfera.domain.repository.WeatherRepository

class OnlineWeatherRepository(private val api: OpenMeteoApi, private val dao: WeatherDao) : WeatherRepository {
    private val defaults = listOf(
        City("izhevsk", "Ижевск", 56.85, 53.21),
        City("moscow", "Москва", 55.75, 37.62),
        City("sochi", "Сочи", 43.59, 39.72),
        City("kazan", "Казань", 55.79, 49.12)
    )
    private val data = MutableStateFlow(Snapshot())
    private val mutex = Mutex()
    override val snapshot = data.asStateFlow()

    override suspend fun refresh() = withContext(Dispatchers.IO) {
        mutex.withLock {
            val cities = dao.initialize(defaults.mapIndexed { i, city -> CityRow(city, i) }).map { it.city }
            if (data.value.forecasts.isEmpty()) {
                val rows = dao.forecasts()
                if (rows.isNotEmpty()) {
                    data.value = Snapshot(rows.map { it.forecast }, rows.minOf { it.savedAt })
                }
            }
            val response = api.forecast(
                cities.joinToString(",") { it.latitude.toString() },
                cities.joinToString(",") { it.longitude.toString() }
            )
            require(response.size == cities.size)
            val forecasts = response.zip(cities) { item, city -> item.toForecast(city) }
            val savedAt = System.currentTimeMillis()
            dao.save(forecasts.map { ForecastRow(it.cityId, it, savedAt) })
            data.value = Snapshot(forecasts, savedAt)
        }
    }
}
