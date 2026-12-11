package com.example.myapplication.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.model.RecetaFavorita
import kotlinx.coroutines.flow.Flow

@Dao
interface RecetaFavoritaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun agregar(favorita: RecetaFavorita)

    @Delete
    suspend fun eliminar(favorita: RecetaFavorita)

    @Query("DELETE FROM receta_favorita WHERE recetaId = :recetaId")
    suspend fun eliminarPorId(recetaId: Int)

    @Query("SELECT * FROM receta_favorita")
    fun listarTodas(): Flow<List<RecetaFavorita>>

    @Query("SELECT EXISTS(SELECT 1 FROM receta_favorita WHERE recetaId = :recetaId)")
    fun esFavorita(recetaId: Int): Flow<Boolean>
}
