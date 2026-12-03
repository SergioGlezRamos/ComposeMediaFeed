package com.composemediafeed.core.data

import com.composemediafeed.core.database.CommentEntity
import com.composemediafeed.core.database.CreatorEntity
import com.composemediafeed.core.database.VideoWithCreator
import com.composemediafeed.core.model.Comment
import com.composemediafeed.core.model.Creator
import com.composemediafeed.core.model.Video

private fun Long.plusOneIf(condition: Boolean) = if (condition) this + 1 else this

internal fun CreatorEntity.toModel() = Creator(
    id = id,
    handle = handle,
    displayName = displayName,
    bio = bio,
    followers = followers.plusOneIf(isFollowed),
    following = following,
    isFollowed = isFollowed,
)

internal fun VideoWithCreator.toModel() = Video(
    id = video.id,
    creator = creator.toModel(),
    caption = video.caption,
    soundTitle = video.soundTitle,
    mediaUri = video.mediaUri,
    posterUri = video.posterUri,
    likes = video.baseLikes.plusOneIf(video.isLiked),
    comments = video.commentCount,
    saves = video.baseSaves.plusOneIf(video.isSaved),
    isLiked = video.isLiked,
    isSaved = video.isSaved,
    publishedAt = video.publishedAt,
)

internal fun CommentEntity.toModel() = Comment(
    id = id,
    videoId = videoId,
    authorName = authorName,
    text = text,
    likes = baseLikes.plusOneIf(isLiked),
    isLiked = isLiked,
    isMine = isMine,
    createdAt = createdAt,
)
