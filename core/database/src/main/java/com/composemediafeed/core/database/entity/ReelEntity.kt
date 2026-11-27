package com.composemediafeed.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reels")
data class ReelEntity(
    @PrimaryKey val id: String,
    val title: String,
    val videoUrl: String,
    val thumbnailUrl: String,
    val creatorName: String,
    val creatorAvatarUrl: String,
    val likesCount: Int,
    val sharesCount: Int,
    val durationSeconds: Int,
    val savedAtTimestamp: Long = System.currentTimeMillis()
)
