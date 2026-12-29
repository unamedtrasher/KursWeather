package ru.kurs.atmosfera.domain.model

import kotlin.math.abs

val Forecast.currentHour: String get() = localTime.take(13) + ":00"

fun Forecast.upcoming() = hours.filter { it.timestamp >= currentHour }.take(24)

fun Forecast.onDate(date: String) = hours.filter { it.timestamp.substringBefore('T') == date }

fun List<Hour>.preferred(timestamp: String?, current: String): Hour? =
    find { it.timestamp == timestamp } ?: find { it.timestamp == current } ?: minByOrNull { abs(it.hour - 12) }

fun daylightMinutes(sunrise: String?, sunset: String?): Int? {
    fun minutes(value: String?): Int? {
        val h = value?.substringBefore(':')?.toIntOrNull() ?: return null
        val m = value.substringAfter(':').toIntOrNull() ?: return null
        if (value.length != 5 || value[2] != ':' || h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }
    val start = minutes(sunrise) ?: return null
    val end = minutes(sunset) ?: return null
    return (end - start).takeIf { it > 0 }
}
