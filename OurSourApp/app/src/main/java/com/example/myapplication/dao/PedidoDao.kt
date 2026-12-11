package com.example.myapplication.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.model.PedidoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PedidoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarPedido(pedido: PedidoEntity): Long

    @Query("SELECT * FROM pedido ORDER BY id DESC")
    fun listarPedidos(): Flow<List<PedidoEntity>>

    @Query("DELETE FROM pedido")
    suspend fun vaciar()

    @Query("SELECT * FROM pedido WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): PedidoEntity?
}
