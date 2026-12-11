package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CategoriaIngrediente(val titulo: String) {
    DESTILADO("Destilados y Licores"),
    FRUTA("Frutas y Cítricos"),
    MIXER("Mixers y Bebidas"),
    PRODUCTO_OUR_SOUR("Productos Our Sour"),
    OTRO("Otros")
}

data class Ingrediente(
    val id: Int,
    val nombre: String,
    val categoria: CategoriaIngrediente,
    val unidad: String = "oz",
    val descripcion: String = ""
)

@Entity(tableName = "despensa_ingrediente")
data class IngredienteLocal(
    @PrimaryKey
    val ingredienteId: Int,
    val nombre: String,
    val categoria: String
)
