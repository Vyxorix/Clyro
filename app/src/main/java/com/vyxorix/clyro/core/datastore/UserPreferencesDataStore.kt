package com.vyxorix.clyro.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vyxorix.clyro.domain.model.SortOrder
import com.vyxorix.clyro.domain.model.ThemeMode
import com.vyxorix.clyro.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.clyroPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "clyro_preferences"
)

/**
 * Local DataStore wrapper persisting user preferences across restarts.
 */
class UserPreferencesDataStore(
    private val dataStore: DataStore<Preferences>
) {

    val preferences: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                themeMode = prefs[Keys.THEME_MODE]
                    ?.let { raw -> runCatching { ThemeMode.valueOf(raw) }.getOrNull() }
                    ?: ThemeMode.SYSTEM,
                defaultSortOrder = prefs[Keys.DEFAULT_SORT_ORDER]
                    ?.let { raw -> runCatching { SortOrder.valueOf(raw) }.getOrNull() }
                    ?: SortOrder.UPDATED_DESC,
                clipboardRetentionDays = prefs[Keys.CLIPBOARD_RETENTION_DAYS]
                    ?: UserPreferences.DEFAULT_CLIPBOARD_RETENTION_DAYS,
                compactViewEnabled = prefs[Keys.COMPACT_VIEW_ENABLED] ?: false,
                showPinnedSectionOnHome = prefs[Keys.SHOW_PINNED_SECTION_ON_HOME] ?: true,
                showRecentSectionOnHome = prefs[Keys.SHOW_RECENT_SECTION_ON_HOME] ?: true,
                searchHistoryEnabled = prefs[Keys.SEARCH_HISTORY_ENABLED] ?: true
            )
        }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun setDefaultSortOrder(sortOrder: SortOrder) {
        dataStore.edit { prefs ->
            prefs[Keys.DEFAULT_SORT_ORDER] = sortOrder.name
        }
    }

    suspend fun setClipboardRetentionDays(days: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.CLIPBOARD_RETENTION_DAYS] = days.coerceAtLeast(0)
        }
    }

    suspend fun setCompactViewEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.COMPACT_VIEW_ENABLED] = enabled
        }
    }

    suspend fun setShowPinnedSectionOnHome(show: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.SHOW_PINNED_SECTION_ON_HOME] = show
        }
    }

    suspend fun setShowRecentSectionOnHome(show: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.SHOW_RECENT_SECTION_ON_HOME] = show
        }
    }

    suspend fun setSearchHistoryEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.SEARCH_HISTORY_ENABLED] = enabled
        }
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_SORT_ORDER = stringPreferencesKey("default_sort_order")
        val CLIPBOARD_RETENTION_DAYS = intPreferencesKey("clipboard_retention_days")
        val COMPACT_VIEW_ENABLED = booleanPreferencesKey("compact_view_enabled")
        val SHOW_PINNED_SECTION_ON_HOME = booleanPreferencesKey("show_pinned_section_on_home")
        val SHOW_RECENT_SECTION_ON_HOME = booleanPreferencesKey("show_recent_section_on_home")
        val SEARCH_HISTORY_ENABLED = booleanPreferencesKey("search_history_enabled")
    }
}
