package com.example.kardex

// Una actividad o evaluación de una materia (Módulo 2)
data class Actividad(
    val id: Int,
    val materiaId: Int,
    val nombre: String,
    val peso: Double,
    val calificacion: Double
)