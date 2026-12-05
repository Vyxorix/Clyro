package com.vyxorix.clyro

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vyxorix.clyro.core.designsystem.ClyroTheme
import com.vyxorix.clyro.domain.model.ThemeMode
import com.vyxorix.clyro.domain.model.UserPreferences
import com.vyxorix.clyro.feature.FakeUserPreferencesRepository
import com.vyxorix.clyro.feature.FakeWorkspaceRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class ClyroAppUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun navigationAcrossAllTabsAndSettingsThemeSelectionWorks() = runTest {
        val prefsRepo = FakeUserPreferencesRepository()
        val workspaceRepo = FakeWorkspaceRepository()

        composeRule.setContent {
            val prefs by prefsRepo.userPreferences
                .collectAsStateWithLifecycle(initialValue = UserPreferences())
            ClyroTheme(themeMode = prefs.themeMode) {
                ClyroApp(
                    workspaceRepository = workspaceRepo,
                    preferencesRepository = prefsRepo
                )
            }
        }

        // Home is displayed initially
        composeRule.onNodeWithText("Workspace Overview").assertIsDisplayed()

        // Navigate across bottom bar tabs
        composeRule.onNodeWithText("Clipboard").performClick()
        composeRule.onNodeWithText("Clipboard workspace").assertIsDisplayed()

        composeRule.onNodeWithText("Collections").performClick()
        composeRule.onNodeWithText("Collections & folders").assertIsDisplayed()

        composeRule.onNodeWithText("Tools").performClick()
        composeRule.onNodeWithText("Offline Text Toolkit").assertIsDisplayed()

        composeRule.onNodeWithText("Search").performClick()
        composeRule.onNodeWithText("Universal search").assertIsDisplayed()

        // Open Settings and change theme
        composeRule.onNodeWithContentDescription("Open settings").performClick()
        composeRule.onNodeWithText("Appearance").assertIsDisplayed()
        composeRule.onNodeWithText("Dark").performClick()

        assertEquals(ThemeMode.DARK, prefsRepo.userPreferences.first().themeMode)

        // Navigate back
        composeRule.onNodeWithContentDescription("Navigate back").performClick()
        composeRule.onNodeWithText("Universal search").assertIsDisplayed()
    }
}
