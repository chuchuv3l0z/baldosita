package com.baldosita.app.repository

import com.baldosita.app.data.model.ProfileResponse
import com.baldosita.app.data.network.ApiService
import com.baldosita.app.data.model.UpdateProfileRequest

class ProfileRepository(private val apiService: ApiService) {

    suspend fun getPerfil(): Result<ProfileResponse> {
        return try {
            val response = apiService.getPerfil()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al cargar perfil"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePerfil(avatar: String, meta: Int): Result<Boolean> {
        return try {
            val request = UpdateProfileRequest(avatar, meta)
            val response = apiService.updatePerfil(request)

            if (response.isSuccessful) {
                // Si sale bien, devolvemos true
                Result.success(true)
            } else {
                Result.failure(Exception("Error al actualizar: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}