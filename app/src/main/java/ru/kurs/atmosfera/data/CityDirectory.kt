package ru.kurs.atmosfera.data

import ru.kurs.atmosfera.data.network.CityApi
import ru.kurs.atmosfera.domain.model.City

class CityDirectory(private val api: CityApi) {
    suspend fun find(name: String, key: String): List<City> {
        if (name.isBlank()) return emptyList()
        require(key.isNotBlank()) { "Для поиска нужен ключ API Ninjas" }
        return api.find(name.trim(), key.trim()).mapNotNull { result ->
            val title = result.name?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            val lat = result.latitude?.takeIf { it in -90.0..90.0 } ?: return@mapNotNull null
            val lon = result.longitude?.takeIf { it in -180.0..180.0 } ?: return@mapNotNull null
            City("$lat,$lon", title, lat, lon, result.country.orEmpty())
        }.distinctBy { it.id }
    }
}
