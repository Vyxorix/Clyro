package com.vyxorix.clyro.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.vyxorix.clyro.core.database.dao.CollectionDao
import com.vyxorix.clyro.core.database.dao.ContentItemDao
import com.vyxorix.clyro.core.database.dao.TagDao
import com.vyxorix.clyro.core.database.entity.CollectionEntity
import com.vyxorix.clyro.core.database.entity.ContentItemEntity
import com.vyxorix.clyro.core.database.entity.ItemTagCrossRefEntity
import com.vyxorix.clyro.core.database.entity.TagEntity

/**
 * Primary Room database for CLYRO.
 * Schema exports and explicit migrations are enforced for user data safety.
 */
@Database(
    entities = [
        ContentItemEntity::class,
        CollectionEntity::class,
        TagEntity::class,
        ItemTagCrossRefEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(ClyroTypeConverters::class)
abstract class ClyroDatabase : RoomDatabase() {

    abstract fun contentItemDao(): ContentItemDao
    abstract fun collectionDao(): CollectionDao
    abstract fun tagDao(): TagDao

    companion object {
        const val DATABASE_NAME: String = "clyro_workspace.db"

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE content_items ADD COLUMN content_format TEXT NOT NULL DEFAULT 'PLAIN'"
                )
                db.execSQL(
                    "ALTER TABLE content_items ADD COLUMN language_label TEXT"
                )
            }
        }

        fun create(context: Context): ClyroDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                ClyroDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
