package com.baldosita.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.baldosita.app.data.local.TokenManager
import com.baldosita.app.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    // Estados de la UI (Cargando, Éxito, Error)
    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onLoginClick(user: String, pass: String) {
        // Validacion básica
        if (user.isBlank() || pass.isBlank()) {
            _uiState.value = LoginUiState.Error("Por favor completa los campos")
            return
        }

        _uiState.value = LoginUiState.Loading

        viewModelScope.launch {
            val result = repository.login(user, pass)

            result.onSuccess { authResponse ->
                // ¡Éxito! Guardamos el token seguro
                tokenManager.saveToken(authResponse.token)
                _uiState.value = LoginUiState.Success
            }.onFailure { error ->
                _uiState.value = LoginUiState.Error(error.message ?: "Error desconocido")
            }
        }
    }

    // Reiniciar estado (útil si falla y quieres intentar de nuevo)
    fun resetState() {
        _uiState.value = LoginUiState.Idle
    }

    fun onGoogleLogin(googleIdToken: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading

            val result = repository.loginWithGoogle(googleIdToken)

            result.onSuccess { authResponse ->
                tokenManager.saveToken(authResponse.token)
                _uiState.value = LoginUiState.Success
            }.onFailure { error ->
                _uiState.value = LoginUiState.Error(error.message ?: "Falló Google Login")
            }
        }
    }
}

// Representa los estados posibles de la pantalla
sealed class LoginUiState {
    object Idle : LoginUiState()      // Esperando acción
    object Loading : LoginUiState()   // Girando el spinner
    object Success : LoginUiState()   // Login correcto -> Navegar
    data class Error(val msg: String) : LoginUiState() // Mostrar error
}

// Fábrica para poder inyectar dependencias al ViewModel (Vital si no usamos Hilt)
class LoginViewModelFactory(
    private val repository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(repository, tokenManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}