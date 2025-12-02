package com.baldosita.app.ui.store

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.baldosita.app.data.model.Producto
import com.baldosita.app.data.model.SaldoResponse
import com.baldosita.app.repository.StoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StoreViewModel(private val repository: StoreRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(StoreUiState())
    val uiState: StateFlow<StoreUiState> = _uiState.asStateFlow()

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Cargar saldo y productos en paralelo (o secuencial rápido)
            val saldoResult = repository.getSaldo()
            val prodResult = repository.getProductos()

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    saldoData = saldoResult.getOrNull(),
                    productos = prodResult.getOrDefault(emptyList()),
                    error = saldoResult.exceptionOrNull()?.message ?: prodResult.exceptionOrNull()?.message
                )
            }
        }
    }

    fun canjearProducto(producto: Producto) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val result = repository.canjear(producto.id)

            if (result.isSuccess) {
                // Si compró bien, recargamos el saldo para ver la resta
                cargarDatos()
                // Podríamos poner un mensaje de éxito aquí
            } else {
                _uiState.update { it.copy(isLoading = false, error = "Fallo al canjear") }
            }
        }
    }
}

data class StoreUiState(
    val isLoading: Boolean = false,
    val saldoData: SaldoResponse? = null,
    val productos: List<Producto> = emptyList(),
    val error: String? = null
)

class StoreViewModelFactory(private val repository: StoreRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StoreViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StoreViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}