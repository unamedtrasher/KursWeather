package ru.kurs.atmosfera.domain.model

data class Day(val date: String, val minimum: Int?, val maximum: Int?, val conditions: Conditions?)
