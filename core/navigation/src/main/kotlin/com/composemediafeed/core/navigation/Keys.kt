package com.composemediafeed.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object HomeKey : NavKey
@Serializable data object FriendsKey : NavKey
@Serializable data object InboxKey : NavKey
@Serializable data object ProfileKey : NavKey

@Serializable data object CameraKey : NavKey
@Serializable data object SignInKey : NavKey
@Serializable data object SettingsKey : NavKey

@Serializable data class CreatorKey(val creatorId: String) : NavKey

/** Lista de vídeos a pantalla completa, abierta desde una cuadrícula en [startVideoId]. */
@Serializable data class VideoListKey(
    val source: Source,
    val startVideoId: String,
    val creatorId: String? = null,
) : NavKey {
    enum class Source { CREATOR, SAVED, LIKED }
}
