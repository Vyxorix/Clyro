package com.vyxorix.clyro

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vyxorix.clyro.core.navigation.ClyroRoute
import com.vyxorix.clyro.core.navigation.TopLevelDestination
import com.vyxorix.clyro.domain.model.UserPreferences
import com.vyxorix.clyro.domain.repository.UserPreferencesRepository
import com.vyxorix.clyro.domain.repository.WorkspaceRepository
import com.vyxorix.clyro.feature.home.HomeScreen
import com.vyxorix.clyro.feature.home.HomeViewModel
import com.vyxorix.clyro.feature.settings.SettingsScreen
import com.vyxorix.clyro.feature.settings.SettingsViewModel
import com.vyxorix.clyro.feature.shells.ClipboardShellScreen
import com.vyxorix.clyro.feature.shells.CollectionsShellScreen
import com.vyxorix.clyro.feature.shells.SearchShellScreen
import com.vyxorix.clyro.feature.shells.ToolsShellScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClyroApp(
    workspaceRepository: WorkspaceRepository,
    preferencesRepository: UserPreferencesRepository,
    navController: NavHostController = rememberNavController()
) {
    val preferences by preferencesRepository.userPreferences
        .collectAsStateWithLifecycle(initialValue = UserPreferences())
    val activeItemCount by workspaceRepository.observeActiveItemCount()
        .collectAsStateWithLifecycle(initialValue = 0)
    val collectionCount by workspaceRepository.observeCollectionCount()
        .collectAsStateWithLifecycle(initialValue = 0)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isSettingsRoute = currentDestination?.hasRoute(ClyroRoute.Settings::class) == true

    val activeTopLevel = TopLevelDestination.entries.firstOrNull { destination ->
        currentDestination?.hasRoute(destination.route::class) == true
    } ?: TopLevelDestination.HOME

    val navigateToTopLevel: (ClyroRoute) -> Unit = remember(navController) {
        { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val openSettings: () -> Unit = remember(navController) {
        {
            navController.navigate(ClyroRoute.Settings) {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    val titleText = when {
                        isSettingsRoute -> "Settings"
                        activeTopLevel == TopLevelDestination.HOME -> "CLYRO"
                        else -> activeTopLevel.label
                    }
                    Text(text = titleText)
                },
                navigationIcon = {
                    if (isSettingsRoute) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Navigate back"
                            )
                        }
                    }
                },
                actions = {
                    if (!isSettingsRoute) {
                        IconButton(onClick = openSettings) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Open settings"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (!isSettingsRoute) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    TopLevelDestination.entries.forEach { destination ->
                        val selected = currentDestination?.hasRoute(destination.route::class) == true ||
                            (currentDestination == null && destination == TopLevelDestination.HOME)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTopLevel(destination.route) },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.contentDescription
                                )
                            },
                            label = { Text(text = destination.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ClyroRoute.Home,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable<ClyroRoute.Home> {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = HomeViewModel.Factory(
                        workspaceRepository = workspaceRepository,
                        preferencesRepository = preferencesRepository
                    )
                )
                HomeScreen(
                    viewModel = homeViewModel,
                    onSearchClick = { navigateToTopLevel(ClyroRoute.Search) },
                    onOpenSettings = openSettings,
                    onOpenCollections = { navigateToTopLevel(ClyroRoute.Collections) }
                )
            }

            composable<ClyroRoute.Clipboard> {
                ClipboardShellScreen(
                    retentionDays = preferences.clipboardRetentionDays,
                    onOpenSettings = openSettings,
                    onBackHome = { navigateToTopLevel(ClyroRoute.Home) }
                )
            }

            composable<ClyroRoute.Collections> {
                CollectionsShellScreen(
                    collectionCount = collectionCount,
                    onOpenSettings = openSettings,
                    onBackHome = { navigateToTopLevel(ClyroRoute.Home) }
                )
            }

            composable<ClyroRoute.Tools> {
                ToolsShellScreen(
                    onOpenSettings = openSettings,
                    onBackHome = { navigateToTopLevel(ClyroRoute.Home) }
                )
            }

            composable<ClyroRoute.Search> {
                SearchShellScreen(
                    activeItemCount = activeItemCount,
                    searchHistoryEnabled = preferences.searchHistoryEnabled,
                    onOpenSettings = openSettings,
                    onBackHome = { navigateToTopLevel(ClyroRoute.Home) }
                )
            }

            composable<ClyroRoute.Settings> {
                val settingsViewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.Factory(preferencesRepository)
                )
                SettingsScreen(viewModel = settingsViewModel)
            }
        }
    }
}
