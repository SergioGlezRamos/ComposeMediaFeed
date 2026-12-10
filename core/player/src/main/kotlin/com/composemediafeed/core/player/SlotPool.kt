package com.composemediafeed.core.player

/**
 * Reparte un número fijo de reproductores entre las páginas cercanas a la visible.
 *
 * Con [SLOTS] ranuras y el reparto `página % SLOTS`, la página actual y sus dos vecinas usan siempre
 * reproductores distintos, y avanzar una página solo obliga a cargar un vídeo nuevo.
 */
internal object SlotPool {
    const val SLOTS = 3

    fun slotOf(page: Int): Int = page % SLOTS

    /** Páginas que deben estar cargadas. La actual va primero para que empiece a cargar antes. */
    fun pagesToLoad(current: Int, pageCount: Int): List<Int> =
        listOf(current, current + 1, current - 1).filter { it in 0 until pageCount }
}
