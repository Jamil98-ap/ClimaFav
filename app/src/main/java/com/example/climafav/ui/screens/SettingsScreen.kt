package com.example.climafav.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.climafav.data.preferences.TemperatureUnit
import com.example.climafav.ui.viewmodel.SettingsViewModel

/** Pantalla 4: ajustes de usuario persistidos con DataStore (modo oscuro y unidad de temperatura). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val unit by viewModel.temperatureUnit.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajustes") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Modo oscuro", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = isDarkMode, onCheckedChange = { viewModel.setDarkMode(it) })
            }

            Spacer(Modifier.height(24.dp))

            Text("Unidad de temperatura", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = unit == TemperatureUnit.CELSIUS,
                    onClick = { viewModel.setTemperatureUnit(TemperatureUnit.CELSIUS) }
                )
                Text("Celsius (°C)")
                Spacer(Modifier.width(16.dp))
                RadioButton(
                    selected = unit == TemperatureUnit.FAHRENHEIT,
                    onClick = { viewModel.setTemperatureUnit(TemperatureUnit.FAHRENHEIT) }
                )
                Text("Fahrenheit (°F)")
            }
        }
    }
}
