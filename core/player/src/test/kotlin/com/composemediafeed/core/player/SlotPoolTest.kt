package com.composemediafeed.core.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SlotPoolTest {
    @Test
    fun `carga la pagina actual antes que sus vecinas`() =
        assertEquals(listOf(4, 5, 3), SlotPool.pagesToLoad(current = 4, pageCount = 10))

    @Test
    fun `no se sale de la lista`() {
        assertEquals(listOf(0, 1), SlotPool.pagesToLoad(current = 0, pageCount = 10))
        assertEquals(listOf(9, 8), SlotPool.pagesToLoad(current = 9, pageCount = 10))
        assertEquals(listOf(0), SlotPool.pagesToLoad(current = 0, pageCount = 1))
        assertTrue(SlotPool.pagesToLoad(current = 0, pageCount = 0).isEmpty())
    }

    @Test
    fun `las paginas cargadas nunca comparten reproductor`() {
        for (page in 0 until 20) {
            val slots = SlotPool.pagesToLoad(page, pageCount = 20).map(SlotPool::slotOf)
            assertEquals(slots.size, slots.toSet().size)
        }
    }
}
