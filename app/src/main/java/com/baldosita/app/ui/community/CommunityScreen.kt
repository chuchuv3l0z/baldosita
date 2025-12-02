package com.baldosita.app.ui.community

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.baldosita.app.data.model.Campana
import com.baldosita.app.data.model.RankingUser

@Composable
fun CommunityScreen(viewModel: CommunityViewModel) {
    // 1. Aquí observamos el estado. Cada vez que 'saldoPasos' cambie en el ViewModel,
    // esta pantalla se volverá a dibujar automáticamente.
    val state by viewModel.uiState.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Ranking", "Campañas")

    Column(modifier = Modifier.fillMaxSize()) {

        // --- NUEVO: Header que muestra tu saldo en tiempo real ---
        SaldoHeader(saldo = state.saldoPasos)

        // --- TABS SUPERIORES ---
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) },
                    icon = {
                        if (index == 0) Icon(Icons.Default.EmojiEvents, null)
                        else Icon(Icons.Default.VolunteerActivism, null)
                    }
                )
            }
        }

        // --- CONTENIDO ---
        Box(modifier = Modifier.fillMaxSize()) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                when (selectedTab) {
                    0 -> RankingList(state.ranking)
                    1 -> CampanasList(
                        campanas = state.campanas,
                        saldoUsuario = state.saldoPasos, // Pasamos el saldo para validar
                        onDonarClick = { id -> viewModel.donar(id, 100) }
                    )
                }
            }
        }
    }
}

// --- NUEVO COMPONENTE VISUAL: TARJETA DE SALDO ---
@Composable
fun SaldoHeader(saldo: Int) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.DirectionsWalk, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Tienes $saldo pasos disponibles",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// --- SUB-PANTALLA: RANKING ---
@Composable
fun RankingList(ranking: List<RankingUser>) {
    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        itemsIndexed(ranking) { index, user ->
            RankingItem(index + 1, user)
        }
    }
}

@Composable
fun RankingItem(pos: Int, user: RankingUser) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Círculo con la posición
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "#$pos", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(text = user.username, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = "${user.totalPisadas} pasos", fontSize = 14.sp, color = Color.Gray)
            }
        }
    }
}

// --- SUB-PANTALLA: CAMPAÑAS ---
@Composable
fun CampanasList(
    campanas: List<Campana>,
    saldoUsuario: Int, // Recibimos el saldo aquí
    onDonarClick: (Int) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        items(campanas) { campana ->
            CampanaItem(campana, saldoUsuario, onDonarClick)
        }
    }
}

@Composable
fun CampanaItem(
    campana: Campana,
    saldoUsuario: Int,
    onDonar: (Int) -> Unit
) {
    // Calculamos si puede donar (Costo fijo: 100 pasos)
    val costoDonacion = 100
    val tieneSaldo = saldoUsuario >= costoDonacion
    val campañaActiva = campana.progresoActual < campana.metaPisadas

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column {
            // Imagen
            AsyncImage(
                model = campana.imagenUrl,
                contentDescription = campana.titulo,
                modifier = Modifier.fillMaxWidth().height(150.dp),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = campana.titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = campana.descripcion, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp))

                // Barra de Progreso
                val progress = (campana.progresoActual.toFloat() / campana.metaPisadas.toFloat()).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "${campana.progresoActual} / ${campana.metaPisadas}", fontSize = 12.sp)
                    Text(text = "${(progress * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Botón Donar
                Button(
                    onClick = { onDonar(campana.id) },
                    modifier = Modifier.fillMaxWidth(),
                    // Se deshabilita si no tienes saldo o si la meta ya se cumplió
                    enabled = tieneSaldo && campañaActiva
                ) {
                    if (!tieneSaldo) {
                        Text("Saldo insuficiente")
                    } else if (!campañaActiva) {
                        Text("¡Meta Cumplida!")
                    } else {
                        Text("Donar 100 Pasos")
                    }
                }
            }
        }
    }
}