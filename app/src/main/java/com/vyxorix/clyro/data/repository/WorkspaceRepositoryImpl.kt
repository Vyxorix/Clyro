package com.vyxorix.clyro.data.repository

import com.vyxorix.clyro.core.database.dao.CollectionDao
import com.vyxorix.clyro.core.database.dao.ContentItemDao
import com.vyxorix.clyro.core.database.dao.TagDao
import com.vyxorix.clyro.data.local.toDomain
import com.vyxorix.clyro.domain.model.DashboardSummary
import com.vyxorix.clyro.domain.repository.WorkspaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Room-backed implementation of [WorkspaceRepository].
 */
class WorkspaceRepositoryImpl(
    private val contentItemDao: ContentItemDao,
    private val collectionDao: CollectionDao,
    private val tagDao: TagDao
) : WorkspaceRepository {

    override fun observeDashboardSummary(limit: Int): Flow<DashboardSummary> {
        val countsFlow = combine(
            contentItemDao.observeActiveCount(),
            collectionDao.observeCount(),
            tagDao.observeCount()
        ) { activeItems, collections, tags ->
            Triple(activeItems, collections, tags)
        }

        return combine(
            countsFlow,
            contentItemDao.observePinnedItems(limit),
            contentItemDao.observeRecentItems(limit),
            collectionDao.observeFavoriteCollections(limit)
        ) { counts, pinned, recent, favoriteCollections ->
            DashboardSummary(
                totalActiveItems = counts.first,
                totalCollections = counts.second,
                totalTags = counts.third,
                pinnedItems = pinned.map { it.toDomain() },
                recentItems = recent.map { it.toDomain() },
                favoriteCollections = favoriteCollections.map { it.toDomain() }
            )
        }
    }

    override fun observeActiveItemCount(): Flow<Int> = contentItemDao.observeActiveCount()

    override fun observeCollectionCount(): Flow<Int> = collectionDao.observeCount()
}
