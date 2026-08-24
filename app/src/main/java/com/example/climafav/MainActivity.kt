package com.example.climafav

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.climafav.domain.model.City
import com.example.climafav.ui.navigation.Screen
import com.example.climafav.ui.screens.DetailScreen
import com.example.climafav.ui.screens.HomeScreen
import com.example.climafav.ui.screens.SearchScreen
import com.example.climafav.ui.screens.SettingsScreen
import com.example.climafav.ui.theme.ClimaFavTheme
import com.example.climafav.ui.viewmodel.SettingsViewModel
import com.example.climafav.ui.viewmodel.ViewModelFactory
import com.example.climafav.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as ClimaFavApplication

        setContent {
            val weatherViewModel: WeatherViewModel = viewModel(
                factory = ViewModelFactory { WeatherViewModel(app.weatherRepository, app.locationHelper) }
            )
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = ViewModelFactory { SettingsViewModel(app.userPreferencesRepository) }
            )
            val isDarkMode by settingsViewModel.isDarkMode.collectAsState()

            ClimaFavTheme(darkTheme = isDarkMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()

                    // --- Manejo de permiso de ubicación en tiempo de ejecución (requisito 4e) ---
                    var hasLocationPermission by remember {
                        mutableStateOf(
                            ContextCompat.checkSelfPermission(
                                this@MainActivity, Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                        )
                    }
                    val permissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        // Si el usuario rechaza el permiso, hasLocationPermission queda en false
                        // y HomeScreen sigue mostrando el botón para solicitarlo de nuevo.
                        hasLocationPermission = granted
                    }

                    NavHost(navController = navController, startDestination = Screen.Home.route) {

                        composable(Screen.Home.route) {
                            HomeScreen(
                                viewModel = weatherViewModel,
                                hasLocationPermission = hasLocationPermission,
                                onRequestLocationPermission = {
                                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                },
                                onCityClick = { city ->
                                    navController.navigate(
                                        Screen.Detail.createRoute(
                                            cityId = city.id,
                                            name = city.name,
                                            country = city.country,
                                            countryCode = city.countryCode ?: "-",
                                            lat = city.latitude,
                                            lon = city.longitude
                                        )
                                    )
                                },
                                onSearchClick = { navController.navigate(Screen.Search.route) },
                                onSettingsClick = { navController.navigate(Screen.Settings.route) }
                            )
                        }

                        composable(Screen.Search.route) {
                            SearchScreen(
                                viewModel = weatherViewModel,
                                onBack = { navController.popBackStack() },
                                onCityAdded = { navController.popBackStack() }
                            )
                        }

                        composable(Screen.Settings.route) {
                            SettingsScreen(
                                viewModel = settingsViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = Screen.Detail.route,
                            arguments = listOf(
                                navArgument("cityId") { type = NavType.LongType },
                                navArgument("name") { type = NavType.StringType },
                                navArgument("country") { type = NavType.StringType },
                                navArgument("countryCode") { type = NavType.StringType },
                                navArgument("lat") { type = NavType.StringType },
                                navArgument("lon") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val args = backStackEntry.arguments!!
                            val city = City(
                                id = args.getLong("cityId"),
                                name = args.getString("name") ?: "",
                                country = args.getString("country") ?: "",
                                countryCode = args.getString("countryCode")?.takeIf { it != "-" },
                                latitude = args.getString("lat")?.toDoubleOrNull() ?: 0.0,
                                longitude = args.getString("lon")?.toDoubleOrNull() ?: 0.0
                            )
                            DetailScreen(
                                city = city,
                                viewModel = weatherViewModel,
                                settingsViewModel = settingsViewModel,
                                onBack = { navController.popBackStack() },
                                onRemoveFavorite = {
                                    weatherViewModel.removeFavorite(city)
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
