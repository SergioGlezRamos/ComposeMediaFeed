package com.composemediafeed.core.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize

/** Tamaño del vídeo y si ya hay un fotograma que enseñar. */
internal class VideoFrameState(initialSize: VideoSize) : Player.Listener {
    var size by mutableStateOf(initialSize.toSize())
        private set
    var hasFrame by mutableStateOf(false)
        private set

    override fun onVideoSizeChanged(videoSize: VideoSize) {
        size = videoSize.toSize()
    }

    override fun onRenderedFirstFrame() {
        hasFrame = true
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED) hasFrame = false
    }

    private fun VideoSize.toSize(): Size? =
        if (width > 0 && height > 0) Size(width * pixelWidthHeightRatio, height.toFloat()) else null
}

@Composable
internal fun rememberVideoFrameState(player: Player): VideoFrameState {
    val state = remember(player) { VideoFrameState(player.videoSize) }
    // DisposableEffect garantiza que el listener se quita en el hilo principal, como exige el reproductor.
    DisposableEffect(player, state) {
        player.addListener(state)
        onDispose { player.removeListener(state) }
    }
    return state
}
