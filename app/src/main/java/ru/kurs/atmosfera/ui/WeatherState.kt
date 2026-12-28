package ru.kurs.atmosfera.ui

import ru.kurs.atmosfera.domain.model.Forecast
import ru.kurs.atmosfera.domain.model.TemperatureUnit

enum class Sync { LOADING, READY, FAILED }

data class WeatherState(
    val cities: List<Forecast>,
    val selectedId: String,
    val unit: TemperatureUnit,
    val sync: Sync = Sync.READY,
    val savedAt: Long = 0
) {
    val current = cities.firstOrNull { it.cityId == selectedId } ?: cities.firstOrNull()
}
