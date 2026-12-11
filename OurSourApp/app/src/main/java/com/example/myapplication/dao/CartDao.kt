package com.example.myapplication.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.myapplication.model.CartItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun agregarOActualizar(item: CartItemEntity)

    @Update
    suspend fun actualizar(item: CartItemEntity)

    @Delete
    suspend fun eliminar(item: CartItemEntity)

    @Query("DELETE FROM cart_item WHERE productoId = :productoId")
    suspend fun eliminarPorId(productoId: Int)

    @Query("SELECT * FROM cart_item")
    fun listarItems(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_item WHERE productoId = :productoId LIMIT 1")
    suspend fun obtenerPorId(productoId: Int): CartItemEntity?

    @Query("DELETE FROM cart_item")
    suspend fun vaciarCarro()
}
