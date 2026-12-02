package com.composemediafeed.core.model

/** Identificador del creador que representa a la persona que usa la app. */
const val CURRENT_USER_ID = "me"

data class Creator(
    val id: String,
    val handle: String,
    val displayName: String,
    val bio: String,
    val followers: Long,
    val following: Long,
    val isFollowed: Boolean,
)

data class Video(
    val id: String,
    val creator: Creator,
    val caption: String,
    val soundTitle: String,
    val mediaUri: String,
    val posterUri: String?,
    val likes: Long,
    val comments: Long,
    val saves: Long,
    val isLiked: Boolean,
    val isSaved: Boolean,
    val publishedAt: Long,
)

data class Comment(
    val id: Long,
    val videoId: String,
    val authorName: String,
    val text: String,
    val likes: Long,
    val isLiked: Boolean,
    val isMine: Boolean,
    val createdAt: Long,
)

data class Notification(
    val id: String,
    val kind: Kind,
    val actor: Creator,
    val createdAt: Long,
) {
    enum class Kind { LIKE, COMMENT, FOLLOW }
}

data class Session(val displayName: String, val handle: String)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class Settings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val autoplay: Boolean = true,
    val startMuted: Boolean = false,
)
