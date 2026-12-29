package ru.kurs.atmosfera.domain.model

enum class WindUnit(val factor: Double) {
    MS(1.0), KMH(3.6), MPH(2.236936);
    fun convert(speed: Double) = speed * factor
}
