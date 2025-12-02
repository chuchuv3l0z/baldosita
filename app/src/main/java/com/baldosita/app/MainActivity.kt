package com.baldosita.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.baldosita.app.data.local.TokenManager
import com.baldosita.app.data.network.RetrofitClient
import com.baldosita.app.repository.AuthRepository
import com.baldosita.app.repository.BaldosasRepository
import com.baldosita.app.repository.CommunityRepository // Importar
import com.baldosita.app.ui.auth.LoginViewModelFactory
import com.baldosita.app.ui.community.CommunityViewModelFactory // Importar
import com.baldosita.app.ui.detail.DashboardViewModelFactory
import com.baldosita.app.ui.home.HomeViewModelFactory
import com.baldosita.app.ui.navigation.AppNavigation
import com.baldosita.app.repository.StoreRepository
import com.baldosita.app.ui.store.StoreViewModelFactory
import com.baldosita.app.repository.ProfileRepository
import com.baldosita.app.ui.profile.ProfileViewModelFactory
import com.baldosita.app.ui.auth.RegisterViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Core
        val tokenManager = TokenManager(applicationContext)
        val apiService = RetrofitClient.getApiService(applicationContext)

        // 2. Repositorios
        val authRepository = AuthRepository(apiService)
        val baldosasRepository = BaldosasRepository(apiService)
        val communityRepository = CommunityRepository(apiService) // <--- NUEVO

        // 3. Factories
        val loginFactory = LoginViewModelFactory(authRepository, tokenManager)
        val homeFactory = HomeViewModelFactory(baldosasRepository)
        val dashboardFactory = DashboardViewModelFactory(baldosasRepository)
        val communityFactory = CommunityViewModelFactory(communityRepository) // <--- NUEVO
        val storeRepository = StoreRepository(apiService)
        val storeFactory = StoreViewModelFactory(storeRepository)

        val profileRepository = ProfileRepository(apiService)
        val profileFactory = ProfileViewModelFactory(profileRepository, tokenManager)
        val registerFactory = RegisterViewModelFactory(authRepository)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        loginFactory = loginFactory,
                        homeFactory = homeFactory,
                        dashboardFactory = dashboardFactory,
                        communityFactory = communityFactory, // <--- AGREGAR AQUÍ
                        storeFactory = storeFactory,
                        profileFactory = profileFactory,
                        registerFactory = registerFactory
                    )
                }
            }
        }
    }
}