package com.composemediafeed.core.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import com.composemediafeed.core.model.Video

data class VideoActions(
    val onLike: (Video, Boolean) -> Unit,
    val onSave: (Video, Boolean) -> Unit,
    val onOpenCreator: (creatorId: String) -> Unit,
    val onOpenComments: (Video) -> Unit,
)

/** Pager vertical de vídeos a pantalla completa. Solo suena y se reproduce la página asentada. */
@Composable
fun VideoPager(
    videos: List<Video>,
    actions: VideoActions,
    modifier: Modifier = Modifier,
    startVideoId: String? = null,
    autoplay: Boolean = true,
    muted: Boolean = false,
) {
    val pagerState = rememberPagerState(
        initialPage = videos.indexOfFirst { it.id == startVideoId }.coerceAtLeast(0),
    ) { videos.size }
    val players = rememberPagerPlayers()
    val currentPage = pagerState.settledPage.coerceAtMost(videos.lastIndex.coerceAtLeast(0))
    val currentId = videos.getOrNull(currentPage)?.id

    // La pausa pertenece al vídeo visible: se mantiene al salir de la app y se olvida al cambiar de página.
    var paused by rememberSaveable(currentId, autoplay) { mutableStateOf(!autoplay) }
    var started by remember { mutableStateOf(false) }
    LifecycleStartEffect(Unit) {
        started = true
        onStopOrDispose { started = false }
    }

    LaunchedEffect(videos.map { it.id }, currentPage) { players.load(videos, currentPage) }
    LaunchedEffect(currentPage, currentId, paused, started) {
        players.playOnly(currentPage.takeIf { started && !paused }, currentPage)
    }
    LaunchedEffect(muted) { players.setMuted(muted) }

    VerticalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize(),
        beyondViewportPageCount = 1,
        key = { videos[it].id },
    ) { page ->
        val video = videos[page]
        val isCurrent = page == currentPage
        VideoPage(
            video = video,
            showPaused = isCurrent && paused,
            onTogglePause = { if (isCurrent) paused = !paused },
            actions = actions,
        ) {
            VideoSurface(players.playerFor(page, video), video.posterUri)
        }
    }
}

@Composable
internal fun VideoPage(
    video: Video,
    showPaused: Boolean,
    onTogglePause: () -> Unit,
    actions: VideoActions,
    modifier: Modifier = Modifier,
    surface: @Composable () -> Unit,
) {
    val currentVideo by rememberUpdatedState(video)
    val currentToggle by rememberUpdatedState(onTogglePause)
    val currentActions by rememberUpdatedState(actions)
    var burst by remember { mutableStateOf<LikeBurst?>(null) }
    val description = stringResource(R.string.player_video_of, video.creator.displayName)
    val toggleLabel = stringResource(if (showPaused) R.string.player_play else R.string.player_pause)

    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .semantics {
                    contentDescription = description
                    onClick(toggleLabel) { currentToggle(); true }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { currentToggle() },
                        onDoubleTap = { offset: Offset ->
                            burst = LikeBurst(offset, (burst?.count ?: 0) + 1)
                            if (!currentVideo.isLiked) currentActions.onLike(currentVideo, true)
                        },
                    )
                },
        ) { surface() }

        burst?.let { LikeBurstAnimation(it) }

        AnimatedVisibility(
            visible = showPaused,
            modifier = Modifier.align(Alignment.Center),
            enter = fadeIn() + scaleIn(initialScale = 1.3f),
            exit = fadeOut() + scaleOut(targetScale = 1.3f),
        ) {
            Icon(
                Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = Color.White.copy(alpha = 0.75f),
            )
        }

        VideoOverlay(video, actions, Modifier.align(Alignment.BottomCenter))
    }
}
