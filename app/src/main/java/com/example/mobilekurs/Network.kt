package com.example.mobilekurs

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface ApiNinjasService {
    @GET("v1/city")
    suspend fun getCityCoordinates(
        @Query("name") cityName: String,
        @Header("X-Api-Key") apiKey: String
    ): List<City>
}

interface OpenMeteoService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("hourly") hourly: String = "temperature_2m",
        @Query("forecast_days") days: Int = 1
    ): WeatherResponse
}

object RetrofitClient {
    private val apiNinjasRetrofit = Retrofit.Builder()
        .baseUrl("https://api.api-ninjas.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val openMeteoRetrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiNinjasService: ApiNinjasService = apiNinjasRetrofit.create(ApiNinjasService::class.java)
    val openMeteoService: OpenMeteoService = openMeteoRetrofit.create(OpenMeteoService::class.java)
}
