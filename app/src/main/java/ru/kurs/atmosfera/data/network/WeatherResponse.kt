package ru.kurs.atmosfera.data.network

data class WeatherResponse(val current: Current?, val hourly: Hourly?, val daily: Daily?)
