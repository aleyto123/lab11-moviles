package com.tecsup.authfirebaseapp

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun HomeScreen(
    onLogout: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    // Extrae el correo del usuario logueado. Si por alguna razón es nulo, muestra "Usuario"
    val email = auth.currentUser?.email ?: "Usuario"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Bienvenido/a 🎉", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))

            Text("Sesión iniciada como: $email", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(24.dp))

            // --------- BOTÓN CERRAR SESIÓN ---------
            Button(
                onClick = {
                    auth.signOut() // Desconecta al usuario en Firebase
                    onLogout()     // Activa la navegación para volver al Login
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}