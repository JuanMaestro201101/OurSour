package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pedido")
data class PedidoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val codigoSeguimiento: String,
    val fecha: String,
    val direccion: String,
    val ciudad: String,
    val total: Int,
    val estado: String = "CONFIRMADO",
    val cantidadItems: Int
)
