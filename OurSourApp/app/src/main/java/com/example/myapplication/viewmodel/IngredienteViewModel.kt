package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.database.AppDatabase
import com.example.myapplication.model.CategoriaIngrediente
import com.example.myapplication.model.Ingrediente
import com.example.myapplication.model.IngredienteLocal
import com.example.myapplication.network.mensajeDeError
import com.example.myapplication.repository.IngredienteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IngredienteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: IngredienteRepository

    private val _catalogo = MutableStateFlow<List<Ingrediente>>(emptyList())
    val catalogo: StateFlow<List<Ingrediente>> = _catalogo.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val despensaLocal: StateFlow<List<IngredienteLocal>>
    val despensaIds: StateFlow<List<Int>>

    private val _categoriaSeleccionada = MutableStateFlow<CategoriaIngrediente?>(null)
    val categoriaSeleccionada: StateFlow<CategoriaIngrediente?> = _categoriaSeleccionada.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = IngredienteRepository(db.ingredienteLocalDao())

        despensaLocal = repository.despensaLocal.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        despensaIds = repository.despensaIds.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            try {
                _catalogo.value = repository.cargarCatalogo()
                _error.value = null
            } catch (e: Exception) {
                _error.value = mensajeDeError(e)
            }
        }
    }

    fun seleccionarCategoria(cat: CategoriaIngrediente?) {
        _categoriaSeleccionada.value = cat
    }

    fun alternarIngrediente(ingrediente: Ingrediente) {
        val estaPresente = despensaIds.value.contains(ingrediente.id)
        viewModelScope.launch {
            repository.alternarIngredienteDespensa(ingrediente, estaPresente)
        }
    }

    fun vaciarDespensa() {
        viewModelScope.launch {
            repository.vaciarDespensa()
        }
    }
}
