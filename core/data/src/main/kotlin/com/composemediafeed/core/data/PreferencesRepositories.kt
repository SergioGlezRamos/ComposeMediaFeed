package com.composemediafeed.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.composemediafeed.core.data.seed.SeedData
import com.composemediafeed.core.database.CreatorDao
import com.composemediafeed.core.model.Session
import com.composemediafeed.core.model.Settings
import com.composemediafeed.core.model.ThemeMode
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class LocalSessionRepository @Inject constructor(
    private val store: DataStore<Preferences>,
    private val creatorDao: CreatorDao,
) : SessionRepository {
    override val session: Flow<Session?> = store.data.map { prefs ->
        val name = prefs[NAME]
        val handle = prefs[HANDLE]
        if (name != null && handle != null) Session(name, handle) else null
    }.distinctUntilChanged()

    override suspend fun signIn(session: Session) {
        creatorDao.upsert(SeedData.currentUser.copy(displayName = session.displayName, handle = session.handle))
        store.edit {
            it[NAME] = session.displayName
            it[HANDLE] = session.handle
        }
    }

    override suspend fun signOut() {
        store.edit {
            it.remove(NAME)
            it.remove(HANDLE)
        }
        creatorDao.upsert(SeedData.currentUser)
    }

    private companion object {
        val NAME = stringPreferencesKey("session_name")
        val HANDLE = stringPreferencesKey("session_handle")
    }
}

internal class LocalSettingsRepository @Inject constructor(
    private val store: DataStore<Preferences>,
) : SettingsRepository {
    override val settings: Flow<Settings> = store.data.map { prefs ->
        val defaults = Settings()
        Settings(
            themeMode = ThemeMode.entries.find { it.name == prefs[THEME] } ?: defaults.themeMode,
            autoplay = prefs[AUTOPLAY] ?: defaults.autoplay,
            startMuted = prefs[MUTED] ?: defaults.startMuted,
        )
    }.distinctUntilChanged()

    override suspend fun setThemeMode(mode: ThemeMode) { store.edit { it[THEME] = mode.name } }
    override suspend fun setAutoplay(enabled: Boolean) { store.edit { it[AUTOPLAY] = enabled } }
    override suspend fun setStartMuted(enabled: Boolean) { store.edit { it[MUTED] = enabled } }

    private companion object {
        val THEME = stringPreferencesKey("theme_mode")
        val AUTOPLAY = booleanPreferencesKey("autoplay")
        val MUTED = booleanPreferencesKey("start_muted")
    }
}
