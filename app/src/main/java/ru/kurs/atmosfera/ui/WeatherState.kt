package ru.kurs.atmosfera.ui

import ru.kurs.atmosfera.domain.model.Forecast
import ru.kurs.atmosfera.domain.model.TemperatureUnit

data class WeatherState(
    val cities: List<Forecast>,
    val selectedId: String,
    val unit: TemperatureUnit
) {
    val current = cities.firstOrNull { it.cityId == selectedId } ?: cities.firstOrNull()
}
