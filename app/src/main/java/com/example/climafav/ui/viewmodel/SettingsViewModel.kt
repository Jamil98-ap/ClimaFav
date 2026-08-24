package com.example.climafav.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.climafav.data.preferences.TemperatureUnit
import com.example.climafav.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val isDarkMode: StateFlow<Boolean> = preferencesRepository.isDarkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val temperatureUnit: StateFlow<TemperatureUnit> = preferencesRepository.temperatureUnit
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TemperatureUnit.CELSIUS)

    fun setDarkMode(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setDarkMode(enabled)
    }

    fun setTemperatureUnit(unit: TemperatureUnit) = viewModelScope.launch {
        preferencesRepository.setTemperatureUnit(unit)
    }
}
