package com.vyxorix.clyro

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vyxorix.clyro.core.designsystem.ClyroTheme
import com.vyxorix.clyro.domain.model.SharedTextPayload
import com.vyxorix.clyro.domain.model.UserPreferences
import com.vyxorix.clyro.domain.model.VaultLockState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Single-activity host for CLYRO, managing Share Sheet intake, lifecycle auto-lock,
 * inactivity locking, and `FLAG_SECURE` screen protection.
 */
class MainActivity : FragmentActivity() {

    private val pendingSharedText = MutableStateFlow<SharedTextPayload?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (savedInstanceState == null) {
            extractSharedText(intent)?.let { payload ->
                pendingSharedText.value = payload
            }
        }

        val container = (application as ClyroApplication).appContainer

        setContent {
            val preferences by container.userPreferencesRepository.userPreferences
                .collectAsStateWithLifecycle(initialValue = UserPreferences())
            val lockState by container.vaultSessionManager.lockState
                .collectAsStateWithLifecycle()
            val sharedPayload by pendingSharedText.collectAsStateWithLifecycle()
            var secureWindowRequired by remember { mutableStateOf(false) }

            LaunchedEffect(secureWindowRequired) {
                if (secureWindowRequired) {
                    window.setFlags(
                        WindowManager.LayoutParams.FLAG_SECURE,
                        WindowManager.LayoutParams.FLAG_SECURE
                    )
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            DisposableEffect(preferences.autoLockOnBackground, preferences.inactivityLockTimeoutSeconds) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> {
                            container.vaultSessionManager.checkInactivityTimeout(
                                preferences.inactivityLockTimeoutSeconds
                            )
                        }
                        Lifecycle.Event.ON_STOP -> {
                            if (!isChangingConfigurations) {
                                container.vaultSessionManager.onAppBackgrounded(
                                    preferences.autoLockOnBackground
                                )
                            }
                        }
                        else -> Unit
                    }
                }
                lifecycle.addObserver(observer)
                onDispose { lifecycle.removeObserver(observer) }
            }

            LaunchedEffect(lockState, preferences.inactivityLockTimeoutSeconds) {
                if (lockState == VaultLockState.UNLOCKED && preferences.inactivityLockTimeoutSeconds > 0) {
                    while (true) {
                        delay(5_000L)
                        container.vaultSessionManager.checkInactivityTimeout(
                            preferences.inactivityLockTimeoutSeconds
                        )
                    }
                }
            }

            ClyroTheme(themeMode = preferences.themeMode) {
                ClyroApp(
                    workspaceRepository = container.workspaceRepository,
                    clipboardRepository = container.clipboardRepository,
                    organizationRepository = container.organizationRepository,
                    searchRepository = container.searchRepository,
                    automationRepository = container.automationRepository,
                    vaultSessionManager = container.vaultSessionManager,
                    vaultRepository = container.vaultRepository,
                    preferencesRepository = container.userPreferencesRepository,
                    dispatchers = container.dispatchers,
                    pendingSharedText = sharedPayload,
                    onSharedTextConsumed = { pendingSharedText.value = null },
                    onSecureWindowRequiredChanged = { required -> secureWindowRequired = required }
                )
            }
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        val container = (application as? ClyroApplication)?.appContainer
        container?.vaultSessionManager?.recordUserActivity()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractSharedText(intent)?.let { payload ->
            pendingSharedText.value = payload
        }
    }

    private fun extractSharedText(intent: Intent?): SharedTextPayload? {
        if (intent?.action != Intent.ACTION_SEND || intent.type != "text/plain") {
            return null
        }
        val text = intent.getStringExtra(Intent.EXTRA_TEXT)?.takeIf { it.isNotBlank() } ?: return null
        val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT)?.takeIf { it.isNotBlank() }
        return SharedTextPayload(text = text, title = subject)
    }
}
