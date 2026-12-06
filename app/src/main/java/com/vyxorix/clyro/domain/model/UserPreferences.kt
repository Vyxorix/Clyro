package com.vyxorix.clyro.domain.model

/**
 * Persisted non-secret application preferences managed through DataStore.
 */
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultSortOrder: SortOrder = SortOrder.UPDATED_DESC,
    val clipboardRetentionDays: Int = DEFAULT_CLIPBOARD_RETENTION_DAYS,
    val compactViewEnabled: Boolean = false,
    val showPinnedSectionOnHome: Boolean = true,
    val showRecentSectionOnHome: Boolean = true,
    val searchHistoryEnabled: Boolean = true,
    val appLockEnabled: Boolean = false,
    val biometricUnlockEnabled: Boolean = false,
    val vaultEntryLocation: VaultEntryLocation = VaultEntryLocation.TOP_BAR_DISCREET,
    val vaultGestureShortcut: VaultGestureShortcut = VaultGestureShortcut.DOUBLE_TAP_TITLE,
    val autoLockOnBackground: Boolean = true,
    val inactivityLockTimeoutSeconds: Int = DEFAULT_INACTIVITY_LOCK_SECONDS,
    val secureScreenInVault: Boolean = true
) {
    companion object {
        const val DEFAULT_CLIPBOARD_RETENTION_DAYS: Int = 30
        const val RETENTION_FOREVER_DAYS: Int = 0
        const val DEFAULT_INACTIVITY_LOCK_SECONDS: Int = 60
    }
}
