package com.baldosita.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.baldosita.app.data.model.ConfiguracionBaldosa
import com.baldosita.app.data.model.HistorialItem
import com.baldosita.app.data.model.ResumenData
import com.baldosita.app.repository.BaldosasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: BaldosasRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    // Carga inicial de todo (Resumen, Historial y Config)
    fun cargarDatosCompletos(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val resumen = repository.getResumen(id)
            val historial = repository.getHistorial(id)
            val config = repository.getConfig(id)

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    resumen = resumen.getOrNull(),
                    historial = historial.getOrDefault(emptyList()),
                    // Si falla config, ponemos una por defecto
                    config = config.getOrNull() ?: ConfiguracionBaldosa(1000, false, false),
                    error = resumen.exceptionOrNull()?.message
                )
            }
        }
    }

    fun guardarConfig(id: Int, nuevaConfig: ConfiguracionBaldosa) {
        viewModelScope.launch {
            // Actualizamos la UI localmente primero para que se sienta rápido
            _uiState.update { it.copy(config = nuevaConfig) }

            val result = repository.saveConfig(id, nuevaConfig)
            if (result.isFailure) {
                // Si falla, mostramos error (aquí podrías revertir el cambio si quisieras)
                _uiState.update { it.copy(error = "Fallo al guardar configuración") }
            }
        }
    }
}

data class DashboardUiState(
    val isLoading: Boolean = false,
    val resumen: ResumenData? = null,
    val historial: List<HistorialItem> = emptyList(),
    val config: ConfiguracionBaldosa? = null,
    val error: String? = null
)

// La Factory queda igual, pero asegúrate de que esté ahí
class DashboardViewModelFactory(private val repository: BaldosasRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}