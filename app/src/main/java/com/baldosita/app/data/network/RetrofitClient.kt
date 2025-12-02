package com.baldosita.app.data.network

import android.content.Context
import com.baldosita.app.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // URL actualizada
    private const val BASE_URL = "https://api.baldosita.com/"

    // Variable para guardar la instancia (Singleton)
    @Volatile
    private var apiService: ApiService? = null

    fun getApiService(context: Context): ApiService {
        return apiService ?: synchronized(this) {
            val tokenManager = TokenManager(context)
            buildRetrofit(tokenManager).also { apiService = it }
        }
    }

    private fun buildRetrofit(tokenManager: TokenManager): ApiService {
        // Log para ver las peticiones en el Logcat (solo para depuración)
        val logging = HttpLoggingInterceptor()
        logging.setLevel(HttpLoggingInterceptor.Level.BODY)

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager)) // Tu interceptor de seguridad
            .addInterceptor(logging) // Tu interceptor de logs
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}