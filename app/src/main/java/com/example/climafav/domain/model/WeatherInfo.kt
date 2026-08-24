package com.example.climafav.domain.model

data class WeatherInfo(
    val temperatureCelsius: Double,
    val apparentTemperatureCelsius: Double,
    val humidity: Int,
    val windSpeedKmh: Double,
    val weatherCode: Int,
    val isDay: Boolean
)

/** Traduce el weather_code de Open-Meteo a una descripción legible en español. */
fun weatherDescription(code: Int): String = when (code) {
    0 -> "Cielo despejado"
    1, 2, 3 -> "Parcialmente nublado"
    45, 48 -> "Niebla"
    51, 53, 55 -> "Llovizna"
    56, 57 -> "Llovizna helada"
    61, 63, 65 -> "Lluvia"
    66, 67 -> "Lluvia helada"
    71, 73, 75 -> "Nieve"
    77 -> "Granos de nieve"
    80, 81, 82 -> "Chubascos"
    85, 86 -> "Chubascos de nieve"
    95 -> "Tormenta eléctrica"
    96, 99 -> "Tormenta con granizo"
    else -> "Sin datos"
}

/** Convierte Celsius a Fahrenheit para la preferencia de unidades del usuario. */
fun Double.celsiusToFahrenheit(): Double = this * 9.0 / 5.0 + 32.0
