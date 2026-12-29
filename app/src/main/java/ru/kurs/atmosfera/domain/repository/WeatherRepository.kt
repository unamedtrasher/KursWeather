package ru.kurs.atmosfera.domain.repository

import kotlinx.coroutines.flow.StateFlow
import ru.kurs.atmosfera.domain.model.City

interface WeatherRepository {
    val snapshot: StateFlow<Snapshot>
    suspend fun restore()
    suspend fun refresh()
    suspend fun add(city: City): Boolean
    suspend fun remove(cityId: String): Boolean
}
