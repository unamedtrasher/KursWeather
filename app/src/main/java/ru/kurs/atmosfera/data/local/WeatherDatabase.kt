package ru.kurs.atmosfera.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [CityRow::class, ForecastRow::class], version = 1, exportSchema = true)
@TypeConverters(ForecastConverter::class)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao
}
