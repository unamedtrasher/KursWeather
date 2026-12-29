package ru.kurs.atmosfera.data.network

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApi {
    @GET("v1/forecast?current=temperature_2m,apparent_temperature,weather_code,wind_speed_10m,relative_humidity_2m,surface_pressure&hourly=temperature_2m,weather_code,uv_index,relative_humidity_2m,wind_speed_10m,wind_direction_10m,dew_point_2m,surface_pressure,precipitation_probability,apparent_temperature&daily=temperature_2m_min,temperature_2m_max,weather_code,sunrise,sunset&forecast_days=16&timezone=auto&wind_speed_unit=ms")
    suspend fun forecast(
        @Query("latitude") latitude: String,
        @Query("longitude") longitude: String
    ): List<WeatherResponse>
}
