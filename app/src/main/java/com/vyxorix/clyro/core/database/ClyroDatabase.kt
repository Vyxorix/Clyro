package com.vyxorix.clyro.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.vyxorix.clyro.core.database.dao.CollectionDao
import com.vyxorix.clyro.core.database.dao.ContentItemDao
import com.vyxorix.clyro.core.database.dao.TagDao
import com.vyxorix.clyro.core.database.entity.CollectionEntity
import com.vyxorix.clyro.core.database.entity.ContentItemEntity
import com.vyxorix.clyro.core.database.entity.ItemTagCrossRefEntity
import com.vyxorix.clyro.core.database.entity.TagEntity

/**
 * Primary Room database for CLYRO.
 * Schema exports are enabled so future versions always ship explicit migrations.
 */
@Database(
    entities = [
        ContentItemEntity::class,
        CollectionEntity::class,
        TagEntity::class,
        ItemTagCrossRefEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(ClyroTypeConverters::class)
abstract class ClyroDatabase : RoomDatabase() {

    abstract fun contentItemDao(): ContentItemDao
    abstract fun collectionDao(): CollectionDao
    abstract fun tagDao(): TagDao

    companion object {
        const val DATABASE_NAME: String = "clyro_workspace.db"

        fun create(context: Context): ClyroDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                ClyroDatabase::class.java,
                DATABASE_NAME
            ).build()
    }
}
