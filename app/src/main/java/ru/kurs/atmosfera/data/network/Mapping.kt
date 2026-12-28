package ru.kurs.atmosfera.data.network

import ru.kurs.atmosfera.domain.model.City
import ru.kurs.atmosfera.domain.model.Conditions
import ru.kurs.atmosfera.domain.model.Day
import ru.kurs.atmosfera.domain.model.Forecast
import ru.kurs.atmosfera.domain.model.Hour
import kotlin.math.roundToInt

fun Int.conditions() = when (this) {
    0 -> Conditions.CLEAR
    1, 2 -> Conditions.PARTLY_CLOUDY
    3 -> Conditions.CLOUDY
    45, 48 -> Conditions.FOG
    in 51..67, in 80..82 -> Conditions.RAIN
    in 71..77, 85, 86 -> Conditions.SNOW
    95, 96, 99 -> Conditions.STORM
    else -> Conditions.UNKNOWN
}

fun WeatherResponse.toForecast(city: City): Forecast {
    val now = requireNotNull(current)
    val time = requireNotNull(now.time)
    val byHour = requireNotNull(hourly)
    val byDay = requireNotNull(daily)
    val days = requireNotNull(byDay.time).mapIndexed { i, date ->
        Day(date, byDay.temperature_2m_min?.getOrNull(i)?.roundToInt(),
            byDay.temperature_2m_max?.getOrNull(i)?.roundToInt(),
            byDay.weather_code?.getOrNull(i)?.conditions())
    }
    val today = days.indexOfFirst { it.date == time.substringBefore('T') }
    require(today >= 0)
    val times = requireNotNull(byHour.time)
    val start = times.indexOf(time.take(13) + ":00")
    require(start >= 0)
    val temp = requireNotNull(now.temperature_2m).roundToInt()
    val sky = requireNotNull(now.weather_code).conditions()
    val hours = (start until times.size).mapNotNull { i ->
        val stamp = times[i]
        val degrees = if (i == start) temp else byHour.temperature_2m?.getOrNull(i)?.roundToInt()
        val weather = if (i == start) sky else byHour.weather_code?.getOrNull(i)?.conditions()
        if (degrees == null || weather == null) null
        else Hour(stamp.substring(11, 13).toInt(), degrees, weather, stamp)
    }
    return Forecast(
        city.id, city.name, temp, requireNotNull(now.apparent_temperature).roundToInt(), sky,
        requireNotNull(days[today].minimum), requireNotNull(days[today].maximum),
        requireNotNull(now.wind_speed_10m), requireNotNull(now.relative_humidity_2m),
        (requireNotNull(now.surface_pressure) * 0.75006168).roundToInt(),
        byHour.uv_index?.getOrNull(start)?.roundToInt(),
        byDay.sunrise?.getOrNull(today)?.substringAfter('T') ?: "—",
        byDay.sunset?.getOrNull(today)?.substringAfter('T') ?: "—",
        hours, time, days
    )
}
