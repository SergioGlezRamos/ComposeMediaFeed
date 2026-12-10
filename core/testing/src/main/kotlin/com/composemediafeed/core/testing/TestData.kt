package com.composemediafeed.core.testing

import com.composemediafeed.core.model.Creator
import com.composemediafeed.core.model.Video

fun testCreator(id: String = "nora", followed: Boolean = false, name: String = "Nora Vidal") =
    Creator(id, "@$id", name, "Bio", followers = 100, following = 10, isFollowed = followed)

fun testVideo(id: String = "waves", creator: Creator = testCreator(), liked: Boolean = false, saved: Boolean = false) =
    Video(
        id = id,
        creator = creator,
        caption = "Vídeo $id",
        soundTitle = "Sonido",
        mediaUri = "asset:///videos/$id.mp4",
        posterUri = null,
        likes = 10,
        comments = 2,
        saves = 3,
        isLiked = liked,
        isSaved = saved,
        publishedAt = 0,
    )
