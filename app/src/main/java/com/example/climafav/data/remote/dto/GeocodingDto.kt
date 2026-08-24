package com.example.climafav.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Respuesta de https://geocoding-api.open-meteo.com/v1/search */
data class GeocodingResponse(
    @SerializedName("results") val results: List<GeocodingResult>?
)

data class GeocodingResult(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    @SerializedName("country_code") val countryCode: String?
)
