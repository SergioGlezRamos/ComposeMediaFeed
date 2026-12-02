package com.composemediafeed.core.database

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation

@Entity(tableName = "creators")
data class CreatorEntity(
    @PrimaryKey val id: String,
    val handle: String,
    val displayName: String,
    val bio: String,
    val followers: Long,
    val following: Long,
    val isFollowed: Boolean = false,
)

@Entity(
    tableName = "videos",
    foreignKeys = [
        ForeignKey(
            entity = CreatorEntity::class,
            parentColumns = ["id"],
            childColumns = ["creatorId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("creatorId")],
)
data class VideoEntity(
    @PrimaryKey val id: String,
    val creatorId: String,
    val caption: String,
    val soundTitle: String,
    val mediaUri: String,
    val posterUri: String?,
    /** Contadores sin incluir la interacción propia, que se guarda en [isLiked] e [isSaved]. */
    val baseLikes: Long,
    val baseSaves: Long,
    val commentCount: Long,
    val publishedAt: Long,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
)

data class VideoWithCreator(
    @Embedded val video: VideoEntity,
    @Relation(parentColumns = ["creatorId"], entityColumns = ["id"]) val creator: CreatorEntity,
)

@Entity(
    tableName = "comments",
    foreignKeys = [
        ForeignKey(
            entity = VideoEntity::class,
            parentColumns = ["id"],
            childColumns = ["videoId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("videoId")],
)
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: String,
    val authorName: String,
    val text: String,
    val baseLikes: Long,
    val createdAt: Long,
    val isLiked: Boolean = false,
    val isMine: Boolean = false,
)
