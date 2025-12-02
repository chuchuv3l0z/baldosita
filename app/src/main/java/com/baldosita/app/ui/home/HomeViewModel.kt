package com.baldosita.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.baldosita.app.data.model.Baldosa
import com.baldosita.app.repository.BaldosasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: BaldosasRepository) : ViewModel() {

    // Estados de la Home
    private val _uiState: MutableStateFlow<HomeUiState> = MutableStateFlow(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Init se ejecuta apenas se crea el ViewModel
    init {
        cargarBaldosas()
    }

    fun cargarBaldosas() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading

            repository.getBaldosas()
                .onSuccess { lista ->
                    if (lista.isEmpty()) {
                        _uiState.value = HomeUiState.Empty
                    } else {
                        _uiState.value = HomeUiState.Success(lista)
                    }
                }
                .onFailure { error ->
                    _uiState.value = HomeUiState.Error(error.message ?: "Error desconocido")
                }
        }
    }
    fun agregarBaldosa(mac: String, alias: String) {
        viewModelScope.launch {
            // Opcional: Podrías poner un estado de "Agregando..." si quisieras

            val result = repository.agregarBaldosa(mac, alias)

            result.onSuccess {
                // ¡Éxito! Recargamos la lista para ver la nueva baldosa
                cargarBaldosas()
            }.onFailure {
                // Si falla, podrías mostrar un error (por ahora lo imprimimos)
                println("Error al agregar: ${it.message}")
            }
        }
    }
}

// Estados posibles de la Home
sealed class HomeUiState {
    object Loading : HomeUiState()
    object Empty : HomeUiState()
    data class Success(val baldosas: List<Baldosa>) : HomeUiState()
    data class Error(val msg: String) : HomeUiState()
}

// Factory para inyectar el repositorio
class HomeViewModelFactory(private val repository: BaldosasRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}