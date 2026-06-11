package com.tecsup.authfirebaseapp

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

// Definimos las rutas de las pantallas
object Destinations {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
}

@Composable
fun AuthApp() {
    val navController = rememberNavController()
    AuthNavGraph(navController = navController)
}

@Composable
fun AuthNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Destinations.LOGIN // La app siempre empieza en el Login
    ) {
        // --- PANTALLA DE LOGIN ---
        composable(Destinations.LOGIN) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Destinations.REGISTER)
                },
                onLoginSuccess = {
                    navController.navigate(Destinations.HOME) {
                        // Borra el historial para que el usuario no regrese al login con el botón atrás
                        popUpTo(Destinations.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // --- PANTALLA DE REGISTRO ---
        composable(Destinations.REGISTER) {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.popBackStack() // Simplemente vuelve atrás
                },
                onRegisterSuccess = {
                    navController.navigate(Destinations.HOME) {
                        popUpTo(Destinations.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // --- PANTALLA DE INICIO (HOME) ---
        // --- PANTALLA DE INICIO (CAMBIADO A CURSOSSCREEN) ---
        composable(Destinations.HOME) {
            CursosScreen(
                onLogout = {
                    navController.navigate(Destinations.LOGIN) {
                        popUpTo(Destinations.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}