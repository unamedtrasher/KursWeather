package ru.kurs.atmosfera.domain.repository

import kotlinx.coroutines.flow.StateFlow
import ru.kurs.atmosfera.domain.model.Forecast

interface WeatherRepository {
    val forecasts: StateFlow<List<Forecast>>
    val selectedId: StateFlow<String>
    suspend fun refresh()
    fun select(cityId: String)
}
