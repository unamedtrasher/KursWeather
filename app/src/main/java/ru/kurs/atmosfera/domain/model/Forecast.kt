package ru.kurs.atmosfera.domain.model

data class Forecast(
    val cityId: String,
    val city: String,
    val temperature: Int,
    val feelsLike: Int,
    val conditions: Conditions,
    val minimum: Int,
    val maximum: Int,
    val wind: Double,
    val humidity: Int,
    val pressure: Int,
    val uv: Int?,
    val sunrise: String,
    val sunset: String,
    val hours: List<Hour>,
    val localTime: String = "",
    val days: List<Day> = emptyList()
)
