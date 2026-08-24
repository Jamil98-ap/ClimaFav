package com.example.climafav.ui.navigation

/** Rutas de navegación. Home, Search, Settings y Detail = 4 pantallas (mínimo pedido: 3). */
sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Search : Screen("search")
    data object Settings : Screen("settings")
    data object Detail : Screen("detail/{cityId}/{name}/{country}/{countryCode}/{lat}/{lon}") {
        fun createRoute(
            cityId: Long,
            name: String,
            country: String,
            countryCode: String,
            lat: Double,
            lon: Double
        ) = "detail/$cityId/$name/$country/$countryCode/$lat/$lon"
    }
}
