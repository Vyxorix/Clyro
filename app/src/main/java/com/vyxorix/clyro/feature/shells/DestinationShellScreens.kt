package com.vyxorix.clyro.feature.shells

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vyxorix.clyro.core.ui.ClyroEmptyState

@Composable
fun ClipboardShellScreen(
    retentionDays: Int,
    onOpenSettings: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val retentionText = if (retentionDays == 0) "keep forever" else "$retentionDays-day retention"
    ClyroEmptyState(
        icon = Icons.Outlined.ContentPaste,
        title = "Clipboard workspace",
        description = "Foreground clipboard capture, Share Sheet intake, and history will be wired here next. Current retention policy: $retentionText.",
        primaryActionLabel = "Adjust in Settings",
        onPrimaryAction = onOpenSettings,
        secondaryActionLabel = "Back to Home",
        onSecondaryAction = onBackHome,
        modifier = modifier
    )
}

@Composable
fun CollectionsShellScreen(
    collectionCount: Int,
    onOpenSettings: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    ClyroEmptyState(
        icon = Icons.Outlined.Folder,
        title = "Collections & folders",
        description = "Currently $collectionCount collections stored locally. Nested folders, custom tags, and non-destructive organization arrive in Phase 3.",
        primaryActionLabel = "Open Settings",
        onPrimaryAction = onOpenSettings,
        secondaryActionLabel = "Back to Home",
        onSecondaryAction = onBackHome,
        modifier = modifier
    )
}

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
    onOpenSettings: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val historyStatus = if (searchHistoryEnabled) "enabled" else "disabled"
    ClyroEmptyState(
        icon = Icons.Outlined.Search,
        title = "Universal search",
        description = "Indexing $activeItemCount active workspace items locally (Vault items excluded). Search history is $historyStatus.",
        primaryActionLabel = "Search Preferences",
        onPrimaryAction = onOpenSettings,
        secondaryActionLabel = "Back to Home",
        onSecondaryAction = onBackHome,
        modifier = modifier
    )
}
