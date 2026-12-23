package com.composemediafeed.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.composemediafeed.core.data.SessionRepository
import com.composemediafeed.core.model.Session
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SignInMethod { EMAIL, PHONE }

data class SignInUiState(
    val method: SignInMethod = SignInMethod.EMAIL,
    val email: String = "",
    val password: String = "",
    val phone: String = "",
    /** Los errores no aparecen hasta el primer intento, para no regañar mientras se escribe. */
    val showErrors: Boolean = false,
    val isSubmitting: Boolean = false,
    val isDone: Boolean = false,
) {
    val emailError: Boolean get() = showErrors && !isValidEmail(email)
    val passwordError: Boolean get() = showErrors && !isValidPassword(password)
    val phoneError: Boolean get() = showErrors && !isValidPhone(phone)

    internal val isValid: Boolean
        get() = when (method) {
            SignInMethod.EMAIL -> isValidEmail(email) && isValidPassword(password)
            SignInMethod.PHONE -> isValidPhone(phone)
        }

    // La contraseña no debe acabar en ningún registro.
    override fun toString() = "SignInUiState(method=$method, showErrors=$showErrors, isDone=$isDone)"
}

/** Inicio de sesión simulado: valida los datos y crea un perfil local. La contraseña se descarta. */
@HiltViewModel
class SignInViewModel @Inject constructor(private val sessions: SessionRepository) : ViewModel() {
    private val _state = MutableStateFlow(SignInUiState())
    val state: StateFlow<SignInUiState> = _state.asStateFlow()

    fun selectMethod(method: SignInMethod) = _state.update { it.copy(method = method, showErrors = false) }
    fun setEmail(value: String) = _state.update { it.copy(email = value) }
    fun setPassword(value: String) = _state.update { it.copy(password = value) }
    fun setPhone(value: String) = _state.update { it.copy(phone = value) }

    fun submit() {
        val form = _state.value
        if (form.isSubmitting || form.isDone) return
        if (!form.isValid) {
            _state.update { it.copy(showErrors = true) }
            return
        }
        val session: Session = when (form.method) {
            SignInMethod.EMAIL -> sessionFromEmail(form.email)
            SignInMethod.PHONE -> sessionFromPhone(form.phone)
        }
        _state.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            sessions.signIn(session)
            _state.value = SignInUiState(isDone = true)
        }
    }
}
