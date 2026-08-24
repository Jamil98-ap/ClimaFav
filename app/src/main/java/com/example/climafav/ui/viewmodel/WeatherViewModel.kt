package com.example.climafav.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.climafav.data.repository.WeatherRepository
import com.example.climafav.domain.model.City
import com.example.climafav.domain.model.UiState
import com.example.climafav.domain.model.WeatherInfo
import com.example.climafav.location.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel principal. Nunca toca Retrofit ni Room directamente:
 * todo pasa por WeatherRepository (requisito 4b).
 */
class WeatherViewModel(
    private val repository: WeatherRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    // Lista de ciudades favoritas (Room), expuesta como StateFlow reactivo.
    val favoriteCities: StateFlow<List<City>> = repository.getFavoriteCities()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Clima de la ubicación GPS actual.
    private val _currentLocationWeather =
        MutableStateFlow<UiState<Pair<City, WeatherInfo>>>(UiState.Loading)
    val currentLocationWeather: StateFlow<UiState<Pair<City, WeatherInfo>>> =
        _currentLocationWeather.asStateFlow()

    // Resultados de búsqueda de ciudades (Retrofit geocoding).
    private val _searchResults = MutableStateFlow<UiState<List<City>>>(UiState.Success(emptyList()))
    val searchResults: StateFlow<UiState<List<City>>> = _searchResults.asStateFlow()

    // Cache de clima por ciudad favorita, para la pantalla de detalle y la lista.
    private val weatherCache = mutableMapOf<Long, MutableStateFlow<UiState<WeatherInfo>>>()

    fun weatherStateFor(city: City): StateFlow<UiState<WeatherInfo>> {
        val flow = weatherCache.getOrPut(city.id) { MutableStateFlow(UiState.Loading) }
        loadWeatherFor(city, flow)
        return flow.asStateFlow()
    }

    private fun loadWeatherFor(city: City, flow: MutableStateFlow<UiState<WeatherInfo>>) {
        if (flow.value is UiState.Success) return // evita recargar si ya hay datos
        viewModelScope.launch {
            flow.value = UiState.Loading
            repository.getWeather(city.latitude, city.longitude)
                .onSuccess { flow.value = UiState.Success(it) }
                .onFailure { flow.value = UiState.Error(it.message ?: "Error de conexión") }
        }
    }

    fun refreshWeatherFor(city: City) {
        val flow = weatherCache.getOrPut(city.id) { MutableStateFlow(UiState.Loading) }
        viewModelScope.launch {
            flow.value = UiState.Loading
            repository.getWeather(city.latitude, city.longitude)
                .onSuccess { flow.value = UiState.Success(it) }
                .onFailure { flow.value = UiState.Error(it.message ?: "Error de conexión") }
        }
    }

    fun loadCurrentLocationWeather() {
        viewModelScope.launch {
            _currentLocationWeather.value = UiState.Loading
            val coords = locationHelper.getCurrentLocation()
            if (coords == null) {
                _currentLocationWeather.value =
                    UiState.Error("No se pudo obtener tu ubicación. Verifica el GPS.")
                return@launch
            }
            val (lat, lon) = coords
            val locationCity = City(id = -1, name = "Mi ubicación", country = "", latitude = lat, longitude = lon)
            repository.getWeather(lat, lon)
                .onSuccess { _currentLocationWeather.value = UiState.Success(locationCity to it) }
                .onFailure {
                    _currentLocationWeather.value = UiState.Error(it.message ?: "Error de conexión")
                }
        }
    }

    fun search(query: String) {
        if (query.isBlank()) {
            _searchResults.value = UiState.Success(emptyList())
            return
        }
        viewModelScope.launch {
            _searchResults.value = UiState.Loading
            repository.searchCities(query)
                .onSuccess { _searchResults.value = UiState.Success(it) }
                .onFailure { _searchResults.value = UiState.Error(it.message ?: "Error de conexión") }
        }
    }

    fun addFavorite(city: City) = viewModelScope.launch {
        repository.addFavoriteCity(city)
    }

    fun removeFavorite(city: City) = viewModelScope.launch {
        repository.removeFavoriteCity(city)
    }
}
