package com.tecsup.authfirebaseapp

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun CursosScreen(onLogout: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    // ID del usuario autenticado actualmente
    val currentUserId = auth.currentUser?.uid ?: ""

    // Estados para el formulario
    var codigo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }

    // Variable auxiliar para saber si estamos editando un curso existente
    var cursoEditandoId by remember { mutableStateOf<String?>(null) }

    // Lista de cursos obtenidos en tiempo real
    var listaCursos by remember { mutableStateOf(listOf<Curso>()) }

    // --- LEER EN TIEMPO REAL (Filtro por UID de Usuario) ---
    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotEmpty()) {
            db.collection("cursos")
                .whereEqualTo("userId", currentUserId) // 🔒 FILTRO DE SEGURIDAD MÁXIMA
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Toast.makeText(context, "Error al leer datos", Toast.LENGTH_SHORT).show()
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val cursos = snapshot.documents.map { doc ->
                            Curso(
                                id = doc.id,
                                userId = doc.getString("userId") ?: "",
                                codigo = doc.getString("codigo") ?: "",
                                nombre = doc.getString("nombre") ?: "",
                                descripcion = doc.getString("descripcion") ?: ""
                            )
                        }
                        listaCursos = cursos
                    }
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Encabezado con Botón Cerrar Sesión
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Mis Cursos 📚", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = {
                auth.signOut()
                onLogout()
            }) {
                Text("Salir")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- FORMULARIO PARA AGREGAR / EDITAR ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (cursoEditandoId == null) "Agregar Nuevo Curso" else "Modificar Curso",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = codigo,
                    onValueChange = { codigo = it },
                    label = { Text("Código del Curso") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del Curso") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // --- BOTÓN GUARDAR (CREAR / ACTUALIZAR) ---
                Button(
                    onClick = {
                        if (codigo.isBlank() || nombre.isBlank() || descripcion.isBlank()) {
                            Toast.makeText(context, "Llena todos los campos", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val datosCurso = hashMapOf(
                            "userId" to currentUserId, // Guarda quién creó el curso
                            "codigo" to codigo,
                            "nombre" to nombre,
                            "descripcion" to descripcion
                        )

                        if (cursoEditandoId == null) {
                            // OPERACIÓN: CREAR (Add)
                            db.collection("cursos").add(datosCurso)
                                .addOnSuccessListener {
                                    Toast.makeText(context, "Curso guardado!", Toast.LENGTH_SHORT).show()
                                }
                        } else {
                            // OPERACIÓN: ACTUALIZAR (Update)
                            db.collection("cursos").document(cursoEditandoId!!).set(datosCurso)
                                .addOnSuccessListener {
                                    Toast.makeText(context, "Curso actualizado!", Toast.LENGTH_SHORT).show()
                                    cursoEditandoId = null
                                }
                        }

                        // Limpiar campos del formulario
                        codigo = ""
                        nombre = ""
                        descripcion = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = if (cursoEditandoId == null) "Guardar Curso" else "Confirmar Cambios")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- LISTADO EN TIEMPO REAL ---
        Text("Lista de tus Cursos:", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listaCursos) { curso ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("[${curso.codigo}] ${curso.nombre}", style = MaterialTheme.typography.titleMedium)
                            Text(curso.descripcion, style = MaterialTheme.typography.bodyMedium)
                        }

                        // Acciones de cada fila
                        Row {
                            // Botón Editar
                            IconButton(onClick = {
                                cursoEditandoId = curso.id
                                codigo = curso.codigo
                                nombre = curso.nombre
                                descripcion = curso.descripcion
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
                            }

                            // Botón Eliminar
                            IconButton(onClick = {
                                // OPERACIÓN: ELIMINAR (Delete)
                                db.collection("cursos").document(curso.id).delete()
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Curso eliminado", Toast.LENGTH_SHORT).show()
                                    }
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}