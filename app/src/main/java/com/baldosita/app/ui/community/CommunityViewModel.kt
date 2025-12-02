package com.baldosita.app.ui.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.baldosita.app.data.model.Campana
import com.baldosita.app.data.model.RankingUser
import com.baldosita.app.repository.CommunityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CommunityViewModel(private val repository: CommunityRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CommunityUiState())
    val uiState: StateFlow<CommunityUiState> = _uiState.asStateFlow()

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val rankingResult = repository.getRanking()
            val campanasResult = repository.getCampanas()
            val saldoResult = repository.getSaldo()

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    ranking = rankingResult.getOrDefault(emptyList()),
                    campanas = campanasResult.getOrDefault(emptyList()),
                    saldoPasos = saldoResult.getOrNull()?.saldoPasos ?: 0,
                    error = rankingResult.exceptionOrNull()?.message
                        ?: campanasResult.exceptionOrNull()?.message
                )
            }
        }
    }

    // --- CORRECCIÓN AQUÍ: LÓGICA REAL DE DONACIÓN ---
    fun donar(campanaId: Int, pasos: Int) {
        viewModelScope.launch {
            // 1. Llamamos al backend
            val result = repository.donar(campanaId, pasos)

            if (result.isSuccess) {
                // 2. ¡Éxito! Recargamos los datos inmediatamente.
                // Esto hará que el backend nos devuelva el nuevo "progresoActual"
                // y la barra subirá en la pantalla.
                cargarDatos()
            } else {
                // Opcional: Manejar error
                println("Error al donar: ${result.exceptionOrNull()?.message}")
            }
        }
    }
}

data class CommunityUiState(
    val isLoading: Boolean = false,
    val ranking: List<RankingUser> = emptyList(),
    val campanas: List<Campana> = emptyList(),
    val saldoPasos: Int = 0,
    val error: String? = null
)

class CommunityViewModelFactory(private val repository: CommunityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CommunityViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CommunityViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}