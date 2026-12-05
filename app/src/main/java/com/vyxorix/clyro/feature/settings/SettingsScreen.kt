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
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    when (val current = state) {
        UiState.Loading -> ClyroLoadingState(label = "Loading settings…", modifier = modifier)
        is UiState.Error -> ClyroErrorState(message = current.message, modifier = modifier)
        is UiState.Ready -> SettingsContent(
            preferences = current.data,
            onThemeSelected = viewModel::updateThemeMode,
            onSortOrderSelected = viewModel::updateDefaultSortOrder,
            onRetentionSelected = viewModel::updateClipboardRetentionDays,
            onCompactViewChanged = viewModel::updateCompactView,
            onShowPinnedChanged = viewModel::updateShowPinnedSection,
            onShowRecentChanged = viewModel::updateShowRecentSection,
            onSearchHistoryChanged = viewModel::updateSearchHistoryEnabled,
            modifier = modifier
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsContent(
    preferences: UserPreferences,
    onThemeSelected: (ThemeMode) -> Unit,
    onSortOrderSelected: (SortOrder) -> Unit,
    onRetentionSelected: (Int) -> Unit,
    onCompactViewChanged: (Boolean) -> Unit,
    onShowPinnedChanged: (Boolean) -> Unit,
    onShowRecentChanged: (Boolean) -> Unit,
    onSearchHistoryChanged: (Boolean) -> Unit,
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
            SettingsSectionLabel(title = "Privacy & About")
        }

        item {
            ClyroSettingsRow(
                title = "Offline-first & private",
                subtitle = "Zero network permissions, no telemetry, local Room + DataStore storage",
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
