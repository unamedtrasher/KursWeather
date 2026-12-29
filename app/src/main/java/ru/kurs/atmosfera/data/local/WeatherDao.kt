package ru.kurs.atmosfera.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class WeatherDao {
    @Query("SELECT * FROM cities ORDER BY position")
    abstract suspend fun cities(): List<CityRow>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertCities(rows: List<CityRow>)

    @Transaction
    open suspend fun initialize(defaults: List<CityRow>): List<CityRow> {
        val existing = cities()
        if (existing.isNotEmpty()) return existing
        insertCities(defaults)
        return cities()
    }

    @Query("DELETE FROM cities WHERE id = :id AND (SELECT COUNT(*) FROM cities) > 1")
    abstract suspend fun remove(id: String): Int

    @Transaction
    open suspend fun addWithForecast(row: CityRow, forecasts: List<ForecastRow>) {
        insertCities(listOf(row))
        save(forecasts)
    }

    @Query("SELECT forecasts.* FROM forecasts JOIN cities ON cityId = id ORDER BY position")
    abstract suspend fun forecasts(): List<ForecastRow>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun save(rows: List<ForecastRow>)
}
