package com.vyxorix.clyro.feature.shells

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vyxorix.clyro.core.ui.ClyroEmptyState

@Composable
fun ToolsShellScreen(
    onOpenSettings: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    ClyroEmptyState(
        icon = Icons.Outlined.Build,
        title = "Offline Text Toolkit",
        description = "JSON formatter, case converter, encoding, SHA-256, regex testing, and local workflows will be added in Phases 5 and 6.",
        primaryActionLabel = "Open Settings",
        onPrimaryAction = onOpenSettings,
        secondaryActionLabel = "Back to Home",
        onSecondaryAction = onBackHome,
        modifier = modifier
    )
}

@Composable
fun SearchShellScreen(
    activeItemCount: Int,
    searchHistoryEnabled: Boolean,
    onOpenClipboard: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val historyStatus = if (searchHistoryEnabled) "enabled" else "disabled"
    ClyroEmptyState(
        icon = Icons.Outlined.Search,
        title = "Universal search",
        description = "Indexing $activeItemCount active workspace items locally (Vault items excluded). Search history is $historyStatus. Universal search arrives in Phase 4.",
        primaryActionLabel = "Filter Clipboard",
        onPrimaryAction = onOpenClipboard,
        secondaryActionLabel = "Search Preferences",
        onSecondaryAction = onOpenSettings,
        modifier = modifier
    )
}
