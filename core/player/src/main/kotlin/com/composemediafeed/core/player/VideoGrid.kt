package com.composemediafeed.core.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.composemediafeed.core.model.Video
import com.composemediafeed.core.model.formatCount

/** Celdas de vídeo para una cuadrícula de perfil. */
fun LazyGridScope.videoItems(videos: List<Video>, onOpen: (Video) -> Unit) {
    items(videos, key = { it.id }) { video -> VideoCell(video, onClick = { onOpen(video) }) }
}

@Composable
private fun VideoCell(video: Video, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.player_open_video, video.caption)
    Box(
        modifier
            .aspectRatio(3f / 4f)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
    ) {
        AsyncImage(video.posterUri, contentDescription = null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Row(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))))
                .padding(start = 8.dp, top = 16.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(Icons.Filled.Favorite, contentDescription = null, Modifier.size(14.dp), tint = Color.White)
            Text(formatCount(video.likes), style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
    }
}
