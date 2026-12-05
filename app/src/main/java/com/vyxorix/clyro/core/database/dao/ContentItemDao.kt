package com.vyxorix.clyro.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vyxorix.clyro.core.database.entity.ContentItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for ordinary workspace items.
 * All workspace queries exclude VAULT-scoped and soft-deleted records.
 */
@Dao
interface ContentItemDao {

    @Query(
        """
        SELECT COUNT(*) FROM content_items
        WHERE protection_scope = 'STANDARD' AND deleted_at IS NULL AND archived = 0
        """
    )
    fun observeActiveCount(): Flow<Int>

    @Query(
        """
        SELECT * FROM content_items
        WHERE protection_scope = 'STANDARD'
          AND deleted_at IS NULL
          AND archived = 0
          AND pinned = 1
        ORDER BY updated_at DESC
        LIMIT :limit
        """
    )
    fun observePinnedItems(limit: Int): Flow<List<ContentItemEntity>>

    @Query(
        """
        SELECT * FROM content_items
        WHERE protection_scope = 'STANDARD'
          AND deleted_at IS NULL
          AND archived = 0
        ORDER BY last_accessed_at DESC, updated_at DESC
        LIMIT :limit
        """
    )
    fun observeRecentItems(limit: Int): Flow<List<ContentItemEntity>>

    @Query("SELECT * FROM content_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ContentItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ContentItemEntity)

    @Query("DELETE FROM content_items WHERE id = :id")
    suspend fun deleteById(id: String)
}
