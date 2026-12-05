package com.vyxorix.clyro.data.repository

import androidx.room.withTransaction
import com.vyxorix.clyro.core.common.TimeProvider
import com.vyxorix.clyro.core.database.ClyroDatabase
import com.vyxorix.clyro.core.database.entity.CollectionEntity
import com.vyxorix.clyro.core.database.entity.ContentItemEntity
import com.vyxorix.clyro.core.database.entity.ItemTagCrossRefEntity
import com.vyxorix.clyro.core.database.entity.TagEntity
import com.vyxorix.clyro.data.local.toClipboardEntry
import com.vyxorix.clyro.data.local.toDomain
import com.vyxorix.clyro.domain.model.CaptureResult
import com.vyxorix.clyro.domain.model.CaptureSource
import com.vyxorix.clyro.domain.model.ClipboardEntry
import com.vyxorix.clyro.domain.model.ClipboardFilter
import com.vyxorix.clyro.domain.model.ContentType
import com.vyxorix.clyro.domain.model.ProtectionScope
import com.vyxorix.clyro.domain.model.SortOrder
import com.vyxorix.clyro.domain.model.Tag
import com.vyxorix.clyro.domain.model.WorkspaceCollection
import com.vyxorix.clyro.domain.repository.ClipboardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

/**
 * Room-backed implementation of [ClipboardRepository] with duplicate detection,
 * atomic tag linking, retention enforcement, and recoverable Trash deletion.
 */
class ClipboardRepositoryImpl(
    private val database: ClyroDatabase,
    private val timeProvider: TimeProvider
) : ClipboardRepository {

    private val contentItemDao = database.contentItemDao()
    private val collectionDao = database.collectionDao()
    private val tagDao = database.tagDao()

    override fun observeEntries(
        filter: ClipboardFilter,
        query: String,
        sortOrder: SortOrder,
        collectionId: String?,
        tagId: String?
    ): Flow<List<ClipboardEntry>> {
        val normalizedQuery = query.trim().lowercase()
        return contentItemDao.observeAllClipboardWithDetails()
            .map { rows ->
                rows.asSequence()
                    .map { it.toClipboardEntry() }
                    .filter { entry -> matchesFilter(entry, filter) }
                    .filter { entry -> collectionId == null || entry.item.collectionId == collectionId }
                    .filter { entry -> tagId == null || entry.tags.any { it.id == tagId } }
                    .filter { entry -> matchesQuery(entry, normalizedQuery) }
                    .sortedWith(entryComparator(filter, sortOrder))
                    .toList()
            }
    }

    override fun observeCollections(): Flow<List<WorkspaceCollection>> =
        collectionDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeTags(): Flow<List<Tag>> =
        tagDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getEntryById(id: String): ClipboardEntry? =
        contentItemDao.getWithDetailsById(id)?.toClipboardEntry()

    override suspend fun captureText(
        text: String,
        title: String?,
        source: CaptureSource,
        collectionId: String?,
        tagNames: List<String>,
        retentionDays: Int,
        allowDuplicate: Boolean
    ): CaptureResult {
        if (text.isBlank()) return CaptureResult.EmptyInput

        val now = timeProvider.nowMillis()
        val resolvedTitle = resolveTitle(title, text)

        return database.withTransaction {
            if (!allowDuplicate) {
                val existing = contentItemDao.findActiveDuplicateClipboard(text)
                if (existing != null) {
                    val refreshedExpiry = computeExpiresAt(now, retentionDays, existing.pinned)
                    contentItemDao.touchItem(
                        id = existing.id,
                        now = now,
                        expiresAt = refreshedExpiry
                    )
                    if (collectionId != null && existing.collectionId == null) {
                        contentItemDao.updateItemContent(
                            id = existing.id,
                            title = existing.title,
                            textContent = existing.textContent,
                            collectionId = collectionId,
                            now = now
                        )
                    }
                    if (tagNames.isNotEmpty()) {
                        attachTags(itemId = existing.id, tagNames = tagNames, now = now, replaceExisting = false)
                    }
                    return@withTransaction CaptureResult.DuplicateUpdated(existing.id)
                }
            }

            val id = UUID.randomUUID().toString()
            val expiresAt = computeExpiresAt(now, retentionDays, pinned = false)
            contentItemDao.insert(
                ContentItemEntity(
                    id = id,
                    title = resolvedTitle,
                    contentType = ContentType.CLIPBOARD,
                    textContent = text,
                    source = source.storageValue,
                    collectionId = collectionId,
                    createdAt = now,
                    updatedAt = now,
                    lastAccessedAt = now,
                    pinned = false,
                    favorite = false,
                    archived = false,
                    expiresAt = expiresAt,
                    deletedAt = null,
                    protectionScope = ProtectionScope.STANDARD
                )
            )
            if (tagNames.isNotEmpty()) {
                attachTags(itemId = id, tagNames = tagNames, now = now, replaceExisting = true)
            }
            CaptureResult.Created(id)
        }
    }

    override suspend fun updateEntry(
        id: String,
        title: String,
        textContent: String,
        collectionId: String?,
        tagNames: List<String>
    ): Boolean {
        if (textContent.isBlank()) return false
        val now = timeProvider.nowMillis()
        val resolvedTitle = resolveTitle(title, textContent)

        return database.withTransaction {
            val updatedRows = contentItemDao.updateItemContent(
                id = id,
                title = resolvedTitle,
                textContent = textContent,
                collectionId = collectionId,
                now = now
            )
            if (updatedRows == 0) return@withTransaction false
            attachTags(itemId = id, tagNames = tagNames, now = now, replaceExisting = true)
            true
        }
    }

    override suspend fun setPinned(id: String, pinned: Boolean, retentionDays: Int) {
        val now = timeProvider.nowMillis()
        val item = contentItemDao.getById(id) ?: return
        val newExpiresAt = if (pinned) {
            null
        } else {
            computeExpiresAt(item.createdAt, retentionDays, pinned = false)
        }
        contentItemDao.updatePinned(id = id, pinned = pinned, expiresAt = newExpiresAt, now = now)
    }

    override suspend fun setFavorite(id: String, favorite: Boolean) {
        contentItemDao.updateFavorite(id = id, favorite = favorite, now = timeProvider.nowMillis())
    }

    override suspend fun setArchived(id: String, archived: Boolean) {
        contentItemDao.updateArchived(id = id, archived = archived, now = timeProvider.nowMillis())
    }

    override suspend fun moveToTrash(id: String) {
        val now = timeProvider.nowMillis()
        contentItemDao.updateDeletedAt(id = id, deletedAt = now, now = now)
    }

    override suspend fun restoreFromTrash(id: String) {
        contentItemDao.updateDeletedAt(id = id, deletedAt = null, now = timeProvider.nowMillis())
    }

    override suspend fun deletePermanently(id: String) {
        contentItemDao.deleteById(id)
    }

    override suspend fun emptyTrash(): Int = contentItemDao.emptyClipboardTrash()

    override suspend fun markAccessed(id: String) {
        contentItemDao.updateLastAccessed(id = id, now = timeProvider.nowMillis())
    }

    override suspend fun createCollection(name: String, description: String): WorkspaceCollection {
        val cleanName = name.trim().ifBlank { "Untitled Collection" }
        val now = timeProvider.nowMillis()
        val entity = CollectionEntity(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            description = description.trim(),
            parentId = null,
            createdAt = now,
            updatedAt = now,
            sortOrder = 0,
            colorHex = null,
            iconName = null,
            pinned = false,
            favorite = false
        )
        collectionDao.upsert(entity)
        return entity.toDomain()
    }

    override suspend fun applyRetentionPolicy(retentionDays: Int): Int {
        val now = timeProvider.nowMillis()
        return database.withTransaction {
            contentItemDao.recalculateClipboardExpirations(retentionDays)
            contentItemDao.expireUnpinnedItems(now)
        }
    }

    override suspend fun searchActiveEntries(query: String): List<ClipboardEntry> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val escaped = trimmed
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
        return contentItemDao.searchActiveClipboardWithDetails(escaped)
            .map { it.toClipboardEntry() }
    }

    private suspend fun attachTags(
        itemId: String,
        tagNames: List<String>,
        now: Long,
        replaceExisting: Boolean
    ) {
        if (replaceExisting) {
            tagDao.deleteCrossRefsForItem(itemId)
        }
        val cleanNames = tagNames
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }

        for (tagName in cleanNames) {
            val existing = tagDao.findByNameIgnoreCase(tagName)
            val tagId = if (existing != null) {
                existing.id
            } else {
                val newId = UUID.randomUUID().toString()
                tagDao.insertIgnore(
                    TagEntity(
                        id = newId,
                        name = tagName,
                        colorHex = null,
                        createdAt = now
                    )
                )
                tagDao.findByNameIgnoreCase(tagName)?.id ?: newId
            }
            tagDao.insertCrossRef(ItemTagCrossRefEntity(itemId = itemId, tagId = tagId))
        }
    }

    private fun matchesFilter(entry: ClipboardEntry, filter: ClipboardFilter): Boolean {
        val item = entry.item
        return when (filter) {
            ClipboardFilter.ACTIVE -> item.deletedAt == null && !item.archived
            ClipboardFilter.PINNED -> item.deletedAt == null && !item.archived && item.pinned
            ClipboardFilter.FAVORITES -> item.deletedAt == null && !item.archived && item.favorite
            ClipboardFilter.ARCHIVED -> item.deletedAt == null && item.archived
            ClipboardFilter.TRASH -> item.deletedAt != null
        }
    }

    private fun matchesQuery(entry: ClipboardEntry, normalizedQuery: String): Boolean {
        if (normalizedQuery.isEmpty()) return true
        return entry.item.title.lowercase().contains(normalizedQuery) ||
            entry.item.textContent.lowercase().contains(normalizedQuery) ||
            (entry.item.source?.lowercase()?.contains(normalizedQuery) == true) ||
            entry.tags.any { it.name.lowercase().contains(normalizedQuery) } ||
            (entry.collection?.name?.lowercase()?.contains(normalizedQuery) == true)
    }

    private fun entryComparator(
        filter: ClipboardFilter,
        sortOrder: SortOrder
    ): Comparator<ClipboardEntry> = Comparator { a, b ->
        if (filter == ClipboardFilter.ACTIVE && a.item.pinned != b.item.pinned) {
            return@Comparator if (a.item.pinned) -1 else 1
        }
        when (sortOrder) {
            SortOrder.UPDATED_DESC -> b.item.updatedAt.compareTo(a.item.updatedAt)
            SortOrder.CREATED_DESC -> b.item.createdAt.compareTo(a.item.createdAt)
            SortOrder.TITLE_ASC -> a.item.title.lowercase().compareTo(b.item.title.lowercase())
        }
    }

    private fun resolveTitle(explicitTitle: String?, text: String): String {
        val cleaned = explicitTitle?.trim().orEmpty()
        if (cleaned.isNotEmpty()) return cleaned
        val firstLine = text.lineSequence()
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() }
            ?: "Clipboard entry"
        return if (firstLine.length > MAX_AUTO_TITLE_LENGTH) {
            firstLine.take(MAX_AUTO_TITLE_LENGTH).trimEnd() + "…"
        } else {
            firstLine
        }
    }

    private fun computeExpiresAt(baseMillis: Long, retentionDays: Int, pinned: Boolean): Long? {
        if (pinned || retentionDays <= 0) return null
        return baseMillis + retentionDays.toLong() * MILLIS_PER_DAY
    }

    companion object {
        private const val MILLIS_PER_DAY: Long = 86_400_000L
        private const val MAX_AUTO_TITLE_LENGTH: Int = 56
    }
}
