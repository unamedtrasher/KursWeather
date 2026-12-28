package ru.kurs.atmosfera.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import ru.kurs.atmosfera.data.network.OpenMeteoApi
import ru.kurs.atmosfera.data.network.toForecast
import ru.kurs.atmosfera.domain.model.City
import ru.kurs.atmosfera.domain.model.Forecast
import ru.kurs.atmosfera.domain.repository.WeatherRepository

class OnlineWeatherRepository(private val api: OpenMeteoApi) : WeatherRepository {
    private val cities = listOf(
        City("izhevsk", "Ижевск", 56.85, 53.21),
        City("moscow", "Москва", 55.75, 37.62),
        City("sochi", "Сочи", 43.59, 39.72),
        City("kazan", "Казань", 55.79, 49.12)
    )
    private val selection = MutableStateFlow(cities.first().id)
    private val data = MutableStateFlow<List<Forecast>>(emptyList())
    override val forecasts = data.asStateFlow()
    override val selectedId = selection.asStateFlow()

    override fun select(cityId: String) {
        if (data.value.any { it.cityId == cityId }) selection.value = cityId
    }

    override suspend fun refresh() = withContext(Dispatchers.IO) {
        val response = api.forecast(
            cities.joinToString(",") { it.latitude.toString() },
            cities.joinToString(",") { it.longitude.toString() }
        )
        require(response.size == cities.size)
        data.value = response.zip(cities) { item, city -> item.toForecast(city) }
    }
}
