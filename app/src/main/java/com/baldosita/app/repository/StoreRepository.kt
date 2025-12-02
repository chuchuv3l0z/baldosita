package com.baldosita.app.repository

import com.baldosita.app.data.model.CanjeRequest
import com.baldosita.app.data.model.Producto
import com.baldosita.app.data.model.SaldoResponse
import com.baldosita.app.data.network.ApiService

class StoreRepository(private val apiService: ApiService) {

    suspend fun getProductos(): Result<List<Producto>> {
        return try {
            val response = apiService.getProductos()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al cargar productos"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSaldo(): Result<SaldoResponse> {
        return try {
            val response = apiService.getSaldo()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al cargar saldo"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun canjear(productoId: Int): Result<Boolean> {
        return try {
            val response = apiService.canjearProducto(CanjeRequest(productoId))
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Error en canje: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}