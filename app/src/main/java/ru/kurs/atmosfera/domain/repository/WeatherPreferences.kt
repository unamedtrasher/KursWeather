package ru.kurs.atmosfera.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.kurs.atmosfera.domain.model.TemperatureUnit
import ru.kurs.atmosfera.domain.model.WindUnit
import ru.kurs.atmosfera.domain.model.PressureUnit
import ru.kurs.atmosfera.domain.model.UpdateRate

data class Choices(
    val cityId: String = "izhevsk",
    val unit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val wind: WindUnit = WindUnit.MS,
    val pressure: PressureUnit = PressureUnit.MMHG,
    val rate: UpdateRate = UpdateRate.HOURLY
)

interface WeatherPreferences {
    val choices: Flow<Choices>
    suspend fun setWind(value: WindUnit)
    suspend fun setPressure(value: PressureUnit)
    suspend fun setRate(value: UpdateRate)
    suspend fun select(cityId: String)
    suspend fun setUnit(unit: TemperatureUnit)
}
