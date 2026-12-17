package com.composemediafeed.core.testing

import com.composemediafeed.core.data.CommentRepository
import com.composemediafeed.core.data.CreatorRepository
import com.composemediafeed.core.data.NotificationRepository
import com.composemediafeed.core.data.SessionRepository
import com.composemediafeed.core.data.SettingsRepository
import com.composemediafeed.core.data.VideoRepository
import com.composemediafeed.core.model.CURRENT_USER_ID
import com.composemediafeed.core.model.Comment
import com.composemediafeed.core.model.Creator
import com.composemediafeed.core.model.Notification
import com.composemediafeed.core.model.Session
import com.composemediafeed.core.model.Settings
import com.composemediafeed.core.model.ThemeMode
import com.composemediafeed.core.model.Video
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeVideoRepository(initial: List<Video> = emptyList()) : VideoRepository {
    val videos = MutableStateFlow(initial)

    override fun forYou(): Flow<List<Video>> = videos
    override fun following() = filtered { it.creator.isFollowed }
    override fun byCreator(creatorId: String) = filtered { it.creator.id == creatorId }
    override fun saved() = filtered { it.isSaved }
    override fun liked() = filtered { it.isLiked }

    override suspend fun setLiked(videoId: String, liked: Boolean) = change(videoId) { it.copy(isLiked = liked) }
    override suspend fun setSaved(videoId: String, saved: Boolean) = change(videoId) { it.copy(isSaved = saved) }

    override suspend fun publish(mediaUri: String, posterUri: String?, caption: String) = videos.update {
        it + testVideo("published-${it.size}", testCreator(CURRENT_USER_ID)).copy(mediaUri = mediaUri, posterUri = posterUri, caption = caption)
    }

    private fun filtered(predicate: (Video) -> Boolean) = videos.map { it.filter(predicate) }

    private fun change(id: String, transform: (Video) -> Video) =
        videos.update { list -> list.map { if (it.id == id) transform(it) else it } }
}

class FakeCreatorRepository(initial: List<Creator> = emptyList()) : CreatorRepository {
    val creators = MutableStateFlow(initial)

    override fun creator(id: String): Flow<Creator?> = creators.map { list -> list.find { it.id == id } }
    override fun others(): Flow<List<Creator>> = creators.map { list -> list.filter { it.id != CURRENT_USER_ID } }
    override suspend fun setFollowed(creatorId: String, followed: Boolean) =
        creators.update { list -> list.map { if (it.id == creatorId) it.copy(isFollowed = followed) else it } }
}

class FakeCommentRepository(initial: List<Comment> = emptyList()) : CommentRepository {
    val comments = MutableStateFlow(initial)

    override fun comments(videoId: String): Flow<List<Comment>> =
        comments.map { list -> list.filter { it.videoId == videoId } }

    override suspend fun add(videoId: String, text: String) = comments.update {
        it + Comment(it.size + 1L, videoId, "Yo", text, likes = 0, isLiked = false, isMine = true, createdAt = 0)
    }

    override suspend fun setLiked(commentId: Long, liked: Boolean) =
        comments.update { list -> list.map { if (it.id == commentId) it.copy(isLiked = liked) else it } }

    override suspend fun deleteOwn(comment: Comment) = comments.update { list -> list - comment }
}

class FakeNotificationRepository(initial: List<Notification> = emptyList()) : NotificationRepository {
    val items = MutableStateFlow(initial)
    override fun notifications(): Flow<List<Notification>> = items
}

class FakeSessionRepository(initial: Session? = null) : SessionRepository {
    override val session = MutableStateFlow(initial)
    override suspend fun signIn(session: Session) { this.session.value = session }
    override suspend fun signOut() { session.value = null }
}

class FakeSettingsRepository(initial: Settings = Settings()) : SettingsRepository {
    override val settings = MutableStateFlow(initial)
    override suspend fun setThemeMode(mode: ThemeMode) = settings.update { it.copy(themeMode = mode) }
    override suspend fun setAutoplay(enabled: Boolean) = settings.update { it.copy(autoplay = enabled) }
    override suspend fun setStartMuted(enabled: Boolean) = settings.update { it.copy(startMuted = enabled) }
}
