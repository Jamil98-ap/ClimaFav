package com.example.climafav

import android.app.Application
import com.example.climafav.data.local.WeatherDatabase
import com.example.climafav.data.preferences.UserPreferencesRepository
import com.example.climafav.data.remote.RetrofitInstance
import com.example.climafav.data.repository.WeatherRepository
import com.example.climafav.data.repository.WeatherRepositoryImpl
import com.example.climafav.location.LocationHelper

/**
 * Contenedor de dependencias manual (sin Hilt, para mantener el proyecto simple
 * y fácil de explicar en la sustentación). Aquí se construyen una sola vez
 * la base de datos, los servicios de red y los repositorios.
 */
class ClimaFavApplication : Application() {

    lateinit var weatherRepository: WeatherRepository
        private set
    lateinit var userPreferencesRepository: UserPreferencesRepository
        private set
    lateinit var locationHelper: LocationHelper
        private set

    override fun onCreate() {
        super.onCreate()
        val database = WeatherDatabase.getInstance(this)
        weatherRepository = WeatherRepositoryImpl(
            cityDao = database.cityDao(),
            forecastApi = RetrofitInstance.forecastApi,
            geocodingApi = RetrofitInstance.geocodingApi
        )
        userPreferencesRepository = UserPreferencesRepository(this)
        locationHelper = LocationHelper(this)
    }
}
