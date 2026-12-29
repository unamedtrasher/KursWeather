package ru.kurs.atmosfera.data.network

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface CityApi {
    @GET("v1/city")
    suspend fun find(@Query("name") name: String, @Header("X-Api-Key") key: String): List<CityResponse>
}
