package com.baldosita.app.repository

import com.baldosita.app.data.model.AuthResponse
import com.baldosita.app.data.model.LoginRequest
import com.baldosita.app.data.network.ApiService
import com.baldosita.app.data.model.RegisterRequest
import com.baldosita.app.data.model.GoogleLoginRequest

class AuthRepository(private val apiService: ApiService) {

    suspend fun login(username: String, pass: String): Result<AuthResponse> {
        return try {
            val request = LoginRequest(username, pass)
            val response = apiService.login(request)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(username: String, email: String, pass: String): Result<Boolean> {
        return try {
            val request = RegisterRequest(username, email, pass)
            val response = apiService.register(request)

            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Error al registrarse: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginWithGoogle(idToken: String): Result<AuthResponse> {
        return try {
            val request = GoogleLoginRequest(idToken)
            val response = apiService.googleLogin(request)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error Login Google: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}