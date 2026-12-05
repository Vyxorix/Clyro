package com.vyxorix.clyro.core.datastore

import android.app.Application
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.vyxorix.clyro.domain.model.SortOrder
import com.vyxorix.clyro.domain.model.ThemeMode
import com.vyxorix.clyro.domain.model.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class UserPreferencesDataStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun defaultsAreLoadedWhenStoreIsEmpty() = runTest {
        val file = tempFolder.newFile("prefs_default.preferences_pb")
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val dataStore = PreferenceDataStoreFactory.create(scope = scope) { file }
        val prefs = UserPreferencesDataStore(dataStore)

        val current = prefs.preferences.first()
        assertEquals(ThemeMode.SYSTEM, current.themeMode)
        assertEquals(SortOrder.UPDATED_DESC, current.defaultSortOrder)
        assertEquals(UserPreferences.DEFAULT_CLIPBOARD_RETENTION_DAYS, current.clipboardRetentionDays)
        assertFalse(current.compactViewEnabled)
        assertTrue(current.showPinnedSectionOnHome)
        assertTrue(current.showRecentSectionOnHome)
        assertTrue(current.searchHistoryEnabled)

        scope.cancel()
    }

    @Test
    fun preferencesPersistAcrossDataStoreInstances() = runTest {
        val file = tempFolder.newFile("prefs_persist.preferences_pb")

        val scope1 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store1 = UserPreferencesDataStore(
            PreferenceDataStoreFactory.create(scope = scope1) { file }
        )
        store1.setThemeMode(ThemeMode.DARK)
        store1.setDefaultSortOrder(SortOrder.TITLE_ASC)
        store1.setClipboardRetentionDays(UserPreferences.RETENTION_FOREVER_DAYS)
        store1.setCompactViewEnabled(true)
        store1.setShowPinnedSectionOnHome(false)
        store1.setShowRecentSectionOnHome(false)
        store1.setSearchHistoryEnabled(false)
        scope1.cancel()

        val scope2 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store2 = UserPreferencesDataStore(
            PreferenceDataStoreFactory.create(scope = scope2) { file }
        )
        val reloaded = store2.preferences.first()
        assertEquals(ThemeMode.DARK, reloaded.themeMode)
        assertEquals(SortOrder.TITLE_ASC, reloaded.defaultSortOrder)
        assertEquals(UserPreferences.RETENTION_FOREVER_DAYS, reloaded.clipboardRetentionDays)
        assertTrue(reloaded.compactViewEnabled)
        assertFalse(reloaded.showPinnedSectionOnHome)
        assertFalse(reloaded.showRecentSectionOnHome)
        assertFalse(reloaded.searchHistoryEnabled)
        scope2.cancel()
    }
}
