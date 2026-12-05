package com.vyxorix.clyro.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vyxorix.clyro.core.common.UiState
import com.vyxorix.clyro.core.ui.ClyroCard
import com.vyxorix.clyro.core.ui.ClyroCollectionCard
import com.vyxorix.clyro.core.ui.ClyroContentCard
import com.vyxorix.clyro.core.ui.ClyroEmptyState
import com.vyxorix.clyro.core.ui.ClyroErrorState
import com.vyxorix.clyro.core.ui.ClyroLoadingState
import com.vyxorix.clyro.core.ui.ClyroSearchBar

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onSearchClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCollections: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    when (val current = state) {
        UiState.Loading -> ClyroLoadingState(modifier = modifier)
        is UiState.Error -> ClyroErrorState(message = current.message, modifier = modifier)
        is UiState.Ready -> HomeContent(
            data = current.data,
            onSearchClick = onSearchClick,
            onOpenSettings = onOpenSettings,
            onOpenCollections = onOpenCollections,
            modifier = modifier
        )
    }
}

@Composable
private fun HomeContent(
    data: HomeUiData,
    onSearchClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCollections: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = data.summary
    val prefs = data.preferences
    val hasWorkspaceData = summary.totalActiveItems > 0 || summary.totalCollections > 0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ClyroSearchBar(
                placeholder = "Search workspace…",
                onClick = onSearchClick
            )
        }

        item {
            WorkspaceOverviewCard(
                activeItems = summary.totalActiveItems,
                collections = summary.totalCollections,
                tags = summary.totalTags
            )
        }

        if (!hasWorkspaceData) {
            item {
                ClyroEmptyState(
                    icon = Icons.Outlined.DashboardCustomize,
                    title = "Your offline workspace is ready",
                    description = "CLYRO stores everything locally on your device. Customize your theme and dashboard sections in Settings while workspace modules are brought online.",
                    fillHeight = false,
                    primaryActionLabel = "Customize in Settings",
                    onPrimaryAction = onOpenSettings,
                    secondaryActionLabel = "View Collections",
                    onSecondaryAction = onOpenCollections,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            if (prefs.showPinnedSectionOnHome && summary.pinnedItems.isNotEmpty()) {
                item {
                    SectionHeader(title = "Pinned")
                }
                items(summary.pinnedItems, key = { "pinned_${it.id}" }) { item ->
                    ClyroContentCard(
                        item = item,
                        compact = prefs.compactViewEnabled
                    )
                }
            }

            if (prefs.showRecentSectionOnHome && summary.recentItems.isNotEmpty()) {
                item {
                    SectionHeader(title = "Recent items")
                }
                items(summary.recentItems, key = { "recent_${it.id}" }) { item ->
                    ClyroContentCard(
                        item = item,
                        compact = prefs.compactViewEnabled
                    )
                }
            }

            if (summary.favoriteCollections.isNotEmpty()) {
                item {
                    SectionHeader(title = "Favorite collections")
                }
                items(summary.favoriteCollections, key = { "collection_${it.id}" }) { collection ->
                    ClyroCollectionCard(collection = collection)
                }
            }
        }
    }
}

@Composable
private fun WorkspaceOverviewCard(
    activeItems: Int,
    collections: Int,
    tags: Int
) {
    ClyroCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Workspace Overview",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricTile(label = "Items", value = activeItems.toString())
                MetricTile(label = "Collections", value = collections.toString())
                MetricTile(label = "Tags", value = tags.toString())
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String
) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 4.dp)
    )
}
