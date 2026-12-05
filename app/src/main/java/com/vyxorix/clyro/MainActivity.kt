package com.vyxorix.clyro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vyxorix.clyro.core.designsystem.ClyroTheme
import com.vyxorix.clyro.domain.model.UserPreferences

/**
 * Single-activity host for CLYRO.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as ClyroApplication).appContainer

        setContent {
            val preferences by container.userPreferencesRepository.userPreferences
                .collectAsStateWithLifecycle(initialValue = UserPreferences())

            ClyroTheme(themeMode = preferences.themeMode) {
                ClyroApp(
                    workspaceRepository = container.workspaceRepository,
                    preferencesRepository = container.userPreferencesRepository
                )
            }
        }
    }
}
