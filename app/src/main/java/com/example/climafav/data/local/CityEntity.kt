package com.example.climafav.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Entidad Room: representa una ciudad favorita guardada localmente. */
@Entity(tableName = "favorite_cities")
data class CityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val country: String,
    val countryCode: String?,
    val latitude: Double,
    val longitude: Double
)
