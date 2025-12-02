package com.baldosita.app.repository

import com.baldosita.app.data.model.Baldosa
import com.baldosita.app.data.model.ConfiguracionBaldosa
import com.baldosita.app.data.model.HistorialItem
import com.baldosita.app.data.model.ResumenData
import com.baldosita.app.data.network.ApiService
import com.baldosita.app.data.model.AddBaldosaRequest

class BaldosasRepository(private val apiService: ApiService) {

    // --- 1. ESTA ES LA FUNCIÓN QUE TE FALTABA (Para el Home) ---
    suspend fun getBaldosas(): Result<List<Baldosa>> {
        return try {
            val response = apiService.getBaldosas()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al cargar baldosas"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- 2. ESTA ES LA QUE YA TENÍAS (Para el Dashboard) ---
    suspend fun getResumen(id: Int): Result<ResumenData> {
        return try {
            val response = apiService.getResumen(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al cargar resumen"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHistorial(id: Int): Result<List<HistorialItem>> {
        return try {
            val response = apiService.getHistorial(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error historial"))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getConfig(id: Int): Result<ConfiguracionBaldosa> {
        return try {
            val response = apiService.getConfig(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error config"))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun saveConfig(id: Int, config: ConfiguracionBaldosa): Result<Boolean> {
        return try {
            val response = apiService.updateConfig(id, config)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Error al guardar"))
            }
        } catch (e: Exception) { Result.failure(e) }
    }
    // --- NUEVA FUNCIÓN ---
    suspend fun agregarBaldosa(mac: String, alias: String): Result<Boolean> {
        return try {
            val request = AddBaldosaRequest(mac, alias)
            val response = apiService.agregarBaldosa(request)

            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Error al agregar: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}