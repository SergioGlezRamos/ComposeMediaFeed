package com.composemediafeed.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class NetworkArticle(
    val id: String,
    val title: String,
    val summary: String,
    val author: String,
    val imageUrl: String,
    val category: String,
    val publishedAt: String,
    val likesCount: Int,
    val commentsCount: Int
)

@Serializable
data class NetworkReel(
    val id: String,
    val title: String,
    val videoUrl: String,
    val thumbnailUrl: String,
    val creatorName: String,
    val creatorAvatarUrl: String,
    val likesCount: Int,
    val sharesCount: Int,
    val durationSeconds: Int
)
