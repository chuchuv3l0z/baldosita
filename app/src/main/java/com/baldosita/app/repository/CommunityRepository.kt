package com.baldosita.app.repository

import com.baldosita.app.data.model.Campana
import com.baldosita.app.data.model.DonacionRequest
import com.baldosita.app.data.model.RankingUser
import com.baldosita.app.data.network.ApiService
import com.baldosita.app.data.model.SaldoResponse

class CommunityRepository(private val apiService: ApiService) {

    suspend fun getRanking(): Result<List<RankingUser>> {
        return try {
            val response = apiService.getRanking()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al cargar ranking"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCampanas(): Result<List<Campana>> {
        return try {
            val response = apiService.getCampanas()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al cargar campañas"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSaldo(): Result<SaldoResponse> {
        return try {
            val response = apiService.getSaldo() // Reutilizamos el endpoint de Tienda
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al cargar saldo"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun donar(campanaId: Int, pasos: Int): Result<Boolean> {
        // ... (tu código existente de donar) ...
        return try {
            val request = DonacionRequest(campanaId, pasos)
            val response = apiService.donarPasos(request)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Error al donar"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}