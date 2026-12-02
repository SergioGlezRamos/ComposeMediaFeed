package com.composemediafeed.core.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Database(entities = [CreatorEntity::class, VideoEntity::class, CommentEntity::class], version = 1)
abstract class CmfDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao
    abstract fun creatorDao(): CreatorDao
    abstract fun commentDao(): CommentDao

    companion object {
        /** Base de datos en memoria para tests. */
        fun inMemory(context: Context): CmfDatabase =
            Room.inMemoryDatabaseBuilder<CmfDatabase>(context).setDriver(BundledSQLiteDriver()).build()
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): CmfDatabase =
        Room.databaseBuilder<CmfDatabase>(context, "composemediafeed.db").setDriver(BundledSQLiteDriver()).build()

    @Provides
    fun videoDao(database: CmfDatabase): VideoDao = database.videoDao()

    @Provides
    fun creatorDao(database: CmfDatabase): CreatorDao = database.creatorDao()

    @Provides
    fun commentDao(database: CmfDatabase): CommentDao = database.commentDao()
}
