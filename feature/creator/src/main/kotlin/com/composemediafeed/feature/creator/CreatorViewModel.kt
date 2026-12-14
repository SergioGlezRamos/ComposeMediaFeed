package com.composemediafeed.feature.creator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.composemediafeed.core.data.CreatorRepository
import com.composemediafeed.core.data.VideoRepository
import com.composemediafeed.core.model.Creator
import com.composemediafeed.core.model.Video
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CreatorUiState {
    data object Loading : CreatorUiState
    data object NotFound : CreatorUiState
    data class Ready(val creator: Creator, val videos: List<Video>) : CreatorUiState {
        val totalLikes: Long get() = videos.sumOf { it.likes }
    }
}

@HiltViewModel(assistedFactory = CreatorViewModel.Factory::class)
class CreatorViewModel @AssistedInject constructor(
    @Assisted private val creatorId: String,
    private val creators: CreatorRepository,
    videos: VideoRepository,
) : ViewModel() {
    val state: StateFlow<CreatorUiState> =
        combine(creators.creator(creatorId), videos.byCreator(creatorId)) { creator, list ->
            if (creator == null) CreatorUiState.NotFound else CreatorUiState.Ready(creator, list)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CreatorUiState.Loading)

    fun setFollowed(followed: Boolean) {
        viewModelScope.launch { creators.setFollowed(creatorId, followed) }
    }

    @AssistedFactory
    interface Factory {
        fun create(creatorId: String): CreatorViewModel
    }
}
