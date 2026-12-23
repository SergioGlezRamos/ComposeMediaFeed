package com.composemediafeed.feature.comments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composemediafeed.core.designsystem.component.Avatar
import com.composemediafeed.core.designsystem.component.LoadingState
import com.composemediafeed.core.designsystem.component.MessageState
import com.composemediafeed.core.model.Comment
import com.composemediafeed.core.model.formatAge
import com.composemediafeed.core.model.formatCount

/** Añade los comentarios a una pantalla de vídeo. [content] recibe la función que abre la hoja. */
@Composable
fun WithCommentsSheet(content: @Composable (openComments: (videoId: String) -> Unit) -> Unit) {
    var openVideoId by rememberSaveable { mutableStateOf<String?>(null) }
    content { openVideoId = it }
    openVideoId?.let { CommentsSheet(videoId = it, onDismiss = { openVideoId = null }) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentsSheet(videoId: String, onDismiss: () -> Unit) {
    val viewModel = hiltViewModel<CommentsViewModel, CommentsViewModel.Factory>(key = "comments-$videoId") {
        it.create(videoId)
    }
    val comments by viewModel.comments.collectAsStateWithLifecycle()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        // Siempre se abre sobre un vídeo oscuro: los iconos del sistema deben seguir siendo claros.
        properties = ModalBottomSheetProperties(isAppearanceLightStatusBars = false, isAppearanceLightNavigationBars = false),
    ) {
        CommentsContent(
            comments = comments,
            onSend = viewModel::send,
            onLike = viewModel::setLiked,
            onDelete = viewModel::delete,
            modifier = Modifier.fillMaxHeight(0.7f),
        )
    }
}

@Composable
internal fun CommentsContent(
    comments: List<Comment>?,
    onSend: (String) -> Unit,
    onLike: (Comment, Boolean) -> Unit,
    onDelete: (Comment) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val newestOwnId = comments?.firstOrNull { it.isMine }?.id
    LaunchedEffect(newestOwnId) { if (newestOwnId != null) listState.animateScrollToItem(0) }

    Column(modifier.fillMaxWidth().imePadding()) {
        Text(
            pluralStringResource(R.plurals.comments_title, comments.orEmpty().size, comments.orEmpty().size),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp),
        )
        Box(Modifier.weight(1f)) {
            when {
                comments == null -> LoadingState()
                comments.isEmpty() -> MessageState(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    title = stringResource(R.string.comments_empty_title),
                    body = stringResource(R.string.comments_empty_body),
                )
                else -> {
                    val now = remember(comments) { System.currentTimeMillis() }
                    LazyColumn(state = listState, contentPadding = PaddingValues(vertical = 8.dp)) {
                        items(comments, key = { it.id }) { comment ->
                            CommentRow(comment, now, onLike, onDelete, Modifier.animateItem())
                        }
                    }
                }
            }
        }
        CommentInput(onSend)
    }
}

@Composable
private fun CommentRow(
    comment: Comment,
    now: Long,
    onLike: (Comment, Boolean) -> Unit,
    onDelete: (Comment) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Avatar(comment.authorName, size = 36.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "${comment.authorName} · ${formatAge(comment.createdAt, now)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(comment.text, style = MaterialTheme.typography.bodyMedium)
        }
        if (comment.isMine) {
            IconButton(onClick = { onDelete(comment) }) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    stringResource(R.string.comments_delete),
                    Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconToggleButton(checked = comment.isLiked, onCheckedChange = { onLike(comment, it) }) {
                Icon(
                    if (comment.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    stringResource(R.string.comments_like),
                    Modifier.size(20.dp),
                )
            }
            if (comment.likes > 0) Text(formatCount(comment.likes), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun CommentInput(onSend: (String) -> Unit, modifier: Modifier = Modifier) {
    var draft by rememberSaveable { mutableStateOf("") }
    val canSend = draft.isNotBlank()
    fun send() {
        if (!canSend) return
        onSend(draft)
        draft = ""
    }
    OutlinedTextField(
        value = draft,
        onValueChange = { draft = it.take(MAX_COMMENT_LENGTH) },
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text(stringResource(R.string.comments_placeholder)) },
        trailingIcon = {
            IconButton(onClick = ::send, enabled = canSend) {
                Icon(Icons.AutoMirrored.Filled.Send, stringResource(R.string.comments_send))
            }
        },
        maxLines = 3,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(onSend = { send() }),
    )
}
