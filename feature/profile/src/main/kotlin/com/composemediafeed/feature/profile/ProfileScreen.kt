package com.composemediafeed.feature.profile

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composemediafeed.core.designsystem.component.CmfTopBar
import com.composemediafeed.core.designsystem.component.LoadingState
import com.composemediafeed.core.model.Video
import com.composemediafeed.core.player.ProfileHeader
import com.composemediafeed.core.player.videoItems

enum class ProfileTab(@StringRes internal val label: Int, @StringRes internal val empty: Int) {
    PUBLISHED(R.string.profile_published, R.string.profile_published_empty),
    SAVED(R.string.profile_saved, R.string.profile_saved_empty),
    LIKED(R.string.profile_liked, R.string.profile_liked_empty),
}

/** Perfil propio. [signedOut] se muestra en su lugar cuando no hay sesión. */
@Composable
fun ProfileScreen(
    onOpenSettings: () -> Unit,
    onOpenVideo: (ProfileTab, Video) -> Unit,
    signedOut: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ProfileContent(state, onOpenSettings, onOpenVideo, signedOut, modifier)
}

@Composable
internal fun ProfileContent(
    state: ProfileUiState,
    onOpenSettings: () -> Unit,
    onOpenVideo: (ProfileTab, Video) -> Unit,
    signedOut: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        CmfTopBar((state as? ProfileUiState.Ready)?.creator?.displayName ?: stringResource(R.string.profile_title)) {
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Outlined.Settings, stringResource(R.string.profile_settings))
            }
        }
        when (state) {
            ProfileUiState.Loading -> LoadingState()
            ProfileUiState.SignedOut -> signedOut()
            is ProfileUiState.Ready -> ProfileGrid(state, onOpenVideo)
        }
    }
}

@Composable
private fun ProfileGrid(state: ProfileUiState.Ready, onOpenVideo: (ProfileTab, Video) -> Unit) {
    var tab by rememberSaveable { mutableStateOf(ProfileTab.PUBLISHED) }
    val videos = when (tab) {
        ProfileTab.PUBLISHED -> state.published
        ProfileTab.SAVED -> state.saved
        ProfileTab.LIKED -> state.liked
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 112.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
            Column {
                ProfileHeader(state.creator, state.receivedLikes) {}
                PrimaryTabRow(selectedTabIndex = tab.ordinal) {
                    ProfileTab.entries.forEach { entry ->
                        Tab(
                            selected = tab == entry,
                            onClick = { tab = entry },
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            text = { Text(stringResource(entry.label)) },
                        )
                    }
                }
            }
        }
        if (videos.isEmpty()) {
            item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    stringResource(tab.empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp),
                )
            }
        } else {
            videoItems(videos) { onOpenVideo(tab, it) }
        }
    }
}
