package com.example.myapplication.repository

import com.example.myapplication.dao.IngredienteLocalDao
import com.example.myapplication.model.CategoriaIngrediente
import com.example.myapplication.model.Ingrediente
import com.example.myapplication.model.IngredienteLocal
import com.example.myapplication.network.RetrofitClient
import kotlinx.coroutines.flow.Flow

class IngredienteRepository(
    private val ingredienteLocalDao: IngredienteLocalDao
) {
    suspend fun cargarCatalogo(): List<Ingrediente> =
        RetrofitClient.api.ingredientes().map { i ->
            Ingrediente(
                id = i.id.toInt(),
                nombre = i.name,
                categoria = CategoriaIngrediente.entries.find { it.name == i.category } ?: CategoriaIngrediente.OTRO,
                unidad = i.defaultUnit ?: "",
                descripcion = i.description ?: ""
            )
        }

    val despensaLocal: Flow<List<IngredienteLocal>> = ingredienteLocalDao.listarTodos()
    val despensaIds: Flow<List<Int>> = ingredienteLocalDao.listarIds()

    suspend fun alternarIngredienteDespensa(ingrediente: Ingrediente, estaPresente: Boolean) {
        if (estaPresente) {
            ingredienteLocalDao.eliminarPorId(ingrediente.id)
        } else {
            ingredienteLocalDao.agregar(
                IngredienteLocal(
                    ingredienteId = ingrediente.id,
                    nombre = ingrediente.nombre,
                    categoria = ingrediente.categoria.name
                )
            )
        }
    }

    suspend fun vaciarDespensa() {
        ingredienteLocalDao.vaciarDespensa()
    }
}
