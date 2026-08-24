package com.example.climafav.data.remote

import com.example.climafav.data.remote.dto.ForecastResponse
import com.example.climafav.data.remote.dto.GeocodingResponse
import retrofit2.http.GET
import retrofit2.http.Query

/** Endpoint de pronóstico. Host: api.open-meteo.com (gratuito, sin API key). */
interface ForecastApi {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String =
            "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code,is_day",
        @Query("timezone") timezone: String = "auto"
    ): ForecastResponse
}

/** Endpoint de geocodificación (búsqueda de ciudades). Host: geocoding-api.open-meteo.com */
interface GeocodingApi {
    @GET("v1/search")
    suspend fun searchCities(
        @Query("name") name: String,
        @Query("count") count: Int = 8,
        @Query("language") language: String = "es"
    ): GeocodingResponse
}
