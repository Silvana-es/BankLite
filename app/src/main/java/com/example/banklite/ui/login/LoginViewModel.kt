package com.example.banklite.ui.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.banklite.data.model.AuthResult
import com.example.banklite.data.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/*
  ViewModel del inicio de sesión.
  Contiene la lógica de la pantalla y bloquea el acceso después de varios intentos fallidos.
  Nunca se escribe la contraseña en el Logcat.
 */
class LoginViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private var failedAttempts = 0

    init {
        viewModelScope.launch {
            repository.ensureDemoUser()
            val activeUser = repository.getActiveSession()
            if (activeUser != null) {
                _uiState.update { it.copy(loggedUser = activeUser) }
            }
        }
    }

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun login() {
        val current = _uiState.value
        if (current.isLoading || current.isBlocked) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = repository.login(current.username, current.password)) {
                is AuthResult.Success -> {
                    failedAttempts = 0
                    Log.d(TAG, "Inicio de sesión correcto")
                    _uiState.update {
                        it.copy(isLoading = false, password = "", loggedUser = result.username)
                    }
                }
                is AuthResult.InvalidInput -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                is AuthResult.InvalidCredentials -> {
                    failedAttempts++
                    Log.d(TAG, "Intento fallido número $failedAttempts")
                    val blocked = failedAttempts >= MAX_ATTEMPTS
                    if (blocked) startLockout()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            password = "",
                            isBlocked = blocked,
                            errorMessage = if (blocked) {
                                "Demasiados intentos. Intenta de nuevo en ${LOCKOUT_MS / 1000} segundos."
                            } else {
                                "Usuario o contraseña incorrectos"
                            }
                        )
                    }
                }
            }
        }
    }

    /* Desbloquea el acceso y reinicia el contador cuando pasa el tiempo de espera. */
    private fun startLockout() {
        viewModelScope.launch {
            delay(LOCKOUT_MS)
            failedAttempts = 0
            _uiState.update { it.copy(isBlocked = false, errorMessage = null) }
        }
    }

    fun logout() {
        repository.logout()
        _uiState.update { LoginUiState() }
    }

    private companion object {
        const val TAG = "BankLite"
        const val MAX_ATTEMPTS = 5
        const val LOCKOUT_MS = 30_000L
    }
}
