package com.composemediafeed.feature.creator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.composemediafeed.core.data.SettingsRepository
import com.composemediafeed.core.data.VideoRepository
import com.composemediafeed.core.model.Settings
import com.composemediafeed.core.model.Video
import com.composemediafeed.core.navigation.VideoListKey
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class VideoListUiState(val videos: List<Video>, val settings: Settings)

@HiltViewModel(assistedFactory = VideoListViewModel.Factory::class)
class VideoListViewModel @AssistedInject constructor(
    @Assisted private val key: VideoListKey,
    private val repository: VideoRepository,
    settings: SettingsRepository,
) : ViewModel() {
    /**
     * La lista se fija al abrir la pantalla: quitar un vídeo de Guardados o de Me gusta no debe hacer
     * que desaparezca mientras se está viendo.
     */
    private val videos = flow {
        val ids = source().first().map { it.id }
        emitAll(
            repository.forYou().map { all ->
                val byId = all.associateBy { it.id }
                ids.mapNotNull(byId::get)
            },
        )
    }

    val state: StateFlow<VideoListUiState?> = combine(videos, settings.settings, ::VideoListUiState)
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    fun setLiked(video: Video, liked: Boolean) {
        viewModelScope.launch { repository.setLiked(video.id, liked) }
    }

    fun setSaved(video: Video, saved: Boolean) {
        viewModelScope.launch { repository.setSaved(video.id, saved) }
    }

    private fun source() = when (key.source) {
        VideoListKey.Source.CREATOR -> repository.byCreator(requireNotNull(key.creatorId))
        VideoListKey.Source.SAVED -> repository.saved()
        VideoListKey.Source.LIKED -> repository.liked()
    }

    @AssistedFactory
    interface Factory {
        fun create(key: VideoListKey): VideoListViewModel
    }
}
