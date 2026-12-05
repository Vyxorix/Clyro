package com.vyxorix.clyro.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vyxorix.clyro.core.database.entity.CollectionEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for workspace collections and nested folders.
 */
@Dao
interface CollectionDao {

    @Query("SELECT COUNT(*) FROM collections")
    fun observeCount(): Flow<Int>

    @Query(
        """
        SELECT * FROM collections
        WHERE favorite = 1
        ORDER BY sort_order ASC, name ASC
        LIMIT :limit
        """
    )
    fun observeFavoriteCollections(limit: Int): Flow<List<CollectionEntity>>

    @Query("SELECT * FROM collections ORDER BY sort_order ASC, name ASC")
    fun observeAll(): Flow<List<CollectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(collection: CollectionEntity)

    @Query("DELETE FROM collections WHERE id = :id")
    suspend fun deleteById(id: String)
}
