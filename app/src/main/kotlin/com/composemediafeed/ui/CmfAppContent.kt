package com.composemediafeed.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import com.composemediafeed.R
import com.composemediafeed.core.designsystem.component.MessageState
import com.composemediafeed.core.designsystem.theme.CmfTheme
import com.composemediafeed.core.navigation.HomeKey
import com.composemediafeed.core.navigation.rememberNavigationHost

@Composable
fun CmfAppContent(darkTheme: Boolean) {
    val host = rememberNavigationHost(TabKeys)
    val navigator = host.navigator
    val immersive = navigator.current == HomeKey

    CmfTheme(darkTheme = darkTheme || immersive) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                if (navigator.isAtTabRoot) CmfBottomBar(navigator.selectedTab, navigator::navigate)
            },
        ) { padding ->
            NavDisplay(
                entries = host.entries { key -> placeholder(key) },
                onBack = { navigator.back() },
                modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
            )
        }
    }
}

private fun placeholder(key: NavKey) = NavEntry(key) {
    Box(Modifier.fillMaxSize()) {
        MessageState(
            icon = Icons.Outlined.Construction,
            title = stringResource(R.string.placeholder_title),
            body = stringResource(R.string.placeholder_body),
        )
    }
}
