package com.composemediafeed.core.data

import com.composemediafeed.core.data.seed.Seeder
import com.composemediafeed.core.database.CommentDao
import com.composemediafeed.core.database.CommentEntity
import com.composemediafeed.core.database.CreatorDao
import com.composemediafeed.core.database.VideoDao
import com.composemediafeed.core.database.VideoEntity
import com.composemediafeed.core.database.VideoWithCreator
import com.composemediafeed.core.model.CURRENT_USER_ID
import com.composemediafeed.core.model.Comment
import com.composemediafeed.core.model.Creator
import com.composemediafeed.core.model.Notification
import com.composemediafeed.core.model.Video
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

internal class LocalVideoRepository @Inject constructor(
    private val dao: VideoDao,
    private val seeder: Seeder,
) : VideoRepository {
    override fun forYou() = dao.observeAll().toModels()
    override fun following() = dao.observeFollowed().toModels()
    override fun byCreator(creatorId: String) = dao.observeByCreator(creatorId).toModels()
    override fun saved() = dao.observeSaved().toModels()
    override fun liked() = dao.observeLiked().toModels()

    override suspend fun setLiked(videoId: String, liked: Boolean) = dao.setLiked(videoId, liked)
    override suspend fun setSaved(videoId: String, saved: Boolean) = dao.setSaved(videoId, saved)

    override suspend fun publish(mediaUri: String, posterUri: String?, caption: String) {
        seeder.ensureSeeded()
        dao.insertAll(
            listOf(
                VideoEntity(
                    id = UUID.randomUUID().toString(),
                    creatorId = CURRENT_USER_ID,
                    caption = caption.trim(),
                    soundTitle = "Sonido original",
                    mediaUri = mediaUri,
                    posterUri = posterUri,
                    baseLikes = 0,
                    baseSaves = 0,
                    commentCount = 0,
                    publishedAt = System.currentTimeMillis(),
                ),
            ),
        )
    }

    private fun Flow<List<VideoWithCreator>>.toModels(): Flow<List<Video>> =
        map { videos -> videos.map { it.toModel() } }.onStart { seeder.ensureSeeded() }
}

internal class LocalCreatorRepository @Inject constructor(
    private val dao: CreatorDao,
    private val seeder: Seeder,
) : CreatorRepository {
    override fun creator(id: String): Flow<Creator?> =
        dao.observe(id).map { it?.toModel() }.onStart { seeder.ensureSeeded() }

    override fun others(): Flow<List<Creator>> =
        dao.observeAllExcept(CURRENT_USER_ID).map { list -> list.map { it.toModel() } }.onStart { seeder.ensureSeeded() }

    override suspend fun setFollowed(creatorId: String, followed: Boolean) = dao.setFollowed(creatorId, followed)
}

internal class LocalCommentRepository @Inject constructor(
    private val commentDao: CommentDao,
    private val creatorDao: CreatorDao,
    private val seeder: Seeder,
) : CommentRepository {
    override fun comments(videoId: String): Flow<List<Comment>> =
        commentDao.observe(videoId).map { list -> list.map { it.toModel() } }.onStart { seeder.ensureSeeded() }

    override suspend fun add(videoId: String, text: String) {
        val author = creatorDao.observe(CURRENT_USER_ID).first()?.displayName.orEmpty()
        commentDao.publish(
            CommentEntity(
                videoId = videoId,
                authorName = author,
                text = text.trim(),
                baseLikes = 0,
                createdAt = System.currentTimeMillis(),
                isMine = true,
            ),
        )
    }

    override suspend fun setLiked(commentId: Long, liked: Boolean) = commentDao.setLiked(commentId, liked)

    override suspend fun deleteOwn(comment: Comment) = commentDao.deleteOwnFrom(comment.videoId, comment.id)
}

/** Avisos de demostración: no hay servidor que genere actividad real. */
internal class DemoNotificationRepository @Inject constructor(
    private val creators: CreatorRepository,
) : NotificationRepository {
    private val openedAt = System.currentTimeMillis()

    override fun notifications(): Flow<List<Notification>> = creators.others().map { list ->
        list.mapIndexed { index, creator ->
            Notification(
                id = "demo-${creator.id}",
                kind = Notification.Kind.entries[index % Notification.Kind.entries.size],
                actor = creator,
                createdAt = openedAt - (index * 5L + 1) * 3_600_000,
            )
        }
    }
}
