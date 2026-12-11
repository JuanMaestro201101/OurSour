package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class ProductoOurSour(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val precio: Int,
    val volumenMl: Int = 1000,
    val stock: Int = 20,
    val badge: String = "Popular"
)

@Entity(tableName = "cart_item")
data class CartItemEntity(
    @PrimaryKey
    val productoId: Int,
    val nombre: String,
    val precioUnitario: Int,
    val cantidad: Int,
    val volumenMl: Int = 1000
) {
    val subtotal: Int get() = precioUnitario * cantidad
}
