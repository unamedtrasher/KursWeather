package ru.kurs.atmosfera.data.network

data class Hourly(
    val time: List<String>?,
    val temperature_2m: List<Double?>?,
    val weather_code: List<Int?>?,
    val uv_index: List<Double?>?,
    val relative_humidity_2m: List<Double?>? = null,
    val wind_speed_10m: List<Double?>? = null,
    val wind_direction_10m: List<Double?>? = null,
    val dew_point_2m: List<Double?>? = null,
    val surface_pressure: List<Double?>? = null,
    val precipitation_probability: List<Double?>? = null,
    val apparent_temperature: List<Double?>? = null
)
