package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.database.AppDatabase
import com.example.myapplication.model.PedidoEntity
import com.example.myapplication.repository.CartRepository
import com.example.myapplication.repository.PedidoRepository
import com.example.myapplication.network.mensajeDeError
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CheckoutViewModel(application: Application) : AndroidViewModel(application) {
    private val pedidoRepository: PedidoRepository
    private val cartRepository: CartRepository

    val pedidosHistorial: StateFlow<List<PedidoEntity>>

    private val _direccion = MutableStateFlow("Av. Providencia 1234, Depto 502")
    val direccion: StateFlow<String> = _direccion.asStateFlow()

    private val _ciudad = MutableStateFlow("Santiago")
    val ciudad: StateFlow<String> = _ciudad.asStateFlow()

    private val _numeroTarjeta = MutableStateFlow("4532 •••• •••• 8821")
    val numeroTarjeta: StateFlow<String> = _numeroTarjeta.asStateFlow()

    private val _nombreTitular = MutableStateFlow("Juan Serna")
    val nombreTitular: StateFlow<String> = _nombreTitular.asStateFlow()

    private val _estaProcesando = MutableStateFlow(false)
    val estaProcesando: StateFlow<Boolean> = _estaProcesando.asStateFlow()

    private val _pedidoConfirmado = MutableStateFlow<PedidoEntity?>(null)
    val pedidoConfirmado: StateFlow<PedidoEntity?> = _pedidoConfirmado.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        pedidoRepository = PedidoRepository(db.pedidoDao())
        cartRepository = CartRepository(db.cartDao())

        pedidosHistorial = pedidoRepository.pedidos.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun setDireccion(dir: String) { _direccion.value = dir }
    fun setCiudad(ciu: String) { _ciudad.value = ciu }
    fun setNumeroTarjeta(tarjeta: String) { _numeroTarjeta.value = tarjeta }
    fun setNombreTitular(nombre: String) { _nombreTitular.value = nombre }

    fun procesarPagoSandbox(onExito: () -> Unit) {
        if (_direccion.value.isBlank() || _ciudad.value.isBlank()) {
            _error.value = "Por favor completa la dirección de entrega"
            return
        }

        viewModelScope.launch {
            _estaProcesando.value = true
            _error.value = null
            try {
                val items = cartRepository.items.first()
                if (items.isEmpty()) {
                    _error.value = "El carro está vacío"
                    return@launch
                }
                _pedidoConfirmado.value = pedidoRepository.crearPedido(
                    direccion = _direccion.value.trim(),
                    ciudad = _ciudad.value.trim(),
                    items = items
                )
                cartRepository.vaciar()
                onExito()
            } catch (e: Exception) {
                _error.value = mensajeDeError(e)
            } finally {
                _estaProcesando.value = false
            }
        }
    }

    fun sincronizarPedidos() {
        viewModelScope.launch {
            runCatching { pedidoRepository.sincronizar() }
        }
    }

    fun limpiarPedidoActual() {
        _pedidoConfirmado.value = null
    }
}
