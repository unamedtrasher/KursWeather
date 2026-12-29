package ru.kurs.atmosfera.data.network

data class Current(
    val time: String?,
    val temperature_2m: Double?,
    val apparent_temperature: Double?,
    val weather_code: Int?,
    val wind_speed_10m: Double?,
    val relative_humidity_2m: Int?,
    val surface_pressure: Double?
)
