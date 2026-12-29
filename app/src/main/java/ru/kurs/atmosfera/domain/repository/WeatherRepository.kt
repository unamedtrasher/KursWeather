package ru.kurs.atmosfera.domain.repository

import kotlinx.coroutines.flow.StateFlow
import ru.kurs.atmosfera.domain.model.City
import ru.kurs.atmosfera.domain.model.Forecast

data class Snapshot(val forecasts: List<Forecast> = emptyList(), val savedAt: Long = 0)

interface WeatherRepository {
    val snapshot: StateFlow<Snapshot>
    suspend fun restore()
    suspend fun refresh()
    suspend fun add(city: City): Boolean
    suspend fun remove(cityId: String): Boolean
}
