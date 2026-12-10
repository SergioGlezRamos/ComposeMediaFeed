package com.composemediafeed.core.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/** Corazón que aparece donde se ha tocado dos veces. [count] distingue toques en el mismo punto. */
internal data class LikeBurst(val position: Offset, val count: Int)

private val HeartSize = 104.dp

@Composable
internal fun LikeBurstAnimation(burst: LikeBurst, modifier: Modifier = Modifier) {
    val progress = remember(burst) { Animatable(0f) }
    LaunchedEffect(burst) { progress.animateTo(1f, tween(durationMillis = 700, easing = FastOutSlowInEasing)) }
    if (progress.value >= 1f) return

    Icon(
        Icons.Filled.Favorite,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .offset {
                val half = HeartSize.roundToPx() / 2
                IntOffset(burst.position.x.toInt() - half, burst.position.y.toInt() - half)
            }
            .size(HeartSize)
            .graphicsLayer {
                val scale = 0.6f + 0.6f * progress.value
                scaleX = scale
                scaleY = scale
                rotationZ = if (burst.count % 2 == 0) 12f else -12f
                translationY = -60.dp.toPx() * progress.value
                alpha = ((1f - progress.value) * 2f).coerceAtMost(1f)
            },
    )
}
