package com.composemediafeed.core.navigation

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavKey

/**
 * Navegación con una pila por pestaña. Al cambiar de pestaña cada pila conserva su contenido, y al
 * retroceder desde la raíz de cualquier otra se vuelve a la primera.
 */
class Navigator(
    val tabs: List<NavKey>,
    selectedTabState: MutableState<Int>,
    private val stacks: List<MutableList<NavKey>>,
) {
    private var selectedIndex by selectedTabState

    val selectedTab: NavKey get() = tabs[selectedIndex]
    val current: NavKey get() = stacks[selectedIndex].last()
    val isAtTabRoot: Boolean get() = stacks[selectedIndex].size == 1

    /** Índices de las pilas visibles: la inicial queda siempre debajo para poder volver a ella. */
    internal val stacksInUse: List<Int> get() = if (selectedIndex == 0) listOf(0) else listOf(0, selectedIndex)

    /** Abre [key]. Si es una pestaña, la selecciona; si ya estaba seleccionada, vuelve a su raíz. */
    fun navigate(key: NavKey) {
        val tab = tabs.indexOf(key)
        when {
            tab == -1 -> if (current != key) stacks[selectedIndex].add(key)
            tab == selectedIndex -> popToRoot()
            else -> selectedIndex = tab
        }
    }

    /** Devuelve `false` si no queda nada a lo que volver dentro de la app. */
    fun back(): Boolean {
        val stack = stacks[selectedIndex]
        return when {
            stack.size > 1 -> { stack.removeAt(stack.lastIndex); true }
            selectedIndex != 0 -> { selectedIndex = 0; true }
            else -> false
        }
    }

    private fun popToRoot() {
        val stack = stacks[selectedIndex]
        while (stack.size > 1) stack.removeAt(stack.lastIndex)
    }
}
