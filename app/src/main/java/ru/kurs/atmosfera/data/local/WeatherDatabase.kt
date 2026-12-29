package ru.kurs.atmosfera.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import ru.kurs.atmosfera.domain.model.City
import ru.kurs.atmosfera.domain.model.Forecast

@Entity(tableName = "cities", primaryKeys = ["id"])
data class CityRow(@Embedded val city: City, val position: Int)

@Entity(
    tableName = "forecasts",
    foreignKeys = [ForeignKey(
        entity = CityRow::class, parentColumns = ["id"], childColumns = ["cityId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class ForecastRow(@PrimaryKey val cityId: String, val forecast: Forecast, val savedAt: Long)

class ForecastConverter {
    private val gson = Gson()

    @TypeConverter
    fun encode(value: Forecast): String = gson.toJson(value)

    @TypeConverter
    fun decode(value: String): Forecast = gson.fromJson(value, Forecast::class.java)
}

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

@Database(entities = [CityRow::class, ForecastRow::class], version = 1, exportSchema = true)
@TypeConverters(ForecastConverter::class)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao
}
