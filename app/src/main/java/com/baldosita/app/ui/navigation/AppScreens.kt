package com.baldosita.app.ui.navigation

sealed class AppScreens(val route: String) {
    object Login : AppScreens("login")
    object Home : AppScreens("home")
    object Community : AppScreens("community") // <--- NUEVA
    object Store : AppScreens("store")         // <--- NUEVA
    object Profile : AppScreens("profile")     // <--- NUEVA

    object Dashboard : AppScreens("dashboard/{baldosaId}") {
        fun createRoute(id: Int) = "dashboard/$id"
    }
    object Register : AppScreens("register") // Agrega esta línea
}