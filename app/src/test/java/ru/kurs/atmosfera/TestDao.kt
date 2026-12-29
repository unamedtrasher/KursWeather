package ru.kurs.atmosfera

import ru.kurs.atmosfera.data.local.CityRow
import ru.kurs.atmosfera.data.local.ForecastRow
import ru.kurs.atmosfera.data.local.WeatherDao

class TestDao : WeatherDao() {
    private var places = emptyList<CityRow>()
    private var cache = emptyList<ForecastRow>()

    override suspend fun cities() = places

    override suspend fun insertCities(rows: List<CityRow>) {
        places = places + rows
    }

    override suspend fun remove(id: String): Int {
        if (places.size <= 1 || places.none { it.city.id == id }) return 0
        places = places.filterNot { it.city.id == id }
        cache = cache.filterNot { it.cityId == id }
        return 1
    }

    override suspend fun forecasts() = cache

    override suspend fun save(rows: List<ForecastRow>) {
        cache = rows
    }
}
