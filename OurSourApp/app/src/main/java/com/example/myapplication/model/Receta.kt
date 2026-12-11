package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class IngredienteReceta(
    val ingredienteId: Int,
    val nombre: String,
    val cantidadTexto: String,
    val esOurSour: Boolean = false,
    val esOpcional: Boolean = false
)

data class Receta(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val dificultad: String,
    val tiempoMinutos: Int,
    val pasos: List<String>,
    val ingredientesRequeridos: List<IngredienteReceta>,
    val productoOurSourAsociadoId: Int? = null,
    val tag: String = "Clásico"
)

@Entity(tableName = "receta_favorita")
data class RecetaFavorita(
    @PrimaryKey
    val recetaId: Int,
    val titulo: String,
    val dificultad: String,
    val calificacion: Int = 5,
    val notasPersonales: String = ""
)
