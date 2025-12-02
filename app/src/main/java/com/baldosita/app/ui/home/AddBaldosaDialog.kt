package com.baldosita.app.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AddBaldosaDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit // (MAC, Alias)
) {
    var macAddress by remember { mutableStateOf("") }
    var alias by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Baldosa") },
        text = {
            Column {
                Text("Ingresa los datos del dispositivo:")
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = macAddress,
                    onValueChange = { macAddress = it },
                    label = { Text("Código MAC (Ej: AA:BB:CC...)") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = alias,
                    onValueChange = { alias = it },
                    label = { Text("Nombre (Ej: Sala)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (macAddress.isNotEmpty() && alias.isNotEmpty()) {
                        onConfirm(macAddress, alias)
                    }
                }
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}