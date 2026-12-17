package com.composemediafeed.core.data

import com.composemediafeed.core.model.Comment
import com.composemediafeed.core.model.Creator
import com.composemediafeed.core.model.Notification
import com.composemediafeed.core.model.Session
import com.composemediafeed.core.model.Settings
import com.composemediafeed.core.model.ThemeMode
import com.composemediafeed.core.model.Video
import kotlinx.coroutines.flow.Flow

interface VideoRepository {
    fun forYou(): Flow<List<Video>>
    fun following(): Flow<List<Video>>
    fun byCreator(creatorId: String): Flow<List<Video>>
    fun saved(): Flow<List<Video>>
    fun liked(): Flow<List<Video>>
    suspend fun setLiked(videoId: String, liked: Boolean)
    suspend fun setSaved(videoId: String, saved: Boolean)

    /** Añade al perfil propio un vídeo que ya está guardado en el dispositivo. */
    suspend fun publish(mediaUri: String, posterUri: String?, caption: String)
}

interface CreatorRepository {
    fun creator(id: String): Flow<Creator?>

    /** Todos los creadores menos la persona que usa la app. */
    fun others(): Flow<List<Creator>>
    suspend fun setFollowed(creatorId: String, followed: Boolean)
}

interface CommentRepository {
    fun comments(videoId: String): Flow<List<Comment>>
    suspend fun add(videoId: String, text: String)
    suspend fun setLiked(commentId: Long, liked: Boolean)
    suspend fun deleteOwn(comment: Comment)
}

interface NotificationRepository {
    fun notifications(): Flow<List<Notification>>
}

interface SessionRepository {
    /** `null` cuando no hay ninguna sesión iniciada. */
    val session: Flow<Session?>
    suspend fun signIn(session: Session)
    suspend fun signOut()
}

interface SettingsRepository {
    val settings: Flow<Settings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setAutoplay(enabled: Boolean)
    suspend fun setStartMuted(enabled: Boolean)
}
