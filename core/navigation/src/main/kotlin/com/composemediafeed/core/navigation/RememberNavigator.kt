package com.composemediafeed.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator

class NavigationHost internal constructor(
    val navigator: Navigator,
    private val backStacks: List<NavBackStack<NavKey>>,
) {
    /** Entradas que debe pintar NavDisplay. Cada pestaña guarda su estado y sus ViewModel por separado. */
    @Composable
    fun entries(entryProvider: (NavKey) -> NavEntry<NavKey>): List<NavEntry<NavKey>> {
        val decorated = backStacks.map { stack ->
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(rememberSaveableStateHolder()),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider,
            )
        }
        return navigator.stacksInUse.flatMap { decorated[it] }
    }
}

@Composable
fun rememberNavigationHost(tabs: List<NavKey>): NavigationHost {
    val selectedTab = rememberSaveable { mutableIntStateOf(0) }
    val stacks = tabs.map { rememberNavBackStack(it) }
    return remember(tabs) { NavigationHost(Navigator(tabs, selectedTab, stacks), stacks) }
}
