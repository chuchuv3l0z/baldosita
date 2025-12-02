package com.baldosita.app.data.model

// 1. El Producto de la tienda
data class Producto(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val precioPisadas: Int,
    val imagenUrl: String,
    val stock: Int
)

// 2. La respuesta del Saldo y Historial
data class SaldoResponse(
    val saldoPasos: Int,
    val nivelXp: Int,
    // CAMBIO AQUÍ: Ahora usa "HistorialCanje" para no chocar con el otro
    val historial: List<HistorialCanje>
)

// CAMBIO DE NOMBRE: De HistorialItem a HistorialCanje
data class HistorialCanje(
    val id: Int,
    val item: String,
    val costoPisadas: Int,
    val fechaCanje: String
)

// 3. Para enviar la compra al backend
data class CanjeRequest(
    val productoId: Int
)