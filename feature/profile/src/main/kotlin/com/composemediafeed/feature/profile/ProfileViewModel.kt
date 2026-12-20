package com.composemediafeed.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.composemediafeed.core.data.CreatorRepository
import com.composemediafeed.core.data.SessionRepository
import com.composemediafeed.core.data.VideoRepository
import com.composemediafeed.core.model.CURRENT_USER_ID
import com.composemediafeed.core.model.Creator
import com.composemediafeed.core.model.Video
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data object SignedOut : ProfileUiState
    data class Ready(
        val creator: Creator,
        val published: List<Video>,
        val saved: List<Video>,
        val liked: List<Video>,
    ) : ProfileUiState {
        val receivedLikes: Long get() = published.sumOf { it.likes }
    }
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    sessions: SessionRepository,
    creators: CreatorRepository,
    videos: VideoRepository,
) : ViewModel() {
    val state: StateFlow<ProfileUiState> = combine(
        sessions.session,
        combine(creators.creator(CURRENT_USER_ID), creators.others()) { me, others ->
            me?.copy(following = others.count { it.isFollowed }.toLong())
        },
        videos.byCreator(CURRENT_USER_ID),
        videos.saved(),
        videos.liked(),
    ) { session, creator, published, saved, liked ->
        when {
            session == null -> ProfileUiState.SignedOut
            creator == null -> ProfileUiState.Loading
            else -> ProfileUiState.Ready(creator, published, saved, liked)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState.Loading)
}
