package com.vyxorix.clyro

import android.content.Context
import com.vyxorix.clyro.core.common.DefaultDispatcherProvider
import com.vyxorix.clyro.core.common.DispatcherProvider
import com.vyxorix.clyro.core.database.ClyroDatabase
import com.vyxorix.clyro.core.datastore.UserPreferencesDataStore
import com.vyxorix.clyro.core.datastore.clyroPreferencesDataStore
import com.vyxorix.clyro.data.repository.UserPreferencesRepositoryImpl
import com.vyxorix.clyro.data.repository.WorkspaceRepositoryImpl
import com.vyxorix.clyro.domain.repository.UserPreferencesRepository
import com.vyxorix.clyro.domain.repository.WorkspaceRepository

/**
 * Manual dependency container for CLYRO.
 */
interface AppContainer {
    val dispatchers: DispatcherProvider
    val database: ClyroDatabase
    val userPreferencesRepository: UserPreferencesRepository
    val workspaceRepository: WorkspaceRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext = context.applicationContext

    override val dispatchers: DispatcherProvider by lazy {
        DefaultDispatcherProvider()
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
            tagDao = database.tagDao()
        )
    }
}
