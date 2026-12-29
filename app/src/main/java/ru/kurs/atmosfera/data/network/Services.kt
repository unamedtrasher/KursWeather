package ru.kurs.atmosfera.data.network

import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.reflect.TypeToken
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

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
