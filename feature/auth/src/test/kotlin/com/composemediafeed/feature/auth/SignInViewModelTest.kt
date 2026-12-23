package com.composemediafeed.feature.auth

import com.composemediafeed.core.testing.FakeSessionRepository
import com.composemediafeed.core.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SignInViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    private val sessions = FakeSessionRepository()
    private val viewModel by lazy { SignInViewModel(sessions) }

    @Test
    fun `no muestra errores antes del primer intento`() {
        viewModel.setEmail("ana")
        assertFalse(viewModel.state.value.emailError)
        viewModel.submit()
        assertTrue(viewModel.state.value.emailError && viewModel.state.value.passwordError)
        assertNull(sessions.session.value)
    }

    @Test
    fun `inicia sesion y olvida la contraseña`() {
        viewModel.setEmail("ana@correo.es")
        viewModel.setPassword("secreta123")
        assertFalse("secreta123" in viewModel.state.value.toString())
        viewModel.submit()
        assertEquals("@ana", sessions.session.value?.handle)
        assertEquals(SignInUiState(isDone = true), viewModel.state.value)
    }

    @Test
    fun `cambiar de metodo limpia los errores`() {
        viewModel.submit()
        viewModel.selectMethod(SignInMethod.PHONE)
        assertFalse(viewModel.state.value.phoneError)
        viewModel.setPhone("612345678")
        viewModel.submit()
        assertEquals("@usuario5678", sessions.session.value?.handle)
    }
}
