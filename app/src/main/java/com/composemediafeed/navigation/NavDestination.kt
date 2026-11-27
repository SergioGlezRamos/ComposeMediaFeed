package com.composemediafeed.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavDestination(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Feed : NavDestination("feed", "Feed", Icons.Outlined.Newspaper)
    data object Reels : NavDestination("reels", "Reels", Icons.Outlined.VideoLibrary)
    data object Insights : NavDestination("insights", "Insights", Icons.Outlined.AutoAwesome)
    data object Saved : NavDestination("saved", "Guardados", Icons.Outlined.Bookmark)

    companion object {
        val items = listOf(Feed, Reels, Insights, Saved)
    }
}
