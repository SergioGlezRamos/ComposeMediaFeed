package com.composemediafeed.feature.creator

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composemediafeed.core.designsystem.component.LoadingState
import com.composemediafeed.core.model.Video
import com.composemediafeed.core.navigation.VideoListKey
import com.composemediafeed.core.player.VideoActions
import com.composemediafeed.core.player.VideoPager

@Composable
fun VideoListScreen(
    key: VideoListKey,
    onBack: () -> Unit,
    onOpenCreator: (String) -> Unit,
    onOpenComments: (Video) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VideoListViewModel = hiltViewModel<VideoListViewModel, VideoListViewModel.Factory> { it.create(key) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Box(modifier.fillMaxSize()) {
        when (val current = state) {
            null -> LoadingState()
            else -> VideoPager(
                videos = current.videos,
                actions = VideoActions(viewModel::setLiked, viewModel::setSaved, onOpenCreator, onOpenComments),
                startVideoId = key.startVideoId,
                autoplay = current.settings.autoplay,
                muted = current.settings.startMuted,
            )
        }
        IconButton(onClick = onBack, Modifier.statusBarsPadding().padding(4.dp)) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.creator_back), tint = Color.White)
        }
    }
}
