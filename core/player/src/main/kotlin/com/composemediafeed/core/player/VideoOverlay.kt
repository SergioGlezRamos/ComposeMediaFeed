package com.composemediafeed.core.player

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ModeComment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composemediafeed.core.designsystem.component.Avatar
import com.composemediafeed.core.model.Video
import com.composemediafeed.core.model.formatCount

@Composable
internal fun VideoOverlay(video: Video, actions: VideoActions, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 8.dp, top = 56.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        VideoInfo(video, actions, Modifier.weight(1f))
        ActionColumn(video, actions)
    }
}

@Composable
private fun VideoInfo(video: Video, actions: VideoActions, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable(video.id) { mutableStateOf(false) }
    Column(modifier) {
        Text(
            video.creator.handle,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier
                .clickable { actions.onOpenCreator(video.creator.id) }
                .heightIn(min = 48.dp)
                .wrapContentHeight(),
        )
        if (video.caption.isNotEmpty()) {
            Text(
                video.caption,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                maxLines = if (expanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .animateContentSize()
                    .clickable { expanded = !expanded }
                    .heightIn(min = 48.dp)
                    .wrapContentHeight(),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.MusicNote, contentDescription = null, Modifier.size(14.dp), tint = Color.White)
            Text(
                video.soundTitle,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ActionColumn(video: Video, actions: VideoActions, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val openProfile = stringResource(R.string.player_open_profile, video.creator.displayName)
    val chooserTitle = stringResource(R.string.player_share)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Avatar(
            video.creator.displayName,
            Modifier
                .clickable(onClickLabel = openProfile, role = Role.Button) { actions.onOpenCreator(video.creator.id) }
                .semantics { contentDescription = openProfile },
        )
        ToggleAction(
            icon = Icons.Filled.Favorite,
            count = video.likes,
            description = stringResource(R.string.player_like),
            checked = video.isLiked,
            checkedColor = MaterialTheme.colorScheme.primary,
            onCheckedChange = { actions.onLike(video, it) },
        )
        ActionButton(Icons.Filled.ModeComment, formatCount(video.comments), stringResource(R.string.player_comments)) {
            actions.onOpenComments(video)
        }
        ToggleAction(
            icon = Icons.Filled.Bookmark,
            count = video.saves,
            description = stringResource(R.string.player_save),
            checked = video.isSaved,
            checkedColor = MaterialTheme.colorScheme.secondary,
            onCheckedChange = { actions.onSave(video, it) },
        )
        ActionButton(Icons.Filled.Share, label = null, stringResource(R.string.player_share)) {
            context.share("${video.caption}\n${video.creator.handle}".trim(), chooserTitle)
        }
    }
}

@Composable
private fun ToggleAction(
    icon: ImageVector,
    count: Long,
    description: String,
    checked: Boolean,
    checkedColor: Color,
    onCheckedChange: (Boolean) -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (checked) 1.12f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy),
        label = "escala del icono",
    )
    ActionLayout(
        icon = icon,
        label = formatCount(count),
        tint = if (checked) checkedColor else Color.White,
        iconModifier = Modifier.scale(scale),
        modifier = Modifier
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .semantics { contentDescription = description },
    )
}

@Composable
private fun ActionButton(icon: ImageVector, label: String?, description: String, onClick: () -> Unit) {
    ActionLayout(
        icon = icon,
        label = label,
        tint = Color.White,
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = description },
    )
}

@Composable
private fun ActionLayout(
    icon: ImageVector,
    label: String?,
    tint: Color,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
) {
    Column(
        modifier.widthIn(min = 56.dp).heightIn(min = 52.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, iconModifier.size(32.dp), tint = tint)
        if (label != null) Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White)
    }
}

private fun Context.share(text: String, title: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    try {
        startActivity(Intent.createChooser(send, title))
    } catch (_: ActivityNotFoundException) {
        // Sin aplicaciones que compartan texto no hay nada que mostrar.
    }
}
