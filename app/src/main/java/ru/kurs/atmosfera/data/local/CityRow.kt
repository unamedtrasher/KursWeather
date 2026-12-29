package ru.kurs.atmosfera.data.local

import androidx.room.Embedded
import androidx.room.Entity
import ru.kurs.atmosfera.domain.model.City

@Entity(tableName = "cities", primaryKeys = ["id"])
data class CityRow(@Embedded val city: City, val position: Int)
