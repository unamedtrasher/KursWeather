package ru.kurs.atmosfera.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.kurs.atmosfera.domain.model.TemperatureUnit

data class Choices(val cityId: String = "izhevsk", val unit: TemperatureUnit = TemperatureUnit.CELSIUS)

interface WeatherPreferences {
    val choices: Flow<Choices>
    suspend fun select(cityId: String)
    suspend fun setUnit(unit: TemperatureUnit)
}
