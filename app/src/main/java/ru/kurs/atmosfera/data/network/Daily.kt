package ru.kurs.atmosfera.data.network

data class Daily(
    val time: List<String>?,
    val temperature_2m_min: List<Double?>?,
    val temperature_2m_max: List<Double?>?,
    val weather_code: List<Int?>?,
    val sunrise: List<String?>?,
    val sunset: List<String?>?
)
