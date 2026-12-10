package com.composemediafeed.feature.feed

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composemediafeed.core.designsystem.component.LoadingState
import com.composemediafeed.core.designsystem.component.MessageState
import com.composemediafeed.core.model.Video
import com.composemediafeed.core.player.VideoActions
import com.composemediafeed.core.player.VideoPager

internal enum class FeedTab(@StringRes val label: Int) {
    FOLLOWING(R.string.feed_following),
    FOR_YOU(R.string.feed_for_you),
}

@Composable
fun FeedScreen(
    onOpenCreator: (String) -> Unit,
    onFindCreators: () -> Unit,
    onOpenComments: (Video) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FeedContent(
        state = state,
        actions = VideoActions(
            onLike = viewModel::setLiked,
            onSave = viewModel::setSaved,
            onOpenCreator = onOpenCreator,
            onOpenComments = onOpenComments,
        ),
        onFindCreators = onFindCreators,
        modifier = modifier,
    )
}

@Composable
internal fun FeedContent(
    state: FeedUiState,
    actions: VideoActions,
    onFindCreators: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var tab by rememberSaveable { mutableStateOf(FeedTab.FOR_YOU) }
    val tabStates = rememberSaveableStateHolder()

    Box(modifier.fillMaxSize()) {
        when (state) {
            FeedUiState.Loading -> LoadingState()
            is FeedUiState.Ready -> {
                val videos = if (tab == FeedTab.FOR_YOU) state.forYou else state.following
                when {
                    videos.isNotEmpty() -> tabStates.SaveableStateProvider(tab) {
                        key(tab) { VideoPager(videos, actions, autoplay = state.autoplay, muted = state.muted) }
                    }
                    tab == FeedTab.FOLLOWING -> MessageState(
                        icon = Icons.Outlined.GroupAdd,
                        title = stringResource(R.string.feed_following_empty_title),
                        body = stringResource(R.string.feed_following_empty_body),
                        actionLabel = stringResource(R.string.feed_find_creators),
                        onAction = onFindCreators,
                    )
                    else -> MessageState(
                        icon = Icons.Outlined.VideoLibrary,
                        title = stringResource(R.string.feed_empty_title),
                        body = stringResource(R.string.feed_empty_body),
                    )
                }
            }
        }
        FeedTabs(tab, onSelect = { tab = it })
    }
}

@Composable
private fun FeedTabs(selected: FeedTab, onSelect: (FeedTab) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent)))
            .statusBarsPadding()
            .selectableGroup(),
        horizontalArrangement = Arrangement.Center,
    ) {
        FeedTab.entries.forEach { tab ->
            val isSelected = tab == selected
            Text(
                stringResource(tab.label),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = if (isSelected) 1f else 0.65f),
                modifier = Modifier
                    .selectable(isSelected, role = Role.Tab) { onSelect(tab) }
                    .heightIn(min = 48.dp)
                    .wrapContentHeight(Alignment.CenterVertically)
                    .padding(horizontal = 16.dp),
            )
        }
    }
}
