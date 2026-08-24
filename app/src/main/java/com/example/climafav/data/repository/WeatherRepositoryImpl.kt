package com.example.climafav.data.repository

import com.example.climafav.data.local.CityDao
import com.example.climafav.data.local.CityEntity
import com.example.climafav.data.remote.ForecastApi
import com.example.climafav.data.remote.GeocodingApi
import com.example.climafav.domain.model.City
import com.example.climafav.domain.model.WeatherInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementación real del Repository: combina la fuente local (Room, vía CityDao)
 * con la fuente remota (Retrofit, vía ForecastApi/GeocodingApi).
 */
class WeatherRepositoryImpl(
    private val cityDao: CityDao,
    private val forecastApi: ForecastApi,
    private val geocodingApi: GeocodingApi
) : WeatherRepository {

    override fun getFavoriteCities(): Flow<List<City>> =
        cityDao.getFavoriteCities().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addFavoriteCity(city: City) {
        cityDao.insertCity(
            CityEntity(
                name = city.name,
                country = city.country,
                countryCode = city.countryCode,
                latitude = city.latitude,
                longitude = city.longitude
            )
        )
    }

    override suspend fun removeFavoriteCity(city: City) {
        cityDao.deleteCity(
            CityEntity(
                id = city.id,
                name = city.name,
                country = city.country,
                countryCode = city.countryCode,
                latitude = city.latitude,
                longitude = city.longitude
            )
        )
    }

    override suspend fun searchCities(query: String): Result<List<City>> = try {
        val response = geocodingApi.searchCities(name = query)
        val cities = response.results.orEmpty().map {
            City(
                id = it.id,
                name = it.name,
                country = it.country ?: "",
                countryCode = it.countryCode,
                latitude = it.latitude,
                longitude = it.longitude
            )
        }
        Result.success(cities)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun getWeather(latitude: Double, longitude: Double): Result<WeatherInfo> = try {
        val response = forecastApi.getCurrentWeather(latitude = latitude, longitude = longitude)
        val current = response.current
        Result.success(
            WeatherInfo(
                temperatureCelsius = current.temperature2m,
                apparentTemperatureCelsius = current.apparentTemperature,
                humidity = current.relativeHumidity2m,
                windSpeedKmh = current.windSpeed10m,
                weatherCode = current.weatherCode,
                isDay = current.isDay == 1
            )
        )
    } catch (e: Exception) {
        Result.failure(e)
    }
}

private fun CityEntity.toDomain() = City(
    id = id,
    name = name,
    country = country,
    countryCode = countryCode,
    latitude = latitude,
    longitude = longitude
)
