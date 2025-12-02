package com.baldosita.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.baldosita.app.data.model.ProfileResponse
import androidx.compose.material.icons.filled.Android

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    // Estado para mostrar/ocultar el diálogo de editar
    var showEditDialog by remember { mutableStateOf(false) }

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        state.profile?.let { profile ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. CABECERA (Ahora con botón de editar)
                Box(contentAlignment = Alignment.BottomEnd) {
                    ProfileHeader(profile)

                    // Botón flotante pequeño para editar
                    SmallFloatingActionButton(
                        onClick = { showEditDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        modifier = Modifier.offset(x = 10.dp, y = 10.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar Perfil")
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // 2. META DIARIA (Dato que podemos editar)
                Text("Meta Diaria: ${profile.metaDiaria ?: 0} pasos", style = MaterialTheme.typography.titleMedium)
                LinearProgressIndicator(
                    progress = 0.5f, // Aquí podrías calcular (pasos / meta)
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).height(8.dp).clip(CircleShape)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 3. ESTADÍSTICAS
                Text("Mis Estadísticas", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))
                Spacer(modifier = Modifier.height(16.dp))

                StatRow(Icons.Default.DirectionsRun, "Pasos Totales", "${profile.totalPisadasHistoricas}", Color(0xFF4CAF50))
                StatRow(Icons.Default.Bolt, "Energía Generada", "${profile.totalEnergiaHistorica} J", Color(0xFFFFC107))
                StatRow(Icons.Default.Devices, "Dispositivos", "${profile.dispositivosConectados}", Color(0xFF2196F3))

                Spacer(modifier = Modifier.weight(1f))

                // 4. BOTÓN CERRAR SESIÓN
                Button(
                    onClick = {
                        viewModel.cerrarSesion()
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cerrar Sesión")
                }
            }

            // --- DIÁLOGO DE EDICIÓN ---
            if (showEditDialog) {
                EditProfileDialog(
                    currentAvatar = profile.avatar ?: "",
                    currentMeta = profile.metaDiaria ?: 5000,
                    onDismiss = { showEditDialog = false },
                    onConfirm = { newAvatar, newMeta ->
                        viewModel.actualizarPerfil(newAvatar, newMeta)
                        showEditDialog = false
                    }
                )
            }

        } ?: run {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Error al cargar perfil")
            }
        }
    }
}

// --- SUB-COMPONENTES ---

@Composable
fun EditProfileDialog(
    currentAvatar: String,
    currentMeta: Int,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var avatar by remember { mutableStateOf(currentAvatar) }
    var metaString by remember { mutableStateOf(currentMeta.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Perfil") },
        text = {
            Column {
                OutlinedTextField(
                    value = avatar,
                    onValueChange = { avatar = it },
                    label = { Text("Avatar (robot, alien, persona...)") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = metaString,
                    onValueChange = { metaString = it },
                    label = { Text("Meta de Pasos Diaria") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val metaInt = metaString.toIntOrNull() ?: 5000
                    onConfirm(avatar, metaInt)
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun ProfileHeader(profile: ProfileResponse) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            // Si el avatar es "robot", ponemos un icono, si no, una persona genérica
            val icon = if (profile.avatar?.lowercase() == "robot") Icons.Default.Android else Icons.Default.Person

            // Nota: Aquí podrías cargar una imagen real con Coil si el avatar fuera una URL
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(60.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = profile.username, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(text = profile.email, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
    }
}

// Necesitas agregar este import para que reconozca el icono de Android
// import androidx.compose.material.icons.filled.Android
// (Agrégalo arriba manualmente si sale en rojo, o usa Icons.Default.Person para todo)

@Composable
fun StatRow(icon: ImageVector, label: String, value: String, iconColor: Color) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = label, fontSize = 14.sp, color = Color.Gray)
            }
        }
    }
}