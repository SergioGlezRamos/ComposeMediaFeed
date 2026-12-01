package com.composemediafeed.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Test

class AvatarTest {
    @Test
    fun `usa las iniciales de las dos primeras palabras`() = assertEquals("NV", initialsOf("nora vidal ruiz"))

    @Test
    fun `admite una sola palabra y espacios sobrantes`() = assertEquals("L", initialsOf("  Leo "))

    @Test
    fun `muestra un interrogante si no hay nombre`() = assertEquals("?", initialsOf(" "))
}
