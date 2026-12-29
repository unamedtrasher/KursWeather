package ru.kurs.atmosfera.ui

import ru.kurs.atmosfera.domain.model.City

data class CitySearch(
    val results: List<City> = emptyList(),
    val message: Int? = null,
    val busy: Boolean = false
)
