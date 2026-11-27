package com.composemediafeed.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.composemediafeed.core.database.dao.ArticleDao
import com.composemediafeed.core.database.dao.ReelDao
import com.composemediafeed.core.database.entity.ArticleEntity
import com.composemediafeed.core.database.entity.ReelEntity

@Database(
    entities = [ArticleEntity::class, ReelEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ComposeMediaFeedDatabase : RoomDatabase() {

    abstract fun articleDao(): ArticleDao
    abstract fun reelDao(): ReelDao

    companion object {
        @Volatile
        private var INSTANCE: ComposeMediaFeedDatabase? = null

        fun getInstance(context: Context): ComposeMediaFeedDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ComposeMediaFeedDatabase::class.java,
                    "compose_media_feed.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
