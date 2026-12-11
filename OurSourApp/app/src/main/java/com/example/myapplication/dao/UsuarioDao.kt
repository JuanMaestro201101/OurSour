package com.example.myapplication.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.myapplication.model.Usuario
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun usuarioAlmacenar(usuario: Usuario): Long

    @Update
    suspend fun usuarioActualizaR(usuario: Usuario)

    @Delete
    suspend fun usuarioEliminar(usuario: Usuario)

    @Query("SELECT * FROM usuario ORDER BY id ASC")
    fun usuariosListar(): Flow<List<Usuario>>

    @Query("SELECT * FROM usuario WHERE mail = :mail AND pass = :pass LIMIT 1")
    suspend fun autenticar(mail: String, pass: String): Usuario?

    @Query("SELECT * FROM usuario WHERE id = :id LIMIT 1")
    suspend fun usuarioObtenerInfo(id: Int): Usuario?
}
