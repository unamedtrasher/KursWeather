package ru.kurs.atmosfera.domain.model

import kotlin.math.roundToInt

enum class TemperatureUnit {
    CELSIUS, FAHRENHEIT;

    fun convert(celsius: Int): Int = when (this) {
        CELSIUS -> celsius
        FAHRENHEIT -> (celsius * 1.8 + 32).roundToInt()
    }
}
