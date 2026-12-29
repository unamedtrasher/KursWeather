package ru.kurs.atmosfera.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.kurs.atmosfera.domain.model.PressureUnit
import ru.kurs.atmosfera.domain.model.TemperatureUnit
import ru.kurs.atmosfera.domain.model.UpdateRate
import ru.kurs.atmosfera.domain.model.WindUnit

interface WeatherPreferences {
    val choices: Flow<Choices>
    suspend fun setWind(value: WindUnit)
    suspend fun setPressure(value: PressureUnit)
    suspend fun setRate(value: UpdateRate)
    suspend fun select(cityId: String)
    suspend fun setUnit(unit: TemperatureUnit)
}
