package ru.kurs.atmosfera.di

import ru.kurs.atmosfera.data.OnlineWeatherRepository
import ru.kurs.atmosfera.data.CityDirectory
import ru.kurs.atmosfera.data.network.Services
import ru.kurs.atmosfera.domain.repository.WeatherRepository

class AppContainer {
    val weather: WeatherRepository by lazy { OnlineWeatherRepository(Services.weather) }
    val cities by lazy { CityDirectory(Services.cities) }
}
