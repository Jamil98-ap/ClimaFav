package com.example.climafav.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.climafav.domain.model.City
import com.example.climafav.domain.model.UiState
import com.example.climafav.domain.model.weatherDescription
import com.example.climafav.ui.viewmodel.WeatherViewModel

/** Pantalla 1: lista de favoritos (LazyColumn) + clima de la ubicación GPS actual. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: WeatherViewModel,
    hasLocationPermission: Boolean,
    onRequestLocationPermission: () -> Unit,
    onCityClick: (City) -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val favorites by viewModel.favoriteCities.collectAsState()
    val currentLocationWeather by viewModel.currentLocationWeather.collectAsState()

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) viewModel.loadCurrentLocationWeather()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ClimaFav") },
                actions = {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Default.Search, contentDescription = "Buscar ciudad")
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Ajustes")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(Modifier.height(8.dp)) }

            item {
                CurrentLocationCard(
                    hasPermission = hasLocationPermission,
                    state = currentLocationWeather,
                    onRequestPermission = onRequestLocationPermission,
                    onRetry = { viewModel.loadCurrentLocationWeather() }
                )
            }

            item {
                Text(
                    text = "Ciudades favoritas",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (favorites.isEmpty()) {
                item {
                    Text(
                        text = "Aún no tienes ciudades guardadas. Usa la lupa para buscar y agregar una.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(favorites, key = { it.id }) { city ->
                FavoriteCityRow(
                    city = city,
                    viewModel = viewModel,
                    onClick = { onCityClick(city) }
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun CurrentLocationCard(
    hasPermission: Boolean,
    state: UiState<Pair<City, com.example.climafav.domain.model.WeatherInfo>>,
    onRequestPermission: () -> Unit,
    onRetry: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Mi ubicación", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(8.dp))

            if (!hasPermission) {
                Text(
                    "ClimaFav necesita acceso a tu ubicación para mostrar el clima actual.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onRequestPermission) { Text("Conceder permiso de ubicación") }
                return@Column
            }

            when (state) {
                is UiState.Loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Obteniendo clima...")
                    }
                }
                is UiState.Error -> {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onRetry) { Text("Reintentar") }
                }
                is UiState.Success -> {
                    val (_, weather) = state.data
                    Text(
                        "${weather.temperatureCelsius.toInt()}°C · ${weatherDescription(weather.weatherCode)}",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        "Sensación: ${weather.apparentTemperatureCelsius.toInt()}°C  ·  Humedad: ${weather.humidity}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteCityRow(
    city: City,
    viewModel: WeatherViewModel,
    onClick: () -> Unit
) {
    val weatherState by viewModel.weatherStateFor(city).collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                city.countryCode?.let { code ->
                    AsyncImage(
                        model = "https://flagcdn.com/w80/${code.lowercase()}.png",
                        contentDescription = "Bandera de ${city.country}",
                        modifier = Modifier
                            .size(width = 32.dp, height = 22.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Column {
                    Text(city.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        city.country,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when (val s = weatherState) {
                is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                is UiState.Error -> Text("--", color = MaterialTheme.colorScheme.error)
                is UiState.Success -> Text(
                    "${s.data.temperatureCelsius.toInt()}°C",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
