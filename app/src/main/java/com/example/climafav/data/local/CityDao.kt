package com.example.climafav.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {

    @Query("SELECT * FROM favorite_cities ORDER BY name ASC")
    fun getFavoriteCities(): Flow<List<CityEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCity(city: CityEntity): Long

    @Delete
    suspend fun deleteCity(city: CityEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_cities WHERE name = :name AND latitude = :lat AND longitude = :lon)")
    suspend fun isFavorite(name: String, lat: Double, lon: Double): Boolean
}
