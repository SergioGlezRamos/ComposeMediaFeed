package com.composemediafeed.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattingTest {
    @Test
    fun `abrevia los contadores sin redondear hacia arriba`() {
        val expected = mapOf(
            0L to "0", 999L to "999", 1_000L to "1 K", 1_290L to "1,2 K", 9_999L to "9,9 K",
            34_500L to "34 K", 999_999L to "999 K", 5_600_000L to "5,6 M",
        )
        assertEquals(expected, expected.mapValues { (value, _) -> formatCount(value) })
    }

    @Test
    fun `expresa la antiguedad en la unidad mas grande posible`() {
        val minute = 60_000L
        fun age(minutes: Long) = formatAge(createdAt = 0, now = minutes * minute)
        assertEquals(listOf("ahora", "59 min", "1 h", "23 h", "6 d", "2 sem"),
            listOf(age(0), age(59), age(60), age(60 * 24 - 1), age(60 * 24 * 6), age(60 * 24 * 14)))
    }

    @Test
    fun `trata una fecha futura como ahora`() = assertEquals("ahora", formatAge(createdAt = 10_000_000, now = 0))
}
