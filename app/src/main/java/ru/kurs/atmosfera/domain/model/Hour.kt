package ru.kurs.atmosfera.domain.model

data class Hour(
    val hour: Int,
    val temperature: Int,
    val conditions: Conditions,
    val timestamp: String = "",
    val wind: Double? = null,
    val direction: Int? = null,
    val humidity: Int? = null,
    val dew: Int? = null,
    val pressure: Int? = null,
    val uv: Int? = null,
    val precipitation: Int? = null,
    val feels: Int? = null
)
