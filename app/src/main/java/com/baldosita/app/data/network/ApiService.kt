package com.baldosita.app.data.network

import com.baldosita.app.data.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import com.baldosita.app.data.model.Campana
import com.baldosita.app.data.model.DonacionRequest
import com.baldosita.app.data.model.RankingUser
import com.baldosita.app.data.model.CanjeRequest
import com.baldosita.app.data.model.Producto
import com.baldosita.app.data.model.SaldoResponse
import com.baldosita.app.data.model.ProfileResponse
import com.baldosita.app.data.model.ConfiguracionBaldosa
import com.baldosita.app.data.model.HistorialItem
import retrofit2.http.PUT
import com.baldosita.app.data.model.AddBaldosaRequest
import com.baldosita.app.data.model.UpdateProfileRequest
import com.baldosita.app.data.model.RegisterRequest
import com.baldosita.app.data.model.GoogleLoginRequest

interface ApiService {
    // Login (Usuario Chuchu)
    @POST("api/auth/signin")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    // Obtener Baldosas (Home)
    @GET("api/baldosas")
    suspend fun getBaldosas(): Response<List<Baldosa>>

    // Obtener Resumen (Dashboard)
    @GET("api/baldosas/{id}/resumen")
    suspend fun getResumen(@Path("id") id: Int): Response<ResumenData>

    // --- COMUNIDAD ---
    @GET("api/ranking")
    suspend fun getRanking(): Response<List<RankingUser>>

    @GET("api/campanas")
    suspend fun getCampanas(): Response<List<Campana>>

    @POST("api/campanas/donar")
    suspend fun donarPasos(@Body request: DonacionRequest): Response<Void>

    // --- TIENDA ---
    @GET("api/tienda/productos")
    suspend fun getProductos(): Response<List<Producto>>

    @GET("api/tienda/saldo")
    suspend fun getSaldo(): Response<SaldoResponse>

    @POST("api/tienda/canjear")
    suspend fun canjearProducto(@Body request: CanjeRequest): Response<Void>

    // --- PERFIL ---
    @GET("api/perfil")
    suspend fun getPerfil(): Response<ProfileResponse>

    // --- DASHBOARD: HISTORIAL Y CONFIG ---
    @GET("api/baldosas/{id}/historial")
    suspend fun getHistorial(@Path("id") id: Int): Response<List<HistorialItem>>

    // Asumimos que existe un GET para ver cómo está configurada ahora
    @GET("api/baldosas/{id}/config")
    suspend fun getConfig(@Path("id") id: Int): Response<ConfiguracionBaldosa>

    @PUT("api/baldosas/{id}/config")
    suspend fun updateConfig(@Path("id") id: Int, @Body config: ConfiguracionBaldosa): Response<Void>

    // --- AGREGAR BALDOSA ---
    @POST("api/baldosas")
    suspend fun agregarBaldosa(@Body request: AddBaldosaRequest): Response<Void>

    @PUT("api/perfil")
    suspend fun updatePerfil(@Body request: UpdateProfileRequest): Response<ProfileResponse>

    // --- REGISTRO ---
    @POST("api/auth/signup")
    suspend fun register(@Body request: RegisterRequest): Response<Void> // Asumimos que devuelve 200 OK sin body

    // --- GOOGLE AUTH ---
    @POST("api/auth/google")
    suspend fun googleLogin(@Body request: GoogleLoginRequest): Response<AuthResponse>
}