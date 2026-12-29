package ru.kurs.atmosfera.ui

import ru.kurs.atmosfera.domain.model.Forecast
import ru.kurs.atmosfera.domain.model.TemperatureUnit
import ru.kurs.atmosfera.domain.model.WindUnit
import ru.kurs.atmosfera.domain.model.PressureUnit
import ru.kurs.atmosfera.domain.model.UpdateRate

enum class Sync { LOADING, READY, FAILED, CACHED }

data class WeatherState(
    val cities: List<Forecast>,
    val selectedId: String,
    val unit: TemperatureUnit,
    val sync: Sync = Sync.READY,
    val savedAt: Long = 0,
    val wind: WindUnit = WindUnit.MS,
    val pressure: PressureUnit = PressureUnit.MMHG,
    val rate: UpdateRate = UpdateRate.HOURLY
) {
    val current = cities.firstOrNull { it.cityId == selectedId } ?: cities.firstOrNull()
}
