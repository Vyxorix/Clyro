package com.vyxorix.clyro

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lock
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import android.net.Uri
import com.vyxorix.clyro.core.common.DefaultDispatcherProvider
import com.vyxorix.clyro.core.common.DispatcherProvider
import com.vyxorix.clyro.core.common.SystemTimeProvider
import com.vyxorix.clyro.core.common.TimeProvider
import com.vyxorix.clyro.core.navigation.ClyroRoute
import com.vyxorix.clyro.core.navigation.TopLevelDestination
import com.vyxorix.clyro.core.security.VaultSessionManager
import com.vyxorix.clyro.core.ui.ClyroBottomNavigationBar
import com.vyxorix.clyro.domain.model.CaptureSource
import com.vyxorix.clyro.domain.model.ClyroQuickAction
import com.vyxorix.clyro.domain.model.ContentType
import com.vyxorix.clyro.domain.model.NoteFormat
import com.vyxorix.clyro.domain.model.SharedIntakePayload
import com.vyxorix.clyro.domain.model.SharedTextPayload
import com.vyxorix.clyro.domain.model.UserPreferences
import com.vyxorix.clyro.domain.model.VaultEntryLocation
import com.vyxorix.clyro.domain.model.VaultGestureShortcut
import com.vyxorix.clyro.domain.model.VaultLockState
import com.vyxorix.clyro.domain.repository.AutomationRepository
import com.vyxorix.clyro.domain.repository.BackupRepository
import com.vyxorix.clyro.domain.repository.ClipboardRepository
import com.vyxorix.clyro.domain.repository.SearchRepository
import com.vyxorix.clyro.domain.repository.UserPreferencesRepository
import com.vyxorix.clyro.domain.repository.VaultRepository
import com.vyxorix.clyro.domain.repository.WorkspaceAttachmentRepository
import com.vyxorix.clyro.domain.repository.WorkspaceOrganizationRepository
import com.vyxorix.clyro.domain.repository.WorkspaceRepository
import com.vyxorix.clyro.feature.backup.BackupViewModel
import com.vyxorix.clyro.feature.clipboard.ClipboardScreen
import com.vyxorix.clyro.feature.clipboard.ClipboardViewModel
import com.vyxorix.clyro.feature.clipboard.ShareDestination
import com.vyxorix.clyro.feature.clipboard.ShareIntakeSheet
import com.vyxorix.clyro.platform.widget.ClyroWidgetUpdater
import com.vyxorix.clyro.feature.collections.CollectionsScreen
import com.vyxorix.clyro.feature.collections.CollectionsViewModel
import com.vyxorix.clyro.feature.home.HomeScreen
import com.vyxorix.clyro.feature.home.HomeViewModel
import com.vyxorix.clyro.feature.notes.NoteEditorScreen
import com.vyxorix.clyro.feature.notes.NoteEditorViewModel
import com.vyxorix.clyro.feature.search.SearchScreen
import com.vyxorix.clyro.feature.search.SearchViewModel
import com.vyxorix.clyro.feature.settings.SettingsScreen
import com.vyxorix.clyro.feature.settings.SettingsViewModel
import com.vyxorix.clyro.feature.tools.AutomationViewModel
import com.vyxorix.clyro.feature.tools.ToolsScreen
import com.vyxorix.clyro.feature.tools.ToolsViewModel
import com.vyxorix.clyro.feature.vault.VaultAuthGate
import com.vyxorix.clyro.feature.vault.VaultScreen
import com.vyxorix.clyro.feature.vault.VaultViewModel
import com.vyxorix.clyro.platform.clipboard.AndroidClipboardHelper
import com.vyxorix.clyro.platform.security.BiometricPromptHelper
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ClyroApp(
    workspaceRepository: WorkspaceRepository,
    clipboardRepository: ClipboardRepository,
    organizationRepository: WorkspaceOrganizationRepository,
    searchRepository: SearchRepository,
    automationRepository: AutomationRepository,
    vaultSessionManager: VaultSessionManager,
    vaultRepository: VaultRepository,
    preferencesRepository: UserPreferencesRepository,
    workspaceAttachmentRepository: WorkspaceAttachmentRepository? = null,
    backupRepository: BackupRepository? = null,
    timeProvider: TimeProvider = SystemTimeProvider(),
    dispatchers: DispatcherProvider = DefaultDispatcherProvider(),
    pendingSharedText: SharedTextPayload? = null,
    onSharedTextConsumed: () -> Unit = {},
    pendingSharedIntake: SharedIntakePayload? = null,
    onSharedIntakeConsumed: () -> Unit = {},
    pendingQuickAction: ClyroQuickAction? = null,
    onQuickActionConsumed: () -> Unit = {},
    pendingOpenItem: WidgetItemOpenRequest? = null,
    onOpenItemConsumed: () -> Unit = {},
    onSecureWindowRequiredChanged: (Boolean) -> Unit = {},
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val scope = rememberCoroutineScope()

    val preferences by preferencesRepository.userPreferences
        .collectAsStateWithLifecycle(initialValue = UserPreferences())

    val vaultViewModel: VaultViewModel = viewModel(
        factory = VaultViewModel.Factory(
            sessionManager = vaultSessionManager,
            vaultRepository = vaultRepository,
            organizationRepository = organizationRepository,
            preferencesRepository = preferencesRepository,
            dispatchers = dispatchers
        )
    )
    val vaultState by vaultViewModel.uiState.collectAsStateWithLifecycle()
    val encryptedVaultCount by vaultRepository.observeEncryptedCount()
        .collectAsStateWithLifecycle(initialValue = 0)

    val snackbarHostState = remember { SnackbarHostState() }
    var openManualCaptureOnClipboard by remember { mutableStateOf(false) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isSettingsRoute = currentDestination?.hasRoute(ClyroRoute.Settings::class) == true
    val isVaultRoute = currentDestination?.hasRoute(ClyroRoute.Vault::class) == true
    val isNoteEditorRoute = currentDestination?.hasRoute(ClyroRoute.NoteEditor::class) == true

    val appLockedByGate = preferences.appLockEnabled && vaultState.lockState != VaultLockState.UNLOCKED
    LaunchedEffect(appLockedByGate, isVaultRoute, preferences.secureScreenInVault) {
        onSecureWindowRequiredChanged(appLockedByGate || (isVaultRoute && preferences.secureScreenInVault))
    }

    if (appLockedByGate) {
        val biometricReady = activity != null &&
            preferences.biometricUnlockEnabled &&
            vaultState.hasBiometricKeyWrapped &&
            BiometricPromptHelper.isStrongBiometricAvailable(context)

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            VaultAuthGate(
                title = "CLYRO Locked",
                subtitle = "Authenticate to unlock CLYRO and access your workspace.",
                lockState = vaultState.lockState,
                authError = vaultState.authError,
                isBusy = vaultState.isBusy,
                showBiometricButton = biometricReady,
                onSetupCredential = vaultViewModel::setupCredential,
                onUnlockWithPassword = vaultViewModel::unlockWithPassword,
                onUnlockWithBiometrics = {
                    val cipher = vaultViewModel.prepareBiometricUnlockCipher()
                    if (activity != null && cipher != null) {
                        BiometricPromptHelper.authenticateWithCipher(
                            activity = activity,
                            title = "Unlock CLYRO",
                            subtitle = "Verify biometrics to unlock",
                            cipher = cipher,
                            onSuccess = vaultViewModel::completeBiometricUnlock,
                            onFailure = { msg -> vaultViewModel.notifyMessage(msg) }
                        )
                    }
                }
            )
        }
        return
    }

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

    val openVault: () -> Unit = remember(navController) {
        {
            navController.navigate(ClyroRoute.Vault) {
                launchSingleTop = true
            }
        }
    }

    val openNoteEditor: (String?, ContentType, String?) -> Unit = remember(navController) {
        { itemId, contentType, collectionId ->
            navController.navigate(
                ClyroRoute.NoteEditor(
                    itemId = itemId,
                    initialContentType = contentType.name,
                    initialCollectionId = collectionId
                )
            ) {
                launchSingleTop = true
            }
        }
    }

    val showAppSnackbar: suspend (String, String?, (() -> Unit)?) -> Unit = remember(snackbarHostState) {
        { message, actionLabel, onAction ->
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onAction?.invoke()
            }
        }
    }

    LaunchedEffect(pendingSharedText) {
        if (pendingSharedText != null) {
            navigateToTopLevel(ClyroRoute.Clipboard)
        }
    }

    LaunchedEffect(pendingQuickAction) {
        val action = pendingQuickAction ?: return@LaunchedEffect
        when (action) {
            ClyroQuickAction.QUICK_CAPTURE -> {
                openManualCaptureOnClipboard = true
                navigateToTopLevel(ClyroRoute.Clipboard)
            }
            ClyroQuickAction.NEW_NOTE -> openNoteEditor(null, ContentType.NOTE, null)
            ClyroQuickAction.OPEN_SEARCH -> navigateToTopLevel(ClyroRoute.Search)
            ClyroQuickAction.OPEN_TOOLS -> navigateToTopLevel(ClyroRoute.Tools)
            ClyroQuickAction.OPEN_BACKUP -> openSettings()
        }
        onQuickActionConsumed()
    }

    LaunchedEffect(pendingOpenItem) {
        val req = pendingOpenItem ?: return@LaunchedEffect
        val contentType = runCatching { ContentType.valueOf(req.contentTypeName) }
            .getOrDefault(ContentType.NOTE)
        if (contentType == ContentType.CLIPBOARD) {
            navigateToTopLevel(ClyroRoute.Clipboard)
        } else {
            openNoteEditor(req.itemId, contentType, req.collectionId)
        }
        onOpenItemConsumed()
    }

    val collectionsForShare by organizationRepository.observeCollectionSummaries()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var waitingForVaultUnlock by remember(pendingSharedIntake) { mutableStateOf(false) }

    LaunchedEffect(vaultState.lockState, waitingForVaultUnlock) {
        if (waitingForVaultUnlock && vaultState.lockState == VaultLockState.UNLOCKED) {
            waitingForVaultUnlock = false
        }
    }

    if (pendingSharedIntake != null && !waitingForVaultUnlock) {
        ShareIntakeSheet(
            payload = pendingSharedIntake,
            collections = collectionsForShare.map { it.collection },
            vaultUnlocked = vaultState.lockState == VaultLockState.UNLOCKED,
            onSave = { destination, title, text, collectionId, saveAsUrl ->
                if (destination == ShareDestination.PRIVATE_VAULT &&
                    vaultState.lockState != VaultLockState.UNLOCKED
                ) {
                    waitingForVaultUnlock = true
                    openVault()
                    scope.launch {
                        snackbarHostState.showSnackbar("Unlock Private Vault to finish saving")
                    }
                    return@ShareIntakeSheet
                }
                scope.launch {
                    runCatching {
                        when (destination) {
                            ShareDestination.CLIPBOARD -> {
                                clipboardRepository.captureText(
                                    text = text,
                                    title = title.ifBlank { null },
                                    source = CaptureSource.SHARE_SHEET,
                                    retentionDays = preferences.clipboardRetentionDays
                                )
                            }
                            ShareDestination.WORKSPACE_NOTE -> {
                                val resolvedType = if (saveAsUrl && pendingSharedIntake.files.isEmpty()) {
                                    ContentType.URL
                                } else {
                                    ContentType.NOTE
                                }
                                if (text.isNotBlank()) {
                                    val savedId = organizationRepository.saveNoteOrSnippet(
                                        id = null,
                                        title = title,
                                        content = text,
                                        contentType = resolvedType,
                                        contentFormat = NoteFormat.PLAIN,
                                        languageLabel = null,
                                        collectionId = collectionId,
                                        tagNames = emptyList()
                                    )
                                    for (file in pendingSharedIntake.files) {
                                        val uri = Uri.parse(file.uriString)
                                        val bytes = withContext(dispatchers.io) {
                                            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                        }
                                        if (bytes != null) {
                                            workspaceAttachmentRepository?.attachBytesToItem(
                                                itemId = savedId,
                                                fileName = file.fileName,
                                                mimeType = file.mimeType,
                                                bytes = bytes
                                            )
                                        }
                                    }
                                } else {
                                    for (file in pendingSharedIntake.files) {
                                        val uri = Uri.parse(file.uriString)
                                        val bytes = withContext(dispatchers.io) {
                                            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                        }
                                        if (bytes != null) {
                                            workspaceAttachmentRepository?.saveSharedFileAsNewItem(
                                                title = title.ifBlank { null },
                                                fileName = file.fileName,
                                                mimeType = file.mimeType,
                                                bytes = bytes,
                                                collectionId = collectionId
                                            )
                                        }
                                    }
                                }
                            }
                            ShareDestination.PRIVATE_VAULT -> {
                                if (text.isNotBlank()) {
                                    vaultRepository.saveVaultItem(
                                        id = null,
                                        title = title,
                                        textContent = text,
                                        contentType = if (saveAsUrl) ContentType.URL else ContentType.NOTE,
                                        contentFormat = NoteFormat.PLAIN,
                                        languageLabel = null,
                                        pinned = false
                                    )
                                }
                                for (file in pendingSharedIntake.files) {
                                    val uri = Uri.parse(file.uriString)
                                    val bytes = withContext(dispatchers.io) {
                                        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                    }
                                    if (bytes != null) {
                                        vaultRepository.importVaultAttachment(
                                            fileName = file.fileName,
                                            mimeType = file.mimeType,
                                            bytes = bytes,
                                            title = title.ifBlank { file.fileName }
                                        )
                                    }
                                }
                            }
                        }
                    }.onSuccess {
                        onSharedIntakeConsumed()
                        ClyroWidgetUpdater.refresh(context)
                        snackbarHostState.showSnackbar("Saved shared content to ${destination.label}")
                    }.onFailure { err ->
                        snackbarHostState.showSnackbar(err.message ?: "Unable to save shared content")
                    }
                }
            },
            onDismiss = onSharedIntakeConsumed
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (!isNoteEditorRoute) {
                val titleInteraction = remember { MutableInteractionSource() }
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        val titleText = when {
                            isSettingsRoute -> "Settings"
                            isVaultRoute -> "Private Vault"
                            activeTopLevel == TopLevelDestination.HOME -> "CLYRO"
                            else -> activeTopLevel.label
                        }
                        val gestureModifier = when {
                            isVaultRoute -> Modifier
                            preferences.vaultGestureShortcut == VaultGestureShortcut.DOUBLE_TAP_TITLE ->
                                Modifier.combinedClickable(
                                    interactionSource = titleInteraction,
                                    indication = null,
                                    onClick = {},
                                    onDoubleClick = openVault
                                )
                            preferences.vaultGestureShortcut == VaultGestureShortcut.LONG_PRESS_TITLE ->
                                Modifier.combinedClickable(
                                    interactionSource = titleInteraction,
                                    indication = null,
                                    onClick = {},
                                    onLongClick = openVault
                                )
                            else -> Modifier
                        }
                        Text(
                            text = titleText,
                            modifier = gestureModifier
                        )
                    },
                    navigationIcon = {
                        if (isSettingsRoute || isVaultRoute) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = "Navigate back"
                                )
                            }
                        }
                    },
                    actions = {
                        if (!isSettingsRoute && !isVaultRoute &&
                            preferences.vaultEntryLocation == VaultEntryLocation.TOP_BAR_DISCREET
                        ) {
                            IconButton(onClick = openVault) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = "Open Private Vault",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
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
            }
        },
        bottomBar = {
            if (!isSettingsRoute && !isNoteEditorRoute && !isVaultRoute) {
                ClyroBottomNavigationBar(
                    destinations = TopLevelDestination.entries,
                    activeDestination = activeTopLevel,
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
            enterTransition = { fadeIn(animationSpec = tween(90)) },
            exitTransition = { fadeOut(animationSpec = tween(90)) },
            popEnterTransition = { fadeIn(animationSpec = tween(90)) },
            popExitTransition = { fadeOut(animationSpec = tween(90)) },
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
                    onCreateNote = { openNoteEditor(null, ContentType.NOTE, null) },
                    onOpenClipboard = { navigateToTopLevel(ClyroRoute.Clipboard) },
                    onOpenCollections = { navigateToTopLevel(ClyroRoute.Collections) },
                    onItemClick = { item ->
                        if (item.contentType == ContentType.CLIPBOARD) {
                            navigateToTopLevel(ClyroRoute.Clipboard)
                        } else {
                            openNoteEditor(item.id, item.contentType, item.collectionId)
                        }
                    },
                    onCopyItem = { item ->
                        if (AndroidClipboardHelper.copyText(context, item.title, item.textContent)) {
                            scope.launch { snackbarHostState.showSnackbar("Copied to clipboard") }
                        }
                    }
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
                    onShowSnackbar = showAppSnackbar
                )
            }

            composable<ClyroRoute.Collections> {
                val collectionsViewModel: CollectionsViewModel = viewModel(
                    factory = CollectionsViewModel.Factory(
                        organizationRepository = organizationRepository,
                        preferencesRepository = preferencesRepository
                    )
                )
                CollectionsScreen(
                    viewModel = collectionsViewModel,
                    onCreateNote = { collectionId ->
                        openNoteEditor(null, ContentType.NOTE, collectionId)
                    },
                    onCreateSnippet = { collectionId ->
                        openNoteEditor(null, ContentType.CODE_SNIPPET, collectionId)
                    },
                    onOpenItem = { entry ->
                        if (entry.item.contentType == ContentType.CLIPBOARD) {
                            navigateToTopLevel(ClyroRoute.Clipboard)
                        } else {
                            openNoteEditor(
                                entry.item.id,
                                entry.item.contentType,
                                entry.item.collectionId
                            )
                        }
                    },
                    onShowSnackbar = showAppSnackbar
                )
            }

            composable<ClyroRoute.Tools> {
                val toolsViewModel: ToolsViewModel = viewModel(
                    factory = ToolsViewModel.Factory(
                        organizationRepository = organizationRepository,
                        dispatchers = dispatchers
                    )
                )
                val automationViewModel: AutomationViewModel = viewModel(
                    factory = AutomationViewModel.Factory(
                        automationRepository = automationRepository,
                        organizationRepository = organizationRepository
                    )
                )
                ToolsScreen(
                    viewModel = toolsViewModel,
                    automationViewModel = automationViewModel,
                    onShowSnackbar = showAppSnackbar
                )
            }

            composable<ClyroRoute.Search> {
                val searchViewModel: SearchViewModel = viewModel(
                    factory = SearchViewModel.Factory(
                        searchRepository = searchRepository,
                        preferencesRepository = preferencesRepository
                    )
                )
                SearchScreen(
                    viewModel = searchViewModel,
                    onOpenNoteItem = { entry ->
                        openNoteEditor(
                            entry.item.id,
                            entry.item.contentType,
                            entry.item.collectionId
                        )
                    },
                    onOpenClipboardTab = { navigateToTopLevel(ClyroRoute.Clipboard) },
                    onOpenSettings = openSettings,
                    onShowSnackbar = showAppSnackbar
                )
            }

            composable<ClyroRoute.Vault> {
                VaultScreen(
                    viewModel = vaultViewModel,
                    onShowSnackbar = showAppSnackbar
                )
            }

            composable<ClyroRoute.Settings> {
                val settingsViewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.Factory(preferencesRepository)
                )
                val backupViewModel: BackupViewModel? = backupRepository?.let { repo ->
                    viewModel(
                        factory = BackupViewModel.Factory(
                            backupRepository = repo,
                            preferencesRepository = preferencesRepository,
                            timeProvider = timeProvider,
                            dispatchers = dispatchers
                        )
                    )
                }
                val biometricSupported = remember(context) {
                    BiometricPromptHelper.isStrongBiometricAvailable(context)
                }
                SettingsScreen(
                    viewModel = settingsViewModel,
                    backupViewModel = backupViewModel,
                    isVaultConfigured = vaultState.lockState != VaultLockState.UNCONFIGURED,
                    isVaultUnlocked = vaultState.lockState == VaultLockState.UNLOCKED,
                    vaultItemCount = encryptedVaultCount,
                    biometricSupported = biometricSupported,
                    onOpenVault = openVault,
                    onEnableBiometric = {
                        if (vaultState.lockState != VaultLockState.UNLOCKED) {
                            scope.launch {
                                snackbarHostState.showSnackbar("Unlock Vault first to enroll biometrics")
                            }
                            openVault()
                        } else {
                            val cipher = vaultViewModel.prepareBiometricEnrollmentCipher()
                            if (activity != null && cipher != null) {
                                BiometricPromptHelper.authenticateWithCipher(
                                    activity = activity,
                                    title = "Enable Biometric Unlock",
                                    subtitle = "Confirm biometrics to protect your Vault key",
                                    cipher = cipher,
                                    onSuccess = vaultViewModel::completeBiometricEnrollment,
                                    onFailure = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Biometric hardware unavailable")
                                }
                            }
                        }
                    },
                    onDisableBiometric = { vaultSessionManager.disableBiometricWrap() },
                    onChangeCredential = { cur, next, confirm ->
                        vaultViewModel.changeCredential(cur, next, confirm)
                    },
                    onRequireVaultSetupMessage = {
                        scope.launch {
                            snackbarHostState.showSnackbar("Create a Vault password or PIN first")
                        }
                    },
                    onShowSnackbar = showAppSnackbar,
                    onRefreshWidgets = { ClyroWidgetUpdater.refresh(context) }
                )
            }

            composable<ClyroRoute.NoteEditor> { backStackEntry ->
                val route = backStackEntry.toRoute<ClyroRoute.NoteEditor>()
                val initialType = runCatching {
                    ContentType.valueOf(route.initialContentType)
                }.getOrDefault(ContentType.NOTE)

                val editorViewModel: NoteEditorViewModel = viewModel(
                    factory = NoteEditorViewModel.Factory(
                        itemId = route.itemId,
                        initialContentType = initialType,
                        initialCollectionId = route.initialCollectionId,
                        organizationRepository = organizationRepository,
                        clipboardRepository = clipboardRepository,
                        attachmentRepository = workspaceAttachmentRepository
                    )
                )
                NoteEditorScreen(
                    viewModel = editorViewModel,
                    onNavigateBack = {
                        ClyroWidgetUpdater.refresh(context)
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
