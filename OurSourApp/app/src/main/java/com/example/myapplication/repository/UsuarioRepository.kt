package com.example.myapplication.repository

import com.example.myapplication.dao.UsuarioDao
import com.example.myapplication.model.Usuario
import kotlinx.coroutines.flow.Flow
import com.example.myapplication.network.AuthResponse
import com.example.myapplication.network.LoginRequest
import com.example.myapplication.network.RegisterRequest
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.network.Sesion

class UsuarioRepository(
    private val usuarioDao: UsuarioDao
) {
    val usuarios: Flow<List<Usuario>> = usuarioDao.usuariosListar()

    suspend fun loginRemoto(mail: String, pass: String): Usuario =
        guardarSesion(RetrofitClient.api.login(LoginRequest(mail, pass)))

    suspend fun registrarRemoto(nombre: String, mail: String, pass: String): Usuario =
        guardarSesion(RetrofitClient.api.register(RegisterRequest(nombre, mail, pass)))

    private suspend fun guardarSesion(r: AuthResponse): Usuario {
        Sesion.token = r.token
        Sesion.usuarioId = r.id
        val usuario = Usuario(id = r.id.toInt(), mail = r.email, pass = "", nombre = r.fullName)
        usuarioDao.usuarioAlmacenar(usuario)
        return usuario
    }

    suspend fun registrar(usuario: Usuario): Long {
        return usuarioDao.usuarioAlmacenar(usuario)
    }

    suspend fun autenticar(mail: String, pass: String): Usuario? {
        return usuarioDao.autenticar(mail, pass)
    }

    suspend fun obtenerInfo(id: Int): Usuario? {
        return usuarioDao.usuarioObtenerInfo(id)
    }

    suspend fun eliminar(usuario: Usuario) {
        usuarioDao.usuarioEliminar(usuario)
    }

    suspend fun actualizar(usuario: Usuario) {
        usuarioDao.usuarioActualizaR(usuario)
    }
}
