package com.composemediafeed.feature.friends

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composemediafeed.core.designsystem.component.Avatar
import com.composemediafeed.core.designsystem.component.CmfTopBar
import com.composemediafeed.core.designsystem.component.LoadingState
import com.composemediafeed.core.designsystem.component.MessageState
import com.composemediafeed.core.designsystem.component.PrimaryButton
import com.composemediafeed.core.designsystem.component.SecondaryButton
import com.composemediafeed.core.model.Creator
import com.composemediafeed.core.model.formatCount

@Composable
fun FriendsScreen(
    onOpenCreator: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FriendsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FriendsContent(state, viewModel::setQuery, viewModel::setFollowed, onOpenCreator, modifier)
}

@Composable
internal fun FriendsContent(
    state: FriendsUiState,
    onQuery: (String) -> Unit,
    onFollow: (Creator, Boolean) -> Unit,
    onOpenCreator: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        CmfTopBar(stringResource(R.string.friends_title))
        SearchField(onQuery)
        val creators = state.creators
        when {
            creators == null -> LoadingState()
            creators.isEmpty() -> MessageState(
                icon = Icons.Outlined.SearchOff,
                title = stringResource(R.string.friends_empty_title),
                body = stringResource(R.string.friends_empty_body),
            )
            else -> LazyColumn {
                items(creators, key = { it.id }) { creator ->
                    CreatorRow(creator, onFollow, onOpenCreator, Modifier.animateItem())
                }
            }
        }
    }
}

@Composable
private fun SearchField(onQuery: (String) -> Unit) {
    // El texto vive aquí para que escribir no dependa de la latencia del ViewModel.
    var text by rememberSaveable { mutableStateOf("") }
    fun update(value: String) {
        text = value
        onQuery(value)
    }
    OutlinedTextField(
        value = text,
        onValueChange = ::update,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 8.dp),
        placeholder = { Text(stringResource(R.string.friends_search)) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = {
            if (text.isNotEmpty()) {
                IconButton(onClick = { update("") }) {
                    Icon(Icons.Outlined.Clear, stringResource(R.string.friends_clear_search))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    )
}

@Composable
private fun CreatorRow(
    creator: Creator,
    onFollow: (Creator, Boolean) -> Unit,
    onOpenCreator: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clickable { onOpenCreator(creator.id) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(creator.displayName)
        Column(Modifier.weight(1f)) {
            Text(
                creator.displayName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                stringResource(R.string.friends_followers, creator.handle, formatCount(creator.followers)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (creator.isFollowed) {
            SecondaryButton(stringResource(R.string.friends_following), { onFollow(creator, false) })
        } else {
            PrimaryButton(stringResource(R.string.friends_follow), { onFollow(creator, true) })
        }
    }
}
