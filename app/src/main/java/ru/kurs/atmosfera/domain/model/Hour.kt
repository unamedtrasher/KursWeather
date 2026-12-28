package ru.kurs.atmosfera.domain.model

data class Hour(val hour: Int, val temperature: Int, val conditions: Conditions, val timestamp: String = "")
