package ru.kurs.atmosfera.domain.repository

import ru.kurs.atmosfera.domain.model.PressureUnit
import ru.kurs.atmosfera.domain.model.TemperatureUnit
import ru.kurs.atmosfera.domain.model.UpdateRate
import ru.kurs.atmosfera.domain.model.WindUnit

data class Choices(
    val cityId: String = "izhevsk",
    val unit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val wind: WindUnit = WindUnit.MS,
    val pressure: PressureUnit = PressureUnit.MMHG,
    val rate: UpdateRate = UpdateRate.HOURLY
)
