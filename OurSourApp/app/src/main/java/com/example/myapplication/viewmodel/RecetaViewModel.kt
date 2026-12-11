package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.database.AppDatabase
import com.example.myapplication.model.Receta
import com.example.myapplication.model.RecetaFavorita
import com.example.myapplication.network.mensajeDeError
import com.example.myapplication.repository.RecetaRecomendada
import com.example.myapplication.repository.RecetaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecetaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: RecetaRepository

    private val _recetas = MutableStateFlow<List<Receta>>(emptyList())
    val recetas: StateFlow<List<Receta>> = _recetas.asStateFlow()

    private val _recomendaciones = MutableStateFlow<List<RecetaRecomendada>>(emptyList())
    val recomendaciones: StateFlow<List<RecetaRecomendada>> = _recomendaciones.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val recetasFavoritas: StateFlow<List<RecetaFavorita>>

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = RecetaRepository(db.recetaFavoritaDao())

        recetasFavoritas = repository.recetasFavoritas.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            try {
                _recetas.value = repository.cargarRecetas()
                _error.value = null
            } catch (e: Exception) {
                _error.value = mensajeDeError(e)
            }
        }
    }

    private var trabajoRecomendacion: Job? = null

    fun cargarRecomendaciones(idsDespensa: List<Int>) {
        trabajoRecomendacion?.cancel()
        trabajoRecomendacion = viewModelScope.launch {
            try {
                if (_recetas.value.isEmpty()) _recetas.value = repository.cargarRecetas()
                _recomendaciones.value = repository.recomendar(idsDespensa, _recetas.value)
                _error.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = mensajeDeError(e)
            }
        }
    }

    fun setBusqueda(texto: String) {
        _busqueda.value = texto
    }

    fun obtenerPorId(id: Int): Receta? = _recetas.value.find { it.id == id }

    fun esFavorita(recetaId: Int): StateFlow<Boolean> {
        return repository.esFavorita(recetaId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )
    }

    fun alternarFavorita(receta: Receta, actualEsFavorita: Boolean) {
        viewModelScope.launch {
            repository.alternarFavorita(receta, actualEsFavorita)
        }
    }
}
