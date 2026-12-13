package com.composemediafeed.core.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.composemediafeed.core.designsystem.component.Avatar
import com.composemediafeed.core.model.Creator
import com.composemediafeed.core.model.formatCount

/** Cabecera común del perfil propio y el de otros creadores. [action] va debajo de la biografía. */
@Composable
fun ProfileHeader(
    creator: Creator,
    totalLikes: Long,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit,
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Avatar(creator.displayName, size = 88.dp)
        Text(creator.handle, style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            Stat(creator.following, stringResource(R.string.player_following))
            Stat(creator.followers, stringResource(R.string.player_followers))
            Stat(totalLikes, stringResource(R.string.player_likes))
        }
        if (creator.bio.isNotEmpty()) {
            Text(creator.bio, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        }
        action()
    }
}

@Composable
private fun Stat(value: Long, label: String) {
    Column(Modifier.semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(formatCount(value), style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
