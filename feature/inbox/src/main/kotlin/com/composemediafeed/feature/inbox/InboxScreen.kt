package com.composemediafeed.feature.inbox

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composemediafeed.core.designsystem.component.Avatar
import com.composemediafeed.core.designsystem.component.CmfTopBar
import com.composemediafeed.core.designsystem.component.LoadingState
import com.composemediafeed.core.designsystem.component.MessageState
import com.composemediafeed.core.designsystem.component.PrimaryButton
import com.composemediafeed.core.model.Creator
import com.composemediafeed.core.model.Notification
import com.composemediafeed.core.model.formatAge

@Composable
fun InboxScreen(
    onOpenCreator: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InboxViewModel = hiltViewModel(),
) {
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    InboxContent(notifications, onOpenCreator, viewModel::followBack, modifier)
}

@Composable
internal fun InboxContent(
    notifications: List<Notification>?,
    onOpenCreator: (String) -> Unit,
    onFollowBack: (Creator) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        CmfTopBar(stringResource(R.string.inbox_title))
        when {
            notifications == null -> LoadingState()
            notifications.isEmpty() -> MessageState(
                icon = Icons.Outlined.NotificationsNone,
                title = stringResource(R.string.inbox_empty_title),
                body = stringResource(R.string.inbox_empty_body),
            )
            else -> {
                val now = remember(notifications) { System.currentTimeMillis() }
                LazyColumn {
                    items(notifications, key = { it.id }) { NotificationRow(it, now, onOpenCreator, onFollowBack) }
                }
            }
        }
    }
}

@Composable
private fun NotificationRow(
    notification: Notification,
    now: Long,
    onOpenCreator: (String) -> Unit,
    onFollowBack: (Creator) -> Unit,
) {
    val actor = notification.actor
    val text = when (notification.kind) {
        Notification.Kind.LIKE -> R.string.inbox_like
        Notification.Kind.COMMENT -> R.string.inbox_comment
        Notification.Kind.FOLLOW -> R.string.inbox_follow
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onOpenCreator(actor.id) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(actor.displayName)
        Column(Modifier.weight(1f)) {
            Text(stringResource(text, actor.displayName), style = MaterialTheme.typography.bodyMedium)
            Text(
                formatAge(notification.createdAt, now),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (notification.kind == Notification.Kind.FOLLOW && !actor.isFollowed) {
            PrimaryButton(stringResource(R.string.inbox_follow_back), { onFollowBack(actor) })
        }
    }
}
