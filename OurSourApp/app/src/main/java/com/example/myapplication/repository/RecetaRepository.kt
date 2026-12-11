package com.example.myapplication.repository

import com.example.myapplication.dao.RecetaFavoritaDao
import com.example.myapplication.model.IngredienteReceta
import com.example.myapplication.model.Receta
import com.example.myapplication.model.RecetaFavorita
import com.example.myapplication.network.RecommendationRequest
import com.example.myapplication.network.RetrofitClient
import kotlinx.coroutines.flow.Flow

data class RecetaRecomendada(
    val receta: Receta,
    val porcentajeCompatibilidad: Int,
    val ingredientesDisponibles: List<IngredienteReceta>,
    val ingredientesFaltantes: List<IngredienteReceta>,
    val faltaProductoOurSour: Boolean
)

class RecetaRepository(
    private val recetaFavoritaDao: RecetaFavoritaDao
) {
    suspend fun cargarRecetas(): List<Receta> =
        RetrofitClient.api.recetas().map { r ->
            Receta(
                id = r.id.toInt(),
                titulo = r.title,
                descripcion = r.description ?: "",
                dificultad = r.difficulty ?: "Fácil",
                tiempoMinutos = r.prepTimeMinutes ?: 0,
                pasos = (r.instructions ?: "").lines()
                    .map { it.replace(Regex("""^\d+\.\s*"""), "").trim() }
                    .filter { it.isNotEmpty() },
                ingredientesRequeridos = r.ingredients.map { ri ->
                    IngredienteReceta(
                        ingredienteId = ri.ingredient.id.toInt(),
                        nombre = ri.ingredient.name,
                        cantidadTexto = "${formatearCantidad(ri.amount)} ${ri.unit ?: ""}".trim(),
                        esOurSour = ri.ingredient.category == "PRODUCTO_OUR_SOUR",
                        esOpcional = ri.isOptional == true
                    )
                },
                productoOurSourAsociadoId = r.ourSourProductId?.toInt(),
                tag = if (r.ourSourProductId != null) "Our Sour" else "Clásico"
            )
        }

    private fun formatearCantidad(x: Double?): String = when {
        x == null -> ""
        x % 1.0 == 0.0 -> x.toInt().toString()
        else -> x.toString()
    }

    val recetasFavoritas: Flow<List<RecetaFavorita>> = recetaFavoritaDao.listarTodas()

    fun esFavorita(recetaId: Int): Flow<Boolean> {
        return recetaFavoritaDao.esFavorita(recetaId)
    }

    suspend fun alternarFavorita(receta: Receta, actualEsFavorita: Boolean) {
        if (actualEsFavorita) {
            recetaFavoritaDao.eliminarPorId(receta.id)
        } else {
            recetaFavoritaDao.agregar(
                RecetaFavorita(
                    recetaId = receta.id,
                    titulo = receta.titulo,
                    dificultad = receta.dificultad,
                    calificacion = 5,
                    notasPersonales = "Guardado desde recomendador"
                )
            )
        }
    }

    suspend fun recomendar(idsDespensa: List<Int>, recetas: List<Receta>): List<RecetaRecomendada> {
        val respuesta = RetrofitClient.api.recomendar(RecommendationRequest(idsDespensa.map { it.toLong() }))
        return respuesta.recommendations.mapNotNull { rec ->
            val receta = recetas.find { it.id == rec.recipeId.toInt() } ?: return@mapNotNull null
            val idsFaltantes = rec.missingIngredients.map { it.ingredientId.toInt() }.toSet()
            RecetaRecomendada(
                receta = receta,
                porcentajeCompatibilidad = rec.matchPercentage,
                ingredientesDisponibles = receta.ingredientesRequeridos.filter { it.ingredienteId in idsDespensa },
                ingredientesFaltantes = receta.ingredientesRequeridos.filter { it.ingredienteId in idsFaltantes },
                faltaProductoOurSour = rec.missingOurSourProduct
            )
        }
    }
}
