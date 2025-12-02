package com.baldosita.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.baldosita.app.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onRegisterClick(user: String, email: String, pass: String) {
        if (user.isBlank() || email.isBlank() || pass.isBlank()) {
            _uiState.update { RegisterUiState.Error("Completa todos los campos") }
            return
        }

        viewModelScope.launch {
            _uiState.update { RegisterUiState.Loading }

            val result = repository.register(user, email, pass)

            result.onSuccess {
                _uiState.update { RegisterUiState.Success }
            }.onFailure { error ->
                _uiState.update { RegisterUiState.Error(error.message ?: "Falló el registro") }
            }
        }
    }

    // Función para limpiar el estado al salir de la pantalla
    fun resetState() {
        _uiState.update { RegisterUiState.Idle }
    }
}

sealed class RegisterUiState {
    object Idle : RegisterUiState()
    object Loading : RegisterUiState()
    object Success : RegisterUiState()
    data class Error(val msg: String) : RegisterUiState()
}

class RegisterViewModelFactory(private val repository: AuthRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RegisterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RegisterViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}