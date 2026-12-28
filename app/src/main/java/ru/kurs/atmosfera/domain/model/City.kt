package ru.kurs.atmosfera.domain.model

data class City(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String = "RU"
)
