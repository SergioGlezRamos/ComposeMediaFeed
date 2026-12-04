package com.composemediafeed.core.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    @Transaction
    @Query("SELECT * FROM videos ORDER BY publishedAt DESC")
    fun observeAll(): Flow<List<VideoWithCreator>>

    @Transaction
    @Query(
        """
        SELECT videos.* FROM videos INNER JOIN creators ON creators.id = videos.creatorId
        WHERE creators.isFollowed = 1 ORDER BY videos.publishedAt DESC
        """,
    )
    fun observeFollowed(): Flow<List<VideoWithCreator>>

    @Transaction
    @Query("SELECT * FROM videos WHERE creatorId = :creatorId ORDER BY publishedAt DESC")
    fun observeByCreator(creatorId: String): Flow<List<VideoWithCreator>>

    @Transaction
    @Query("SELECT * FROM videos WHERE isSaved = 1 ORDER BY publishedAt DESC")
    fun observeSaved(): Flow<List<VideoWithCreator>>

    @Transaction
    @Query("SELECT * FROM videos WHERE isLiked = 1 ORDER BY publishedAt DESC")
    fun observeLiked(): Flow<List<VideoWithCreator>>

    @Query("SELECT COUNT(*) FROM videos")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(videos: List<VideoEntity>)

    @Query("UPDATE videos SET isLiked = :liked WHERE id = :id")
    suspend fun setLiked(id: String, liked: Boolean)

    @Query("UPDATE videos SET isSaved = :saved WHERE id = :id")
    suspend fun setSaved(id: String, saved: Boolean)
}

@Dao
interface CreatorDao {
    @Query("SELECT * FROM creators WHERE id = :id")
    fun observe(id: String): Flow<CreatorEntity?>

    @Query("SELECT * FROM creators WHERE id != :excludedId ORDER BY displayName COLLATE NOCASE")
    fun observeAllExcept(excludedId: String): Flow<List<CreatorEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(creators: List<CreatorEntity>)

    @Upsert
    suspend fun upsert(creator: CreatorEntity)

    @Query("UPDATE creators SET isFollowed = :followed WHERE id = :id")
    suspend fun setFollowed(id: String, followed: Boolean)
}

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments WHERE videoId = :videoId ORDER BY isMine DESC, createdAt DESC, id DESC")
    fun observe(videoId: String): Flow<List<CommentEntity>>

    @Insert
    suspend fun insertAll(comments: List<CommentEntity>)

    @Query("UPDATE comments SET isLiked = :liked WHERE id = :id")
    suspend fun setLiked(id: Long, liked: Boolean)

    @Query("UPDATE videos SET commentCount = commentCount + :delta WHERE id = :videoId")
    suspend fun changeCount(videoId: String, delta: Int)

    @Query("DELETE FROM comments WHERE id = :id AND isMine = 1")
    suspend fun deleteOwn(id: Long): Int

    @Transaction
    suspend fun publish(comment: CommentEntity) {
        insertAll(listOf(comment))
        changeCount(comment.videoId, 1)
    }

    @Transaction
    suspend fun deleteOwnFrom(videoId: String, id: Long) {
        if (deleteOwn(id) > 0) changeCount(videoId, -1)
    }
}
