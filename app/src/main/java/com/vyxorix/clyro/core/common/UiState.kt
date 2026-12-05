package com.vyxorix.clyro.core.common

/**
 * Standard asynchronous UI state wrapper for CLYRO screens.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Ready<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
