package com.vyxorix.clyro.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.ScreenshotMonitor
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vyxorix.clyro.BuildConfig
import com.vyxorix.clyro.core.common.UiState
import com.vyxorix.clyro.core.ui.ClyroCard
import com.vyxorix.clyro.core.ui.ClyroErrorState
import com.vyxorix.clyro.core.ui.ClyroLoadingState
import com.vyxorix.clyro.core.ui.ClyroSettingsRow
import com.vyxorix.clyro.domain.model.SortOrder
import com.vyxorix.clyro.domain.model.ThemeMode
import com.vyxorix.clyro.domain.model.UserPreferences
import com.vyxorix.clyro.domain.model.VaultEntryLocation
import com.vyxorix.clyro.domain.model.VaultGestureShortcut
import com.vyxorix.clyro.feature.vault.ChangeVaultCredentialSheet

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    isVaultConfigured: Boolean = false,
    biometricSupported: Boolean = false,
    onOpenVault: () -> Unit = {},
    onEnableBiometric: () -> Unit = {},
    onDisableBiometric: () -> Unit = {},
    onChangeCredential: (CharArray, CharArray, CharArray) -> Unit = { _, _, _ -> },
    onRequireVaultSetupMessage: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showChangeCredentialSheet by remember { mutableStateOf(false) }

    when (val current = state) {
        UiState.Loading -> ClyroLoadingState(label = "Loading settings…", modifier = modifier)
        is UiState.Error -> ClyroErrorState(message = current.message, modifier = modifier)
        is UiState.Ready -> SettingsContent(
            preferences = current.data,
            isVaultConfigured = isVaultConfigured,
            biometricSupported = biometricSupported,
            onOpenVault = onOpenVault,
            onOpenChangeCredential = { showChangeCredentialSheet = true },
            onThemeSelected = viewModel::updateThemeMode,
            onSortOrderSelected = viewModel::updateDefaultSortOrder,
            onRetentionSelected = viewModel::updateClipboardRetentionDays,
            onCompactViewChanged = viewModel::updateCompactView,
            onShowPinnedChanged = viewModel::updateShowPinnedSection,
            onShowRecentChanged = viewModel::updateShowRecentSection,
            onSearchHistoryChanged = viewModel::updateSearchHistoryEnabled,
            onAppLockChanged = { enabled ->
                if (enabled && !isVaultConfigured) {
                    onRequireVaultSetupMessage()
                    onOpenVault()
                } else {
                    viewModel.updateAppLockEnabled(enabled)
                }
            },
            onBiometricChanged = { enabled ->
                if (!isVaultConfigured) {
                    onRequireVaultSetupMessage()
                    onOpenVault()
                } else if (enabled) {
                    onEnableBiometric()
                } else {
                    onDisableBiometric()
                    viewModel.updateBiometricUnlockEnabled(false)
                }
            },
            onVaultEntryLocationSelected = viewModel::updateVaultEntryLocation,
            onVaultGestureShortcutSelected = viewModel::updateVaultGestureShortcut,
            onAutoLockBackgroundChanged = viewModel::updateAutoLockOnBackground,
            onInactivityTimeoutSelected = viewModel::updateInactivityTimeoutSeconds,
            onSecureScreenChanged = viewModel::updateSecureScreenInVault,
            modifier = modifier
        )
    }

    if (showChangeCredentialSheet) {
        ChangeVaultCredentialSheet(
            onSubmit = { current, next, confirm ->
                showChangeCredentialSheet = false
                onChangeCredential(current, next, confirm)
            },
            onDismiss = { showChangeCredentialSheet = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsContent(
    preferences: UserPreferences,
    isVaultConfigured: Boolean,
    biometricSupported: Boolean,
    onOpenVault: () -> Unit,
    onOpenChangeCredential: () -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onSortOrderSelected: (SortOrder) -> Unit,
    onRetentionSelected: (Int) -> Unit,
    onCompactViewChanged: (Boolean) -> Unit,
    onShowPinnedChanged: (Boolean) -> Unit,
    onShowRecentChanged: (Boolean) -> Unit,
    onSearchHistoryChanged: (Boolean) -> Unit,
    onAppLockChanged: (Boolean) -> Unit,
    onBiometricChanged: (Boolean) -> Unit,
    onVaultEntryLocationSelected: (VaultEntryLocation) -> Unit,
    onVaultGestureShortcutSelected: (VaultGestureShortcut) -> Unit,
    onAutoLockBackgroundChanged: (Boolean) -> Unit,
    onInactivityTimeoutSelected: (Int) -> Unit,
    onSecureScreenChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val retentionOptions = listOf(
        7 to "7 days",
        30 to "30 days",
        90 to "90 days",
        UserPreferences.RETENTION_FOREVER_DAYS to "Keep forever"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SettingsSectionLabel(title = "Appearance")
        }

        item {
            ClyroCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Theme",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Choose light, dark, or follow system appearance.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.themeMode == mode,
                                onClick = { onThemeSelected(mode) },
                                label = {
                                    Text(
                                        text = when (mode) {
                                            ThemeMode.SYSTEM -> "System"
                                            ThemeMode.LIGHT -> "Light"
                                            ThemeMode.DARK -> "Dark"
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            ClyroSettingsRow(
                title = "Compact cards",
                subtitle = "Show condensed item cards on dashboard and lists",
                icon = Icons.Outlined.Palette,
                onClick = { onCompactViewChanged(!preferences.compactViewEnabled) },
                trailingContent = {
                    Switch(
                        checked = preferences.compactViewEnabled,
                        onCheckedChange = onCompactViewChanged
                    )
                }
            )
        }

        item {
            SettingsSectionLabel(title = "Dashboard & Sorting")
        }

        item {
            ClyroSettingsRow(
                title = "Show pinned section",
                subtitle = "Display pinned workspace items on Home",
                icon = Icons.Outlined.Dashboard,
                onClick = { onShowPinnedChanged(!preferences.showPinnedSectionOnHome) },
                trailingContent = {
                    Switch(
                        checked = preferences.showPinnedSectionOnHome,
                        onCheckedChange = onShowPinnedChanged
                    )
                }
            )
        }

        item {
            ClyroSettingsRow(
                title = "Show recent section",
                subtitle = "Display recently accessed items on Home",
                icon = Icons.Outlined.Dashboard,
                onClick = { onShowRecentChanged(!preferences.showRecentSectionOnHome) },
                trailingContent = {
                    Switch(
                        checked = preferences.showRecentSectionOnHome,
                        onCheckedChange = onShowRecentChanged
                    )
                }
            )
        }

        item {
            ClyroCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Default sort order",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SortOrder.entries.forEach { order ->
                            FilterChip(
                                selected = preferences.defaultSortOrder == order,
                                onClick = { onSortOrderSelected(order) },
                                label = { Text(text = order.label) }
                            )
                        }
                    }
                }
            }
        }

        item {
            SettingsSectionLabel(title = "Clipboard & Search")
        }

        item {
            ClyroCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Clipboard retention",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Configured retention window for upcoming clipboard history.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        retentionOptions.forEach { (days, label) ->
                            FilterChip(
                                selected = preferences.clipboardRetentionDays == days,
                                onClick = { onRetentionSelected(days) },
                                label = { Text(text = label) }
                            )
                        }
                    }
                }
            }
        }

        item {
            ClyroSettingsRow(
                title = "Save search history",
                subtitle = "Keep recent local queries for quick access",
                icon = Icons.Outlined.History,
                onClick = { onSearchHistoryChanged(!preferences.searchHistoryEnabled) },
                trailingContent = {
                    Switch(
                        checked = preferences.searchHistoryEnabled,
                        onCheckedChange = onSearchHistoryChanged
                    )
                }
            )
        }

        item {
            SettingsSectionLabel(title = "Security & Private Vault")
        }

        item {
            ClyroSettingsRow(
                title = "Open Private Vault",
                subtitle = if (isVaultConfigured) {
                    "AES-256-GCM encrypted notes, snippets, and files"
                } else {
                    "Set up your password/PIN to initialize Vault"
                },
                icon = Icons.Outlined.Lock,
                onClick = onOpenVault
            )
        }

        if (isVaultConfigured) {
            item {
                ClyroSettingsRow(
                    title = "Change Vault password / PIN",
                    subtitle = "Re-wrap Vault encryption key without re-encrypting files",
                    icon = Icons.Outlined.Key,
                    onClick = onOpenChangeCredential
                )
            }
        }

        item {
            ClyroSettingsRow(
                title = "App Lock",
                subtitle = "Require authentication whenever CLYRO opens or returns from background",
                icon = Icons.Outlined.Security,
                onClick = { onAppLockChanged(!preferences.appLockEnabled) },
                trailingContent = {
                    Switch(
                        checked = preferences.appLockEnabled,
                        onCheckedChange = onAppLockChanged
                    )
                }
            )
        }

        if (biometricSupported) {
            item {
                ClyroSettingsRow(
                    title = "Biometric unlock",
                    subtitle = "Use Android Keystore biometric key wrapping alongside your password",
                    icon = Icons.Outlined.Fingerprint,
                    onClick = { onBiometricChanged(!preferences.biometricUnlockEnabled) },
                    trailingContent = {
                        Switch(
                            checked = preferences.biometricUnlockEnabled,
                            onCheckedChange = onBiometricChanged
                        )
                    }
                )
            }
        }

        item {
            ClyroCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Discreet Vault entry button",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VaultEntryLocation.entries.forEach { location ->
                            FilterChip(
                                selected = preferences.vaultEntryLocation == location,
                                onClick = { onVaultEntryLocationSelected(location) },
                                label = { Text(location.label) }
                            )
                        }
                    }
                }
            }
        }

        item {
            ClyroCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Vault gesture shortcut",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Convenience shortcut opening the authentication gate.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VaultGestureShortcut.entries.forEach { shortcut ->
                            FilterChip(
                                selected = preferences.vaultGestureShortcut == shortcut,
                                onClick = { onVaultGestureShortcutSelected(shortcut) },
                                label = { Text(shortcut.label) }
                            )
                        }
                    }
                }
            }
        }

        item {
            ClyroSettingsRow(
                title = "Auto-lock on background",
                subtitle = "Lock Vault and wipe active session key when leaving app",
                icon = Icons.Outlined.Timer,
                onClick = { onAutoLockBackgroundChanged(!preferences.autoLockOnBackground) },
                trailingContent = {
                    Switch(
                        checked = preferences.autoLockOnBackground,
                        onCheckedChange = onAutoLockBackgroundChanged
                    )
                }
            )
        }

        item {
            val timeoutOptions = listOf(
                30 to "30s",
                60 to "1 min",
                300 to "5 min",
                900 to "15 min",
                0 to "Off"
            )
            ClyroCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Inactivity lock timeout",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        timeoutOptions.forEach { (seconds, label) ->
                            FilterChip(
                                selected = preferences.inactivityLockTimeoutSeconds == seconds,
                                onClick = { onInactivityTimeoutSelected(seconds) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        item {
            ClyroSettingsRow(
                title = "Block screenshots in Vault",
                subtitle = "Apply FLAG_SECURE to hide Vault screens from Recents and captures",
                icon = Icons.Outlined.ScreenshotMonitor,
                onClick = { onSecureScreenChanged(!preferences.secureScreenInVault) },
                trailingContent = {
                    Switch(
                        checked = preferences.secureScreenInVault,
                        onCheckedChange = onSecureScreenChanged
                    )
                }
            )
        }

        item {
            SettingsSectionLabel(title = "Privacy & About")
        }

        item {
            ClyroSettingsRow(
                title = "Offline-first & recovery notice",
                subtitle = "Zero network permissions or cloud accounts. If you forget your password/PIN without an encrypted backup, Vault data cannot be recovered.",
                icon = Icons.Outlined.Security
            )
        }

        item {
            ClyroSettingsRow(
                title = "CLYRO v${BuildConfig.VERSION_NAME}",
                subtitle = "Package ${BuildConfig.APPLICATION_ID} · GNU GPL-3.0",
                icon = Icons.Outlined.Info
            )
        }
    }
}

@Composable
private fun SettingsSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 6.dp)
    )
}
