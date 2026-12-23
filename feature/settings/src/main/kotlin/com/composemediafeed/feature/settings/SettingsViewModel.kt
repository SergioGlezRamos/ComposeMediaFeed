package com.composemediafeed.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.composemediafeed.core.data.SessionRepository
import com.composemediafeed.core.data.SettingsRepository
import com.composemediafeed.core.model.Settings
import com.composemediafeed.core.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(val settings: Settings, val handle: String?)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val sessions: SessionRepository,
) : ViewModel() {
    /** `null` mientras se leen los ajustes guardados. */
    val state: StateFlow<SettingsUiState?> =
        combine(settings.settings, sessions.session) { prefs, session -> SettingsUiState(prefs, session?.handle) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settings.setThemeMode(mode) }
    }

    fun setAutoplay(enabled: Boolean) {
        viewModelScope.launch { settings.setAutoplay(enabled) }
    }

    fun setStartMuted(enabled: Boolean) {
        viewModelScope.launch { settings.setStartMuted(enabled) }
    }

    fun signOut() {
        viewModelScope.launch { sessions.signOut() }
    }
}
