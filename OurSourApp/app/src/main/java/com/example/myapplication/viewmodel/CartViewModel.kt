package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.database.AppDatabase
import com.example.myapplication.model.CartItemEntity
import com.example.myapplication.model.ProductoOurSour
import com.example.myapplication.repository.CartRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CartViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CartRepository

    val items: StateFlow<List<CartItemEntity>>
    val subtotal: StateFlow<Int>
    val costoEnvio: StateFlow<Int>
    val montoFaltanteEnvioGratis: StateFlow<Int>
    val total: StateFlow<Int>
    val cantidadTotalItems: StateFlow<Int>

    init {
        val db = AppDatabase.getDatabase(application)
        repository = CartRepository(db.cartDao())

        items = repository.items.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        subtotal = items.map { list ->
            list.sumOf { it.subtotal }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

        costoEnvio = subtotal.map { sub ->
            if (sub == 0) 0
            else if (sub >= CartRepository.MONTO_ENVIO_GRATIS) 0
            else CartRepository.COSTO_ENVIO_ESTANDAR
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

        montoFaltanteEnvioGratis = subtotal.map { sub ->
            val faltante = CartRepository.MONTO_ENVIO_GRATIS - sub
            if (faltante > 0) faltante else 0
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartRepository.MONTO_ENVIO_GRATIS)

        total = subtotal.map { sub ->
            val envio = if (sub == 0 || sub >= CartRepository.MONTO_ENVIO_GRATIS) 0 else CartRepository.COSTO_ENVIO_ESTANDAR
            sub + envio
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

        cantidadTotalItems = items.map { list ->
            list.sumOf { it.cantidad }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    }

    fun agregarProducto(producto: ProductoOurSour, cantidad: Int = 1) {
        viewModelScope.launch {
            repository.agregarProducto(producto, cantidad)
        }
    }

    fun modificarCantidad(productoId: Int, nuevaCantidad: Int) {
        viewModelScope.launch {
            repository.modificarCantidad(productoId, nuevaCantidad)
        }
    }

    fun eliminar(productoId: Int) {
        viewModelScope.launch {
            repository.eliminar(productoId)
        }
    }

    fun vaciar() {
        viewModelScope.launch {
            repository.vaciar()
        }
    }
}
