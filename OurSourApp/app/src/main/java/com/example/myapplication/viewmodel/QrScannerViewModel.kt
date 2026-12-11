package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class QrResultado {
    object Inactivo : QrResultado()
    data class ProductoDetectado(val productoId: Int, val nombre: String) : QrResultado()
    data class RecetaDetectada(val recetaId: Int, val titulo: String) : QrResultado()
    data class Desconocido(val rawPayload: String) : QrResultado()
}

class QrScannerViewModel : ViewModel() {
    private val _resultado = MutableStateFlow<QrResultado>(QrResultado.Inactivo)
    val resultado: StateFlow<QrResultado> = _resultado.asStateFlow()

    private val _ultimoCodigoLeido = MutableStateFlow<String?>(null)
    val ultimoCodigoLeido: StateFlow<String?> = _ultimoCodigoLeido.asStateFlow()

    fun procesarCodigoQr(codigo: String) {
        val trimmed = codigo.trim()
        _ultimoCodigoLeido.value = trimmed

        when {
            trimmed.startsWith("OURSOUR:PRODUCT:", ignoreCase = true) -> {
                val id = trimmed.substringAfterLast(":").toIntOrNull() ?: 1
                val nombre = when(id) {
                    1 -> "Our Sour Limón Clásico (1000ml)"
                    2 -> "Our Sour Maracuyá Exótico (1000ml)"
                    3 -> "Our Sour Jengibre & Menta (1000ml)"
                    else -> "Producto Our Sour #$id"
                }
                _resultado.value = QrResultado.ProductoDetectado(id, nombre)
            }
            trimmed.startsWith("OURSOUR:RECIPE:", ignoreCase = true) -> {
                val id = trimmed.substringAfterLast(":").toIntOrNull() ?: 1
                val titulo = when(id) {
                    1 -> "Pisco Sour Tradicional Our Sour"
                    2 -> "Gin Sour Botánico"
                    3 -> "Maracuyá Sour Tropical"
                    else -> "Receta Our Sour #$id"
                }
                _resultado.value = QrResultado.RecetaDetectada(id, titulo)
            }
            else -> {
                val id = trimmed.toIntOrNull()
                if (id != null) {
                    _resultado.value = QrResultado.ProductoDetectado(id, "Producto Our Sour #$id")
                } else {
                    _resultado.value = QrResultado.Desconocido(trimmed)
                }
            }
        }
    }

    fun reiniciar() {
        _resultado.value = QrResultado.Inactivo
        _ultimoCodigoLeido.value = null
    }

    fun simularEscaneoBotellaLimon() {
        procesarCodigoQr("OURSOUR:PRODUCT:1")
    }

    fun simularEscaneoBotellaMaracuya() {
        procesarCodigoQr("OURSOUR:PRODUCT:2")
    }

    fun simularEscaneoRecetaPiscoSour() {
        procesarCodigoQr("OURSOUR:RECIPE:1")
    }
}
