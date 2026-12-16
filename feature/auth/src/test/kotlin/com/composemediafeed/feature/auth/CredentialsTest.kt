package com.composemediafeed.feature.auth

import com.composemediafeed.core.model.Session
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CredentialsTest {
    @Test
    fun `valida correos`() {
        listOf("ana@correo.es", "a.b+c@sub.dominio.com", " ana@correo.es ").forEach { assertTrue(it, isValidEmail(it)) }
        listOf("", "ana", "ana@", "@correo.es", "ana@correo", "ana@correo..es", "a b@c.es").forEach { assertFalse(it, isValidEmail(it)) }
    }

    @Test
    fun `exige letras y numeros en la contraseña`() {
        assertTrue(isValidPassword("abcdefg1"))
        listOf("abc1", "abcdefgh", "12345678").forEach { assertFalse(it, isValidPassword(it)) }
    }

    @Test
    fun `valida telefonos con prefijo y separadores`() {
        listOf("612345678", "+34 612 345 678", "612-345-678").forEach { assertTrue(it, isValidPhone(it)) }
        listOf("", "12345678", "61234567a", "1234567890123456", "612+345678").forEach { assertFalse(it, isValidPhone(it)) }
    }

    @Test
    fun `deriva el perfil de los datos de acceso`() {
        assertEquals(Session("Ana Lopez", "@ana.lopez"), sessionFromEmail("Ana.Lopez+demo@correo.es"))
        assertEquals(Session("Usuario 5678", "@usuario5678"), sessionFromPhone("+34 612 345 678"))
    }
}
