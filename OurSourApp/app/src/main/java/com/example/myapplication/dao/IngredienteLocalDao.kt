package com.example.myapplication.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.model.IngredienteLocal
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredienteLocalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun agregar(ingrediente: IngredienteLocal)

    @Delete
    suspend fun eliminar(ingrediente: IngredienteLocal)

    @Query("DELETE FROM despensa_ingrediente WHERE ingredienteId = :ingredienteId")
    suspend fun eliminarPorId(ingredienteId: Int)

    @Query("SELECT * FROM despensa_ingrediente")
    fun listarTodos(): Flow<List<IngredienteLocal>>

    @Query("SELECT ingredienteId FROM despensa_ingrediente")
    fun listarIds(): Flow<List<Int>>

    @Query("DELETE FROM despensa_ingrediente")
    suspend fun vaciarDespensa()
}
