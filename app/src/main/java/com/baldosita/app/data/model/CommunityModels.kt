package com.baldosita.app.data.model

data class RankingUser(
    val username: String,
    val totalPisadas: Int
)

data class Campana(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val imagenUrl: String,
    val metaPisadas: Int,
    val progresoActual: Int,
    val activa: Boolean
)

// Modelo extra para cuando hagamos la donación
data class DonacionRequest(
    val campanaId: Int,
    val cantidadPasos: Int
)