package com.baldosita.app.data.model

data class ProfileResponse(
    val username: String,
    val email: String,
    val avatar: String?, // Puede ser null
    val metaDiaria: Int?, // Puede ser null
    val totalPisadasHistoricas: Int,
    val totalEnergiaHistorica: Double,
    val dispositivosConectados: Int
)

data class UpdateProfileRequest(
    val avatar: String,
    val metaDiaria: Int
)