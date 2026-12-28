package ru.kurs.atmosfera.di

import android.content.Context
import androidx.room.Room
import ru.kurs.atmosfera.data.CityDirectory
import ru.kurs.atmosfera.data.OnlineWeatherRepository
import ru.kurs.atmosfera.data.local.LocalPreferences
import ru.kurs.atmosfera.data.local.WeatherDatabase
import ru.kurs.atmosfera.data.local.weatherSettings
import ru.kurs.atmosfera.data.network.Services
import ru.kurs.atmosfera.domain.repository.WeatherRepository

class AppContainer(context: Context) {
    private val database by lazy {
        Room.databaseBuilder(context, WeatherDatabase::class.java, "weather.db").build()
    }
    val preferences by lazy { LocalPreferences(context.weatherSettings) }
    val weather: WeatherRepository by lazy { OnlineWeatherRepository(Services.weather, database.weatherDao()) }
    val cities by lazy { CityDirectory(Services.cities) }
}
