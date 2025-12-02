package com.baldosita.app.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.baldosita.app.data.model.Baldosa

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onBaldosaClick: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    // Estado para controlar si se muestra el diálogo
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true }, // Al hacer clic, mostramos el diálogo
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Baldosa", tint = Color.White)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {

            // Lógica de carga de lista (Igual que antes)
            when (state) {
                is HomeUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is HomeUiState.Error -> {
                    Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Error: ${(state as HomeUiState.Error).msg}", color = Color.Red)
                        Button(onClick = { viewModel.cargarBaldosas() }) { Text("Reintentar") }
                    }
                }
                is HomeUiState.Empty -> {
                    Text("No tienes baldosas. ¡Agrega una con el botón +!", modifier = Modifier.align(Alignment.Center))
                }
                is HomeUiState.Success -> {
                    BaldosaList(
                        baldosas = (state as HomeUiState.Success).baldosas,
                        onClick = onBaldosaClick
                    )
                }
            }

            // --- EL DIÁLOGO FLOTANTE ---
            if (showDialog) {
                AddBaldosaDialog(
                    onDismiss = { showDialog = false },
                    onConfirm = { mac, alias ->
                        viewModel.agregarBaldosa(mac, alias)
                        showDialog = false // Cerramos el diálogo al confirmar
                    }
                )
            }
        }
    }
}

// ... (El resto de tus componentes BaldosaList y BaldosaItem siguen igual abajo) ...
@Composable
fun BaldosaList(baldosas: List<Baldosa>, onClick: (Int) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        item {
            Text("Mis Dispositivos", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
        }
        items(baldosas) { baldosa ->
            BaldosaItem(baldosa, onClick)
        }
    }
}

@Composable
fun BaldosaItem(baldosa: Baldosa, onClick: (Int) -> Unit) {
    Card(
        onClick = { onClick(baldosa.id) },
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = baldosa.alias, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(text = "MAC: ${baldosa.codigoMac}", style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(8.dp))

            val estadoColor = if (baldosa.activo) Color(0xFF4CAF50) else Color.Red
            val estadoTexto = if (baldosa.activo) "Conectado" else "Desconectado"

            Text(text = "• $estadoTexto", color = estadoColor, fontWeight = FontWeight.Medium)
        }
    }
}