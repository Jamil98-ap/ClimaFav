package com.example.climafav.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_settings")

enum class TemperatureUnit { CELSIUS, FAHRENHEIT }

/**
 * Repositorio de preferencias del usuario usando DataStore.
 * Guarda: modo oscuro y unidad de temperatura preferida (requisito 4c).
 */
class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val TEMP_UNIT = stringPreferencesKey("temperature_unit")
    }

    val isDarkMode: Flow<Boolean> =
        context.dataStore.data.map { prefs -> prefs[Keys.DARK_MODE] ?: false }

    val temperatureUnit: Flow<TemperatureUnit> =
        context.dataStore.data.map { prefs ->
            when (prefs[Keys.TEMP_UNIT]) {
                "FAHRENHEIT" -> TemperatureUnit.FAHRENHEIT
                else -> TemperatureUnit.CELSIUS
            }
        }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.dataStore.edit { it[Keys.TEMP_UNIT] = unit.name }
    }
}
