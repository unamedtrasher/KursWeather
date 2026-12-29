package ru.kurs.atmosfera.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import ru.kurs.atmosfera.domain.model.Forecast

class ForecastConverter {
    private val gson = Gson()

    @TypeConverter
    fun encode(value: Forecast): String = gson.toJson(value)

    @TypeConverter
    fun decode(value: String): Forecast = gson.fromJson(value, Forecast::class.java)
}
