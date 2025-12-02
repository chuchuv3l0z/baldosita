package com.baldosita.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.baldosita.app.data.local.TokenManager
import com.baldosita.app.data.model.ProfileResponse
import com.baldosita.app.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: ProfileRepository,
    private val tokenManager: TokenManager // Necesario para logout
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        cargarPerfil()
    }

    fun cargarPerfil() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            repository.getPerfil()
                .onSuccess { data ->
                    _uiState.update { it.copy(isLoading = false, profile = data) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
        }
    }

    fun actualizarPerfil(avatar: String, meta: Int) {
        viewModelScope.launch {
            // Opcional: poner isLoading = true si quieres bloquear la pantalla

            val result = repository.updatePerfil(avatar, meta)

            result.onSuccess {
                // ¡Éxito! Recargamos los datos para ver la meta nueva
                cargarPerfil()
            }.onFailure {
                // Si falla, podrías guardar el mensaje de error en el estado
                println("Error update: ${it.message}")
            }
        }
    }

    fun cerrarSesion() {
        tokenManager.clearToken() // ¡Borra el token seguro!
        // La navegación se maneja en la vista con un callback
    }
}

data class ProfileUiState(
    val isLoading: Boolean = false,
    val profile: ProfileResponse? = null,
    val error: String? = null
)

class ProfileViewModelFactory(
    private val repository: ProfileRepository,
    private val tokenManager: TokenManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(repository, tokenManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}