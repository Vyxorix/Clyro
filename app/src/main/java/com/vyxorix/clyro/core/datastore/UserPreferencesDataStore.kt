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
import com.vyxorix.clyro.domain.model.VaultEntryLocation
import com.vyxorix.clyro.domain.model.VaultGestureShortcut
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.clyroPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "clyro_preferences"
)

/**
 * Local DataStore wrapper persisting non-secret user preferences across restarts.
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
                searchHistoryEnabled = prefs[Keys.SEARCH_HISTORY_ENABLED] ?: true,
                appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
                biometricUnlockEnabled = prefs[Keys.BIOMETRIC_UNLOCK_ENABLED] ?: false,
                vaultEntryLocation = prefs[Keys.VAULT_ENTRY_LOCATION]
                    ?.let { raw -> runCatching { VaultEntryLocation.valueOf(raw) }.getOrNull() }
                    ?: VaultEntryLocation.TOP_BAR_DISCREET,
                vaultGestureShortcut = prefs[Keys.VAULT_GESTURE_SHORTCUT]
                    ?.let { raw -> runCatching { VaultGestureShortcut.valueOf(raw) }.getOrNull() }
                    ?: VaultGestureShortcut.DOUBLE_TAP_TITLE,
                autoLockOnBackground = prefs[Keys.AUTO_LOCK_ON_BACKGROUND] ?: true,
                inactivityLockTimeoutSeconds = prefs[Keys.INACTIVITY_LOCK_TIMEOUT_SECONDS]
                    ?: UserPreferences.DEFAULT_INACTIVITY_LOCK_SECONDS,
                secureScreenInVault = prefs[Keys.SECURE_SCREEN_IN_VAULT] ?: true
            )
        }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = themeMode.name }
    }

    suspend fun setDefaultSortOrder(sortOrder: SortOrder) {
        dataStore.edit { it[Keys.DEFAULT_SORT_ORDER] = sortOrder.name }
    }

    suspend fun setClipboardRetentionDays(days: Int) {
        dataStore.edit { it[Keys.CLIPBOARD_RETENTION_DAYS] = days.coerceAtLeast(0) }
    }

    suspend fun setCompactViewEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.COMPACT_VIEW_ENABLED] = enabled }
    }

    suspend fun setShowPinnedSectionOnHome(show: Boolean) {
        dataStore.edit { it[Keys.SHOW_PINNED_SECTION_ON_HOME] = show }
    }

    suspend fun setShowRecentSectionOnHome(show: Boolean) {
        dataStore.edit { it[Keys.SHOW_RECENT_SECTION_ON_HOME] = show }
    }

    suspend fun setSearchHistoryEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.SEARCH_HISTORY_ENABLED] = enabled }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.APP_LOCK_ENABLED] = enabled }
    }

    suspend fun setBiometricUnlockEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.BIOMETRIC_UNLOCK_ENABLED] = enabled }
    }

    suspend fun setVaultEntryLocation(location: VaultEntryLocation) {
        dataStore.edit { it[Keys.VAULT_ENTRY_LOCATION] = location.name }
    }

    suspend fun setVaultGestureShortcut(shortcut: VaultGestureShortcut) {
        dataStore.edit { it[Keys.VAULT_GESTURE_SHORTCUT] = shortcut.name }
    }

    suspend fun setAutoLockOnBackground(enabled: Boolean) {
        dataStore.edit { it[Keys.AUTO_LOCK_ON_BACKGROUND] = enabled }
    }

    suspend fun setInactivityLockTimeoutSeconds(seconds: Int) {
        dataStore.edit { it[Keys.INACTIVITY_LOCK_TIMEOUT_SECONDS] = seconds.coerceAtLeast(0) }
    }

    suspend fun setSecureScreenInVault(enabled: Boolean) {
        dataStore.edit { it[Keys.SECURE_SCREEN_IN_VAULT] = enabled }
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_SORT_ORDER = stringPreferencesKey("default_sort_order")
        val CLIPBOARD_RETENTION_DAYS = intPreferencesKey("clipboard_retention_days")
        val COMPACT_VIEW_ENABLED = booleanPreferencesKey("compact_view_enabled")
        val SHOW_PINNED_SECTION_ON_HOME = booleanPreferencesKey("show_pinned_section_on_home")
        val SHOW_RECENT_SECTION_ON_HOME = booleanPreferencesKey("show_recent_section_on_home")
        val SEARCH_HISTORY_ENABLED = booleanPreferencesKey("search_history_enabled")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val BIOMETRIC_UNLOCK_ENABLED = booleanPreferencesKey("biometric_unlock_enabled")
        val VAULT_ENTRY_LOCATION = stringPreferencesKey("vault_entry_location")
        val VAULT_GESTURE_SHORTCUT = stringPreferencesKey("vault_gesture_shortcut")
        val AUTO_LOCK_ON_BACKGROUND = booleanPreferencesKey("auto_lock_on_background")
        val INACTIVITY_LOCK_TIMEOUT_SECONDS = intPreferencesKey("inactivity_lock_timeout_seconds")
        val SECURE_SCREEN_IN_VAULT = booleanPreferencesKey("secure_screen_in_vault")
    }
}
