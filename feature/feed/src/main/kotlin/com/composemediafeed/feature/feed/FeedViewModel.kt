package com.composemediafeed.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.composemediafeed.core.data.SettingsRepository
import com.composemediafeed.core.data.VideoRepository
import com.composemediafeed.core.model.Video
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface FeedUiState {
    data object Loading : FeedUiState
    data class Ready(
        val forYou: List<Video>,
        val following: List<Video>,
        val autoplay: Boolean,
        val muted: Boolean,
    ) : FeedUiState
}

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val videos: VideoRepository,
    settings: SettingsRepository,
) : ViewModel() {
    val state: StateFlow<FeedUiState> =
        combine(videos.forYou(), videos.following(), settings.settings) { forYou, following, prefs ->
            FeedUiState.Ready(forYou, following, prefs.autoplay, prefs.startMuted)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FeedUiState.Loading)

    fun setLiked(video: Video, liked: Boolean) {
        viewModelScope.launch { videos.setLiked(video.id, liked) }
    }

    fun setSaved(video: Video, saved: Boolean) {
        viewModelScope.launch { videos.setSaved(video.id, saved) }
    }
}
