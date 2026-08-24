package com.example.climafav.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.climafav.data.preferences.TemperatureUnit
import com.example.climafav.domain.model.City
import com.example.climafav.domain.model.UiState
import com.example.climafav.domain.model.celsiusToFahrenheit
import com.example.climafav.domain.model.weatherDescription
import com.example.climafav.ui.viewmodel.SettingsViewModel
import com.example.climafav.ui.viewmodel.WeatherViewModel

/** Pantalla 3: detalle del clima de una ciudad favorita, respetando la unidad elegida en Ajustes. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    city: City,
    viewModel: WeatherViewModel,
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit,
    onRemoveFavorite: () -> Unit
) {
    val weatherState by viewModel.weatherStateFor(city).collectAsState()
    val unit by settingsViewModel.temperatureUnit.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(city.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = onRemoveFavorite) {
                        Icon(Icons.Default.Delete, contentDescription = "Quitar de favoritos")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            when (val state = weatherState) {
                is UiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("No se pudo cargar el clima", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(8.dp))
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { viewModel.refreshWeatherFor(city) }) { Text("Reintentar") }
                    }
                }
                is UiState.Success -> {
                    val w = state.data
                    val temp = if (unit == TemperatureUnit.FAHRENHEIT) w.temperatureCelsius.celsiusToFahrenheit() else w.temperatureCelsius
                    val feelsLike = if (unit == TemperatureUnit.FAHRENHEIT) w.apparentTemperatureCelsius.celsiusToFahrenheit() else w.apparentTemperatureCelsius
                    val unitSymbol = if (unit == TemperatureUnit.FAHRENHEIT) "°F" else "°C"

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(city.country, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${temp.toInt()}$unitSymbol",
                            style = MaterialTheme.typography.displayMedium
                        )
                        Text(
                            weatherDescription(w.weatherCode),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(Modifier.height(24.dp))

                        DetailRow("Sensación térmica", "${feelsLike.toInt()}$unitSymbol")
                        DetailRow("Humedad", "${w.humidity}%")
                        DetailRow("Viento", "${w.windSpeedKmh.toInt()} km/h")
                        DetailRow("Momento del día", if (w.isDay) "Día" else "Noche")
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
    Divider()
}
