package com.example.climafav.domain.model

/** Wrapper genérico para representar los 3 estados típicos de una petición de red. */
sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
