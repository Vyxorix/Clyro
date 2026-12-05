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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.vyxorix.clyro.core.ui.ClyroBottomNavigationBar
import com.vyxorix.clyro.domain.model.SharedTextPayload
import com.vyxorix.clyro.domain.model.UserPreferences
import com.vyxorix.clyro.domain.repository.ClipboardRepository
import com.vyxorix.clyro.domain.repository.UserPreferencesRepository
import com.vyxorix.clyro.domain.repository.WorkspaceRepository
import com.vyxorix.clyro.feature.clipboard.ClipboardScreen
import com.vyxorix.clyro.feature.clipboard.ClipboardViewModel
import com.vyxorix.clyro.feature.home.HomeScreen
import com.vyxorix.clyro.feature.home.HomeViewModel
import com.vyxorix.clyro.feature.settings.SettingsScreen
import com.vyxorix.clyro.feature.settings.SettingsViewModel
import com.vyxorix.clyro.feature.shells.CollectionsShellScreen
import com.vyxorix.clyro.feature.shells.SearchShellScreen
import com.vyxorix.clyro.feature.shells.ToolsShellScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClyroApp(
    workspaceRepository: WorkspaceRepository,
    clipboardRepository: ClipboardRepository,
    preferencesRepository: UserPreferencesRepository,
    pendingSharedText: SharedTextPayload? = null,
    onSharedTextConsumed: () -> Unit = {},
    navController: NavHostController = rememberNavController()
) {
    val preferences by preferencesRepository.userPreferences
        .collectAsStateWithLifecycle(initialValue = UserPreferences())
    val activeItemCount by workspaceRepository.observeActiveItemCount()
        .collectAsStateWithLifecycle(initialValue = 0)
    val collectionCount by workspaceRepository.observeCollectionCount()
        .collectAsStateWithLifecycle(initialValue = 0)

    val snackbarHostState = remember { SnackbarHostState() }
    var openManualCaptureOnClipboard by remember { mutableStateOf(false) }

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

    LaunchedEffect(pendingSharedText) {
        if (pendingSharedText != null) {
            navigateToTopLevel(ClyroRoute.Clipboard)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                ClyroBottomNavigationBar(
                    destinations = TopLevelDestination.entries,
                    isSelected = { destination ->
                        currentDestination?.hasRoute(destination.route::class) == true ||
                            (currentDestination == null && destination == TopLevelDestination.HOME)
                    },
                    onSelect = { destination ->
                        navigateToTopLevel(destination.route)
                    }
                )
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
                    onQuickCapture = {
                        openManualCaptureOnClipboard = true
                        navigateToTopLevel(ClyroRoute.Clipboard)
                    },
                    onOpenClipboard = { navigateToTopLevel(ClyroRoute.Clipboard) },
                    onOpenSettings = openSettings,
                    onItemClick = { navigateToTopLevel(ClyroRoute.Clipboard) }
                )
            }

            composable<ClyroRoute.Clipboard> {
                val clipboardViewModel: ClipboardViewModel = viewModel(
                    factory = ClipboardViewModel.Factory(
                        clipboardRepository = clipboardRepository,
                        preferencesRepository = preferencesRepository
                    )
                )
                ClipboardScreen(
                    viewModel = clipboardViewModel,
                    pendingSharedText = pendingSharedText,
                    onSharedTextConsumed = onSharedTextConsumed,
                    openManualCaptureSignal = openManualCaptureOnClipboard,
                    onManualCaptureConsumed = { openManualCaptureOnClipboard = false },
                    onShowSnackbar = { message, actionLabel, onAction ->
                        val result = snackbarHostState.showSnackbar(
                            message = message,
                            actionLabel = actionLabel,
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            onAction?.invoke()
                        }
                    }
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
                    onOpenClipboard = { navigateToTopLevel(ClyroRoute.Clipboard) },
                    onOpenSettings = openSettings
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
