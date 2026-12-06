package com.vyxorix.clyro.platform.backup

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.vyxorix.clyro.ClyroApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = ClyroApplication::class)
class ScheduledBackupWorkerTest {

    @Test
    fun workerFailsAndRecordsErrorWhenFolderUriIsMissing() = runTest {
        val appContext = ApplicationProvider.getApplicationContext<Context>()
        val app = appContext as ClyroApplication
        app.appContainer.userPreferencesRepository.setScheduledBackupDestination(null, null)

        val worker = TestListenableWorkerBuilder<ScheduledBackupWorker>(appContext).build()
        val result = worker.doWork()

        assertTrue(result is ListenableWorker.Result.Failure)
        val prefs = app.appContainer.userPreferencesRepository.userPreferences.first()
        assertFalse(prefs.lastBackupSucceeded)
        assertEquals("Failed: No backup folder configured.", prefs.lastBackupStatus)
    }

    @Test
    fun workerFailsAndRecordsErrorWhenSafPermissionRevoked() = runTest {
        val appContext = ApplicationProvider.getApplicationContext<Context>()
        val app = appContext as ClyroApplication
        app.appContainer.userPreferencesRepository.setScheduledBackupDestination(
            treeUri = "content://com.android.externalstorage.documents/tree/primary%3ABackups",
            displayLabel = "Backups"
        )

        val worker = TestListenableWorkerBuilder<ScheduledBackupWorker>(appContext).build()
        val result = worker.doWork()

        assertTrue(result is ListenableWorker.Result.Failure)
        val prefs = app.appContainer.userPreferencesRepository.userPreferences.first()
        assertFalse(prefs.lastBackupSucceeded)
        assertTrue(prefs.lastBackupStatus.contains("permission missing or revoked"))
    }
}
