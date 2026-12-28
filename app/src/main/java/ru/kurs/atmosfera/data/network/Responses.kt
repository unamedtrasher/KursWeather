package ru.kurs.atmosfera.data.network

data class CityResponse(val name: String?, val latitude: Double?, val longitude: Double?, val country: String?)

data class WeatherResponse(val current: Current?, val hourly: Hourly?, val daily: Daily?)

data class Current(
    val time: String?,
    val temperature_2m: Double?,
    val apparent_temperature: Double?,
    val weather_code: Int?,
    val wind_speed_10m: Double?,
    val relative_humidity_2m: Int?,
    val surface_pressure: Double?
)

data class Hourly(
    val time: List<String>?,
    val temperature_2m: List<Double?>?,
    val weather_code: List<Int?>?,
    val uv_index: List<Double?>?
)

data class Daily(
    val time: List<String>?,
    val temperature_2m_min: List<Double?>?,
    val temperature_2m_max: List<Double?>?,
    val weather_code: List<Int?>?,
    val sunrise: List<String?>?,
    val sunset: List<String?>?
)
