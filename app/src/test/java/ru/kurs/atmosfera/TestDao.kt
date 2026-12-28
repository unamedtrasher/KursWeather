package ru.kurs.atmosfera

import ru.kurs.atmosfera.data.local.CityRow
import ru.kurs.atmosfera.data.local.ForecastRow
import ru.kurs.atmosfera.data.local.WeatherDao

class TestDao : WeatherDao() {
    private var places = emptyList<CityRow>()
    private var cache = emptyList<ForecastRow>()

    override suspend fun cities() = places

    override suspend fun insertCities(rows: List<CityRow>) {
        places = rows
    }

    override suspend fun forecasts() = cache

    override suspend fun save(rows: List<ForecastRow>) {
        cache = rows
    }
}
