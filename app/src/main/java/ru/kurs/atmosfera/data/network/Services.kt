package ru.kurs.atmosfera.data.network

import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.reflect.TypeToken
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface OpenMeteoApi {
    @GET("v1/forecast?current=temperature_2m,apparent_temperature,weather_code,wind_speed_10m,relative_humidity_2m,surface_pressure&hourly=temperature_2m,weather_code,uv_index,relative_humidity_2m,wind_speed_10m,wind_direction_10m,dew_point_2m,surface_pressure,precipitation_probability,apparent_temperature&daily=temperature_2m_min,temperature_2m_max,weather_code,sunrise,sunset&forecast_days=16&timezone=auto&wind_speed_unit=ms")
    suspend fun forecast(
        @Query("latitude") latitude: String,
        @Query("longitude") longitude: String
    ): List<WeatherResponse>
}

interface CityApi {
    @GET("v1/city")
    suspend fun find(@Query("name") name: String, @Header("X-Api-Key") key: String): List<CityResponse>
}

object Services {
    private val client = OkHttpClient.Builder()
        .callTimeout(25, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()

    val gson = GsonBuilder().registerTypeAdapter(
        TypeToken.getParameterized(List::class.java, WeatherResponse::class.java).type,
        JsonDeserializer<List<WeatherResponse>> { json, _, context ->
            val rows = if (json.isJsonArray) json.asJsonArray.toList() else listOf(json)
            rows.map { context.deserialize<WeatherResponse>(it, WeatherResponse::class.java) }
        }
    ).create()

    private fun service(url: String) = Retrofit.Builder()
        .baseUrl(url)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    val weather by lazy { service("https://api.open-meteo.com/").create(OpenMeteoApi::class.java) }
    val cities by lazy { service("https://api.api-ninjas.com/").create(CityApi::class.java) }
}
