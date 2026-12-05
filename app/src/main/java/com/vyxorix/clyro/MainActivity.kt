package com.vyxorix.clyro

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vyxorix.clyro.core.designsystem.ClyroTheme
import com.vyxorix.clyro.domain.model.SharedTextPayload
import com.vyxorix.clyro.domain.model.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Single-activity host for CLYRO, including Android Share Sheet text intake.
 */
class MainActivity : ComponentActivity() {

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
            val sharedPayload by pendingSharedText.collectAsStateWithLifecycle()

            ClyroTheme(themeMode = preferences.themeMode) {
                ClyroApp(
                    workspaceRepository = container.workspaceRepository,
                    clipboardRepository = container.clipboardRepository,
                    organizationRepository = container.organizationRepository,
                    searchRepository = container.searchRepository,
                    automationRepository = container.automationRepository,
                    preferencesRepository = container.userPreferencesRepository,
                    dispatchers = container.dispatchers,
                    pendingSharedText = sharedPayload,
                    onSharedTextConsumed = { pendingSharedText.value = null }
                )
            }
        }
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
