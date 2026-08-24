package com.example.climafav.domain.model

/**
 * Modelo de dominio de una ciudad. Es independiente de Room y de Retrofit:
 * tanto el Repository como la UI trabajan con esta clase, nunca con las
 * entidades/DTOs directamente.
 */
data class City(
    val id: Long = 0,
    val name: String,
    val country: String,
    val countryCode: String? = null,
    val latitude: Double,
    val longitude: Double
)
