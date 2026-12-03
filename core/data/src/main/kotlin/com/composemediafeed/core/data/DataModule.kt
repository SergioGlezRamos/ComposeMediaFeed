package com.composemediafeed.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {
    @Binds abstract fun videos(impl: LocalVideoRepository): VideoRepository
    @Binds abstract fun creators(impl: LocalCreatorRepository): CreatorRepository
    @Binds abstract fun comments(impl: LocalCommentRepository): CommentRepository
    @Binds @Singleton abstract fun notifications(impl: DemoNotificationRepository): NotificationRepository
    @Binds abstract fun session(impl: LocalSessionRepository): SessionRepository
    @Binds abstract fun settings(impl: LocalSettingsRepository): SettingsRepository

    companion object {
        @Provides
        @Singleton
        fun preferences(@ApplicationContext context: Context): DataStore<Preferences> =
            PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("composemediafeed") }
    }
}
