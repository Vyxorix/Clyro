package com.vyxorix.clyro

import android.content.Context
import com.vyxorix.clyro.core.common.DefaultDispatcherProvider
import com.vyxorix.clyro.core.common.DispatcherProvider
import com.vyxorix.clyro.core.common.SystemTimeProvider
import com.vyxorix.clyro.core.common.TimeProvider
import com.vyxorix.clyro.core.database.ClyroDatabase
import com.vyxorix.clyro.core.datastore.UserPreferencesDataStore
import com.vyxorix.clyro.core.datastore.clyroPreferencesDataStore
import com.vyxorix.clyro.core.security.AndroidKeystoreBiometricKeyManager
import com.vyxorix.clyro.core.security.FileSecurityMetadataStore
import com.vyxorix.clyro.core.security.VaultSessionManager
import com.vyxorix.clyro.data.repository.AutomationRepositoryImpl
import com.vyxorix.clyro.data.repository.ClipboardRepositoryImpl
import com.vyxorix.clyro.data.repository.SearchRepositoryImpl
import com.vyxorix.clyro.data.repository.UserPreferencesRepositoryImpl
import com.vyxorix.clyro.data.repository.VaultRepositoryImpl
import com.vyxorix.clyro.data.repository.WorkspaceOrganizationRepositoryImpl
import com.vyxorix.clyro.data.repository.WorkspaceRepositoryImpl
import com.vyxorix.clyro.domain.repository.AutomationRepository
import com.vyxorix.clyro.domain.repository.ClipboardRepository
import com.vyxorix.clyro.domain.repository.SearchRepository
import com.vyxorix.clyro.domain.repository.UserPreferencesRepository
import com.vyxorix.clyro.domain.repository.VaultRepository
import com.vyxorix.clyro.domain.repository.WorkspaceOrganizationRepository
import com.vyxorix.clyro.domain.repository.WorkspaceRepository
import java.io.File

/**
 * Manual dependency container for CLYRO.
 */
interface AppContainer {
    val dispatchers: DispatcherProvider
    val timeProvider: TimeProvider
    val database: ClyroDatabase
    val userPreferencesRepository: UserPreferencesRepository
    val workspaceRepository: WorkspaceRepository
    val clipboardRepository: ClipboardRepository
    val organizationRepository: WorkspaceOrganizationRepository
    val searchRepository: SearchRepository
    val automationRepository: AutomationRepository
    val vaultSessionManager: VaultSessionManager
    val vaultRepository: VaultRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext = context.applicationContext

    override val dispatchers: DispatcherProvider by lazy {
        DefaultDispatcherProvider()
    }

    override val timeProvider: TimeProvider by lazy {
        SystemTimeProvider()
    }

    override val database: ClyroDatabase by lazy {
        ClyroDatabase.create(appContext)
    }

    private val preferencesDataStore: UserPreferencesDataStore by lazy {
        UserPreferencesDataStore(appContext.clyroPreferencesDataStore)
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepositoryImpl(preferencesDataStore)
    }

    override val workspaceRepository: WorkspaceRepository by lazy {
        WorkspaceRepositoryImpl(
            contentItemDao = database.contentItemDao(),
            collectionDao = database.collectionDao(),
            tagDao = database.tagDao(),
            dispatchers = dispatchers
        )
    }

    override val clipboardRepository: ClipboardRepository by lazy {
        ClipboardRepositoryImpl(
            database = database,
            timeProvider = timeProvider,
            dispatchers = dispatchers
        )
    }

    override val organizationRepository: WorkspaceOrganizationRepository by lazy {
        WorkspaceOrganizationRepositoryImpl(
            database = database,
            timeProvider = timeProvider,
            dispatchers = dispatchers
        )
    }

    override val searchRepository: SearchRepository by lazy {
        SearchRepositoryImpl(
            database = database,
            timeProvider = timeProvider,
            dispatchers = dispatchers
        )
    }

    override val automationRepository: AutomationRepository by lazy {
        AutomationRepositoryImpl(
            database = database,
            timeProvider = timeProvider,
            dispatchers = dispatchers
        )
    }

    override val vaultSessionManager: VaultSessionManager by lazy {
        VaultSessionManager(
            metadataStore = FileSecurityMetadataStore(
                File(appContext.filesDir, "clyro_security/vault_metadata.json")
            ),
            biometricKeyManager = AndroidKeystoreBiometricKeyManager(),
            timeProvider = timeProvider
        )
    }

    override val vaultRepository: VaultRepository by lazy {
        VaultRepositoryImpl(
            database = database,
            sessionManager = vaultSessionManager,
            vaultBlobsDir = File(appContext.filesDir, "vault_blobs"),
            timeProvider = timeProvider,
            dispatchers = dispatchers
        )
    }
}
