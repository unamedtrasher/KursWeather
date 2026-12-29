package ru.kurs.atmosfera.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import ru.kurs.atmosfera.domain.model.Forecast

@Entity(
    tableName = "forecasts",
    foreignKeys = [ForeignKey(
        entity = CityRow::class, parentColumns = ["id"], childColumns = ["cityId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class ForecastRow(@PrimaryKey val cityId: String, val forecast: Forecast, val savedAt: Long)
