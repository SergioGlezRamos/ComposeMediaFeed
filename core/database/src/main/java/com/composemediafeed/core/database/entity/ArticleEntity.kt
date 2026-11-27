package com.composemediafeed.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val author: String,
    val imageUrl: String,
    val category: String,
    val publishedAt: String,
    val likesCount: Int,
    val commentsCount: Int,
    val savedAtTimestamp: Long = System.currentTimeMillis()
)
