package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.ProductoOurSour
import com.example.myapplication.network.mensajeDeError
import com.example.myapplication.repository.ProductoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductoViewModel : ViewModel() {
    private val repository = ProductoRepository()

    private val _productos = MutableStateFlow<List<ProductoOurSour>>(emptyList())
    val productos: StateFlow<List<ProductoOurSour>> = _productos.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            try {
                _productos.value = repository.cargarProductos()
                _error.value = null
            } catch (e: Exception) {
                _error.value = mensajeDeError(e)
            }
        }
    }

    fun obtenerPorId(id: Int): ProductoOurSour? = _productos.value.find { it.id == id }
}
