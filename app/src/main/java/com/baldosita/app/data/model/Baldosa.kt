package com.baldosita.app.data.model

data class Baldosa(
    val id: Int,
    val codigoMac: String,
    val alias: String,
    val activo: Boolean,
    val fechaRegistro: String,
    val usuario: UsuarioBaldosa?,
    val umbralPisada: Int?,
    val ledsEncendidos: Boolean?,
    val modoDemo: Boolean?
)

data class UsuarioBaldosa(
    val id: Int,
    val username: String,
    val email: String
)
// ¡AQUÍ NO DEBE HABER NADA MÁS!