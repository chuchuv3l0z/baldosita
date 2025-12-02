package com.baldosita.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.baldosita.app.ui.auth.LoginScreen
import com.baldosita.app.ui.auth.LoginViewModel
import com.baldosita.app.ui.auth.LoginViewModelFactory
import com.baldosita.app.ui.auth.RegisterScreen
import com.baldosita.app.ui.auth.RegisterViewModel
import com.baldosita.app.ui.auth.RegisterViewModelFactory
import com.baldosita.app.ui.community.CommunityScreen
import com.baldosita.app.ui.community.CommunityViewModel
import com.baldosita.app.ui.community.CommunityViewModelFactory
import com.baldosita.app.ui.detail.DashboardScreen
import com.baldosita.app.ui.detail.DashboardViewModel
import com.baldosita.app.ui.detail.DashboardViewModelFactory
import com.baldosita.app.ui.home.HomeScreen
import com.baldosita.app.ui.home.HomeViewModel
import com.baldosita.app.ui.home.HomeViewModelFactory
import com.baldosita.app.ui.profile.ProfileScreen
import com.baldosita.app.ui.profile.ProfileViewModel
import com.baldosita.app.ui.profile.ProfileViewModelFactory
import com.baldosita.app.ui.store.StoreScreen
import com.baldosita.app.ui.store.StoreViewModel
import com.baldosita.app.ui.store.StoreViewModelFactory

@Composable
fun AppNavigation(
    loginFactory: LoginViewModelFactory,
    homeFactory: HomeViewModelFactory,
    dashboardFactory: DashboardViewModelFactory,
    communityFactory: CommunityViewModelFactory,
    storeFactory: StoreViewModelFactory,
    profileFactory: ProfileViewModelFactory,
    registerFactory: RegisterViewModelFactory
) {
    val navController = rememberNavController()

    // Obtenemos la ruta actual para saber si ocultar la barra
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            // CORRECCIÓN: Ocultamos la barra en Login, Registro y Dashboard
            val hideBottomBar = currentRoute == AppScreens.Login.route ||
                    currentRoute == AppScreens.Register.route || // <--- Agregado
                    currentRoute?.startsWith("dashboard") == true

            if (!hideBottomBar) {
                BottomNavigationBar(navController = navController)
            }
        }
    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = AppScreens.Login.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            // 1. LOGIN
            composable(AppScreens.Login.route) {
                val loginViewModel: LoginViewModel = viewModel(factory = loginFactory)
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = {
                        // CORRECCIÓN: Agregamos la lógica real de navegación
                        navController.navigate(AppScreens.Home.route) {
                            popUpTo(AppScreens.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(AppScreens.Register.route) }
                )
            }

            // 1.5 REGISTRO
            composable(AppScreens.Register.route) {
                val registerViewModel: RegisterViewModel = viewModel(factory = registerFactory)
                RegisterScreen(
                    viewModel = registerViewModel,
                    onRegisterSuccess = {
                        navController.popBackStack() // Volver al Login tras registrarse
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // 2. HOME
            composable(AppScreens.Home.route) {
                val homeViewModel: HomeViewModel = viewModel(factory = homeFactory)
                HomeScreen(viewModel = homeViewModel, onBaldosaClick = { id ->
                    navController.navigate(AppScreens.Dashboard.createRoute(id))
                })
            }

            // 3. DASHBOARD
            composable(
                route = AppScreens.Dashboard.route,
                arguments = listOf(navArgument("baldosaId") { type = NavType.IntType })
            ) { backStackEntry ->
                val baldosaId = backStackEntry.arguments?.getInt("baldosaId") ?: 0
                val dashboardViewModel: DashboardViewModel = viewModel(factory = dashboardFactory)
                DashboardScreen(
                    baldosaId = baldosaId,
                    viewModel = dashboardViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            // 4. COMUNIDAD
            composable(AppScreens.Community.route) {
                val communityViewModel: CommunityViewModel = viewModel(factory = communityFactory)
                CommunityScreen(viewModel = communityViewModel)
            }

            // 5. TIENDA (Eliminado el duplicado "Placeholder")
            composable(AppScreens.Store.route) {
                val storeViewModel: StoreViewModel = viewModel(factory = storeFactory)
                StoreScreen(viewModel = storeViewModel)
            }

            // 6. PERFIL (Eliminado el duplicado "Placeholder")
            composable(AppScreens.Profile.route) {
                val profileViewModel: ProfileViewModel = viewModel(factory = profileFactory)

                ProfileScreen(
                    viewModel = profileViewModel,
                    onLogout = {
                        navController.navigate(AppScreens.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}