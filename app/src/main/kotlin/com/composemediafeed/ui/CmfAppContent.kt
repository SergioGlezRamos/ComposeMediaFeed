package com.composemediafeed.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowCompat
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.composemediafeed.R
import com.composemediafeed.core.designsystem.component.MessageState
import com.composemediafeed.core.designsystem.theme.CmfTheme
import com.composemediafeed.core.navigation.CameraKey
import com.composemediafeed.core.navigation.CreatorKey
import com.composemediafeed.core.navigation.FriendsKey
import com.composemediafeed.core.navigation.HomeKey
import com.composemediafeed.core.navigation.InboxKey
import com.composemediafeed.core.navigation.Navigator
import com.composemediafeed.core.navigation.ProfileKey
import com.composemediafeed.core.navigation.SignInKey
import com.composemediafeed.core.navigation.VideoListKey
import com.composemediafeed.core.navigation.rememberNavigationHost
import com.composemediafeed.feature.auth.SignInPrompt
import com.composemediafeed.feature.auth.SignInScreen
import com.composemediafeed.feature.camera.CameraScreen
import com.composemediafeed.feature.comments.WithCommentsSheet
import com.composemediafeed.feature.creator.CreatorScreen
import com.composemediafeed.feature.creator.VideoListScreen
import com.composemediafeed.feature.feed.FeedScreen
import com.composemediafeed.feature.friends.FriendsScreen
import com.composemediafeed.feature.inbox.InboxScreen

@Composable
fun CmfAppContent(darkTheme: Boolean) {
    val host = rememberNavigationHost(TabKeys)
    val navigator = host.navigator
    // Las pantallas de vídeo son siempre oscuras, sea cual sea el tema elegido.
    val dark = darkTheme || navigator.current.isImmersive

    SystemBarIcons(dark)
    CmfTheme(darkTheme = dark) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                if (navigator.isAtTabRoot) CmfBottomBar(navigator.selectedTab, navigator::navigate)
            },
        ) { padding ->
            NavDisplay(
                entries = host.entries(appEntries(navigator)),
                onBack = { navigator.back() },
                transitionSpec = { ScreenFade },
                popTransitionSpec = { ScreenFade },
                modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
            )
        }
    }
}

private val ScreenFade = fadeIn(tween(180)) togetherWith fadeOut(tween(180))

private val NavKey.isImmersive: Boolean get() = this is HomeKey || this is VideoListKey || this is CameraKey

private fun appEntries(navigator: Navigator): (NavKey) -> NavEntry<NavKey> = entryProvider(fallback = ::placeholder) {
    entry<HomeKey> {
        WithCommentsSheet { openComments ->
            FeedScreen(
                onOpenCreator = { navigator.navigate(CreatorKey(it)) },
                onFindCreators = { navigator.navigate(FriendsKey) },
                onOpenComments = { openComments(it.id) },
            )
        }
    }
    entry<CreatorKey> { key ->
        CreatorScreen(
            creatorId = key.creatorId,
            onBack = { navigator.back() },
            onOpenVideo = { navigator.navigate(VideoListKey(VideoListKey.Source.CREATOR, it.id, key.creatorId)) },
        )
    }
    entry<FriendsKey> { FriendsScreen(onOpenCreator = { navigator.navigate(CreatorKey(it)) }) }
    entry<InboxKey> { InboxScreen(onOpenCreator = { navigator.navigate(CreatorKey(it)) }) }
    entry<CameraKey> {
        CameraScreen(
            onClose = { navigator.back() },
            onPublished = {
                navigator.back()
                navigator.navigate(ProfileKey)
            },
            onSignIn = { navigator.navigate(SignInKey) },
        )
    }
    entry<ProfileKey> { SignInPrompt(onSignIn = { navigator.navigate(SignInKey) }) }
    entry<SignInKey> { SignInScreen(onBack = { navigator.back() }, onSignedIn = { navigator.back() }) }
    entry<VideoListKey> { key ->
        WithCommentsSheet { openComments ->
            VideoListScreen(
                key = key,
                onBack = { navigator.back() },
                onOpenCreator = { navigator.navigate(CreatorKey(it)) },
                onOpenComments = { openComments(it.id) },
            )
        }
    }
}

private fun placeholder(key: NavKey) = NavEntry(key) {
    MessageState(
        icon = Icons.Outlined.Construction,
        title = stringResource(R.string.placeholder_title),
        body = stringResource(R.string.placeholder_body),
    )
}

@Composable
private fun SystemBarIcons(dark: Boolean) {
    val window = LocalActivity.current?.window ?: return
    LaunchedEffect(window, dark) {
        WindowCompat.getInsetsController(window, window.decorView).run {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}
