package com.example.climafav.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Respuesta de https://api.open-meteo.com/v1/forecast (clima actual). */
data class ForecastResponse(
    @SerializedName("current") val current: CurrentWeatherDto
)

data class CurrentWeatherDto(
    @SerializedName("temperature_2m") val temperature2m: Double,
    @SerializedName("apparent_temperature") val apparentTemperature: Double,
    @SerializedName("relative_humidity_2m") val relativeHumidity2m: Int,
    @SerializedName("wind_speed_10m") val windSpeed10m: Double,
    @SerializedName("weather_code") val weatherCode: Int,
    @SerializedName("is_day") val isDay: Int
)
