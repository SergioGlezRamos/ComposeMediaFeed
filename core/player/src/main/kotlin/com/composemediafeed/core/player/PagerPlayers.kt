package com.composemediafeed.core.player

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.composemediafeed.core.model.Video

/** Reproductores reutilizables de un pager: el visible y sus vecinos ya preparados. */
internal class PagerPlayers(context: Context) {
    private val players = List(SlotPool.SLOTS) {
        ExoPlayer.Builder(context)
            .setAudioAttributes(
                AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(),
                /* handleAudioFocus = */ true,
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply { repeatMode = Player.REPEAT_MODE_ONE }
    }
    private val loadedIds = mutableStateMapOf<Int, String>()

    /** Reproductor de [page], o `null` mientras su ranura siga ocupada por otro vídeo. */
    fun playerFor(page: Int, video: Video): Player? {
        val slot = SlotPool.slotOf(page)
        return players[slot].takeIf { loadedIds[slot] == video.id }
    }

    fun load(videos: List<Video>, current: Int) {
        for (page in SlotPool.pagesToLoad(current, videos.size)) {
            val slot = SlotPool.slotOf(page)
            val video = videos[page]
            if (loadedIds[slot] == video.id) continue
            players[slot].run {
                playWhenReady = false
                setMediaItem(MediaItem.fromUri(video.mediaUri))
                prepare()
            }
            loadedIds[slot] = video.id
        }
    }

    /** Reproduce solo [page], o ninguna si es `null`. Las demás vuelven al principio. */
    fun playOnly(page: Int?, current: Int) {
        players.forEachIndexed { slot, player ->
            player.playWhenReady = page != null && slot == SlotPool.slotOf(page)
            if (slot != SlotPool.slotOf(current) && player.currentPosition > 0) player.seekTo(0)
        }
    }

    fun setMuted(muted: Boolean) = players.forEach { it.volume = if (muted) 0f else 1f }

    fun release() = players.forEach { it.release() }
}

@Composable
internal fun rememberPagerPlayers(): PagerPlayers {
    val context = LocalContext.current.applicationContext
    val players = remember(context) { PagerPlayers(context) }
    DisposableEffect(players) { onDispose { players.release() } }
    return players
}
