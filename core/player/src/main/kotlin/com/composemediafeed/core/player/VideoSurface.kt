package com.composemediafeed.core.player

import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import androidx.media3.ui.compose.modifiers.resizeWithContentScale
import androidx.media3.ui.compose.state.rememberPresentationState
import coil3.compose.AsyncImage

/** Vídeo recortado a pantalla completa. Muestra el póster hasta que llega el primer fotograma. */
@OptIn(UnstableApi::class)
@Composable
internal fun VideoSurface(player: Player?, posterUri: String?, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().clipToBounds().background(Color.Black), contentAlignment = Alignment.Center) {
        val presentation = player?.let { rememberPresentationState(it) }
        if (player != null && presentation != null) {
            PlayerSurface(
                player = player,
                surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
                modifier = Modifier.resizeWithContentScale(ContentScale.Crop, presentation.videoSizeDp),
            )
        }
        if (presentation == null || presentation.coverSurface) {
            Box(Modifier.fillMaxSize().background(Color.Black))
            AsyncImage(posterUri, contentDescription = null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}
