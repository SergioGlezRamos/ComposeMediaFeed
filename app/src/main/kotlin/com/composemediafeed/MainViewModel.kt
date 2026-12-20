package com.composemediafeed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.composemediafeed.core.data.SettingsRepository
import com.composemediafeed.core.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class MainViewModel @Inject constructor(settings: SettingsRepository) : ViewModel() {
    /** `null` hasta leer el ajuste guardado: la splash sigue visible y no hay parpadeo de tema. */
    val themeMode: StateFlow<ThemeMode?> =
        settings.settings.map { it.themeMode }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
