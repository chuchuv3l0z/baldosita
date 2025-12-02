package com.baldosita.app.data.model

import com.google.gson.annotations.SerializedName

// Modelo para el gráfico
data class HistorialItem(
    val fecha: String,        // Ejemplo: "2025-12-02"
    val totalPisadas: Int,
    val totalEnergia: Double
)

// Modelo para la configuración
data class ConfiguracionBaldosa(
    val umbral: Int,
    val ledsOn: Boolean,

    // Mapeamos "demoMode" del JSON a "modoDemo" en Kotlin
    @SerializedName("demoMode")
    val modoDemo: Boolean?
)