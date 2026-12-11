package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.database.AppDatabase
import com.example.myapplication.model.Usuario
import com.example.myapplication.network.mensajeDeError
import com.example.myapplication.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UsuarioViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: UsuarioRepository

    val usuarios: StateFlow<List<Usuario>>

    private val _usuarioActivo = MutableStateFlow<Usuario?>(null)
    val usuarioActivo: StateFlow<Usuario?> = _usuarioActivo.asStateFlow()

    private val _loginExitoso = MutableStateFlow(false)
    val loginExitoso: StateFlow<Boolean> = _loginExitoso.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = UsuarioRepository(database.usuarioDao())

        usuarios = repository.usuarios.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    fun registrar(email: String, pass: String, nombre: String, onExito: () -> Unit) {
        if (email.isBlank() || pass.isBlank() || nombre.isBlank()) {
            _mensajeError.value = "Todos los campos son obligatorios"
            return
        }
        if (pass.trim().length < 6) {
            _mensajeError.value = "La contraseña debe tener al menos 6 caracteres"
            return
        }
        autenticar(onExito) { repository.registrarRemoto(nombre.trim(), email.trim(), pass.trim()) }
    }

    fun login(email: String, pass: String, onExito: () -> Unit) {
        if (email.isBlank() || pass.isBlank()) {
            _mensajeError.value = "Por favor ingresa email y contraseña"
            return
        }
        autenticar(onExito) { repository.loginRemoto(email.trim(), pass.trim()) }
    }

    private fun autenticar(onExito: () -> Unit, llamada: suspend () -> Usuario) {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeError.value = null
            try {
                _usuarioActivo.value = llamada()
                _loginExitoso.value = true
                onExito()
            } catch (e: Exception) {
                _mensajeError.value = mensajeDeError(e)
            } finally {
                _cargando.value = false
            }
        }
    }

    fun limpiarMensaje() {
        _mensajeError.value = null
    }

    fun insertar(email: String, password: String) {
        val usuario = Usuario(mail = email, pass = password)
        viewModelScope.launch {
            repository.registrar(usuario)
        }
    }

    fun eliminar(usuario: Usuario) {
        viewModelScope.launch {
            repository.eliminar(usuario)
        }
    }

    fun actualizar(usuario: Usuario) {
        viewModelScope.launch {
            repository.actualizar(usuario)
        }
    }
}
