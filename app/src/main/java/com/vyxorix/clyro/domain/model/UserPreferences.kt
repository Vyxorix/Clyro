package com.vyxorix.clyro.domain.model

/**
 * Persisted application preferences managed through DataStore.
 */
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultSortOrder: SortOrder = SortOrder.UPDATED_DESC,
    val clipboardRetentionDays: Int = DEFAULT_CLIPBOARD_RETENTION_DAYS,
    val compactViewEnabled: Boolean = false,
    val showPinnedSectionOnHome: Boolean = true,
    val showRecentSectionOnHome: Boolean = true,
    val searchHistoryEnabled: Boolean = true
) {
    companion object {
        const val DEFAULT_CLIPBOARD_RETENTION_DAYS: Int = 30
        const val RETENTION_FOREVER_DAYS: Int = 0
    }
}
