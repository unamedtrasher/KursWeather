package ru.kurs.atmosfera.domain.repository

import ru.kurs.atmosfera.domain.model.Forecast

data class Snapshot(val forecasts: List<Forecast> = emptyList(), val savedAt: Long = 0)
