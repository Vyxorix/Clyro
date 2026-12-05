package com.vyxorix.clyro.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vyxorix.clyro.core.common.UiState
import com.vyxorix.clyro.domain.model.SortOrder
import com.vyxorix.clyro.domain.model.ThemeMode
import com.vyxorix.clyro.domain.model.UserPreferences
import com.vyxorix.clyro.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for the Settings shell backed by DataStore.
 */
class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<UiState<UserPreferences>> = preferencesRepository.userPreferences
        .map<UserPreferences, UiState<UserPreferences>> { UiState.Ready(it) }
        .catch { throwable ->
            emit(UiState.Error(throwable.message ?: "Unable to read preferences."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading
        )

    fun updateThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(themeMode)
        }
    }

    fun updateDefaultSortOrder(sortOrder: SortOrder) {
        viewModelScope.launch {
            preferencesRepository.setDefaultSortOrder(sortOrder)
        }
    }

    fun updateClipboardRetentionDays(days: Int) {
        viewModelScope.launch {
            preferencesRepository.setClipboardRetentionDays(days)
        }
    }

    fun updateCompactView(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setCompactViewEnabled(enabled)
        }
    }

    fun updateShowPinnedSection(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowPinnedSectionOnHome(show)
        }
    }

    fun updateShowRecentSection(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowRecentSectionOnHome(show)
        }
    }

    fun updateSearchHistoryEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setSearchHistoryEnabled(enabled)
        }
    }

    class Factory(
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(preferencesRepository) as T
        }
    }
}
