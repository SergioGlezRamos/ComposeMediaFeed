package com.composemediafeed.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.composemediafeed.R
import com.composemediafeed.core.navigation.CameraKey
import com.composemediafeed.core.navigation.FriendsKey
import com.composemediafeed.core.navigation.HomeKey
import com.composemediafeed.core.navigation.InboxKey
import com.composemediafeed.core.navigation.ProfileKey

private data class Tab(
    val key: NavKey,
    @StringRes val label: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

private val Tabs = listOf(
    Tab(HomeKey, R.string.tab_home, Icons.Outlined.Home, Icons.Filled.Home),
    Tab(FriendsKey, R.string.tab_friends, Icons.Outlined.Group, Icons.Filled.Group),
    Tab(InboxKey, R.string.tab_inbox, Icons.Outlined.Inbox, Icons.Filled.Inbox),
    Tab(ProfileKey, R.string.tab_profile, Icons.Outlined.Person, Icons.Filled.Person),
)

val TabKeys: List<NavKey> = Tabs.map { it.key }

@Composable
fun CmfBottomBar(selected: NavKey, onNavigate: (NavKey) -> Unit, modifier: Modifier = Modifier) {
    val colors = NavigationBarItemDefaults.colors(
        indicatorColor = Color.Transparent,
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.onSurface,
    )
    NavigationBar(modifier = modifier, containerColor = MaterialTheme.colorScheme.surface) {
        Tabs.forEachIndexed { index, tab ->
            // El botón de crear va en el centro y abre la cámara sin ser una pestaña.
            if (index == Tabs.size / 2) {
                NavigationBarItem(
                    selected = false,
                    onClick = { onNavigate(CameraKey) },
                    icon = {
                        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primary) {
                            Icon(Icons.Outlined.Add, contentDescription = null, Modifier.size(width = 40.dp, height = 24.dp))
                        }
                    },
                    label = { Text(stringResource(R.string.tab_create)) },
                    colors = colors,
                )
            }
            NavigationBarItem(
                selected = selected == tab.key,
                onClick = { onNavigate(tab.key) },
                icon = { Icon(if (selected == tab.key) tab.selectedIcon else tab.icon, contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
                colors = colors,
            )
        }
    }
}
