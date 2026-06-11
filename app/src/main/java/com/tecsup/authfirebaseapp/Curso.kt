package com.tecsup.authfirebaseapp

// Este modelo representa la colección de cursos en la base de datos de Firestore
data class Curso(
    val id: String = "",           // El ID único del documento en Firestore
    val userId: String = "",       // El UID del usuario dueño de este curso (Filtro de seguridad)
    val codigo: String = "",       // Código o ID del curso (ej: "A10")
    val nombre: String = "",       // Nombre (ej: "Programación Móvil")
    val descripcion: String = ""   // Descripción corta del curso
)