package com.example.mobilekurs

import com.google.gson.annotations.SerializedName

data class City(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String,
    val state: String? = null
)

data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    val hourly: HourlyData?
)

data class HourlyData(
    val time: List<String>,
    @SerializedName("temperature_2m")
    val temperatures: List<Double>
)
