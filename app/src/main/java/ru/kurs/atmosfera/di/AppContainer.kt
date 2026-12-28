package ru.kurs.atmosfera.di

import ru.kurs.atmosfera.data.DemoWeatherRepository
import ru.kurs.atmosfera.domain.repository.WeatherRepository

class AppContainer {
    val weather: WeatherRepository by lazy { DemoWeatherRepository() }
}
