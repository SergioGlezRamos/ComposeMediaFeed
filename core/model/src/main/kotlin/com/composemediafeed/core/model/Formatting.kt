package com.composemediafeed.core.model

import java.util.Locale

/** Abrevia un contador: 950, 1,2 K, 34 K, 5,6 M. Trunca para no anunciar más de lo que hay. */
fun formatCount(value: Long): String = when {
    value < 1_000 -> value.toString()
    value < 1_000_000 -> abbreviate(value, 1_000, "K")
    else -> abbreviate(value, 1_000_000, "M")
}

private fun abbreviate(value: Long, unit: Long, suffix: String): String {
    val tenths = value * 10 / unit
    val number = if (tenths >= 100 || tenths % 10 == 0L) {
        (tenths / 10).toString()
    } else {
        String.format(Locale.ROOT, "%d,%d", tenths / 10, tenths % 10)
    }
    return "$number $suffix"
}

/** Antigüedad compacta de un instante: ahora, 5 min, 3 h, 2 d, 4 sem. */
fun formatAge(createdAt: Long, now: Long): String {
    val minutes = (now - createdAt).coerceAtLeast(0) / 60_000
    return when {
        minutes < 1 -> "ahora"
        minutes < 60 -> "$minutes min"
        minutes < 60 * 24 -> "${minutes / 60} h"
        minutes < 60 * 24 * 7 -> "${minutes / (60 * 24)} d"
        else -> "${minutes / (60 * 24 * 7)} sem"
    }
}
