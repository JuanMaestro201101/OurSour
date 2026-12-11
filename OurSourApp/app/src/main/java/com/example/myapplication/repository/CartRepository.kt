package com.example.myapplication.repository

import com.example.myapplication.dao.CartDao
import com.example.myapplication.model.CartItemEntity
import com.example.myapplication.model.ProductoOurSour
import kotlinx.coroutines.flow.Flow

class CartRepository(
    private val cartDao: CartDao
) {
    companion object {
        const val MONTO_ENVIO_GRATIS = 50000
        const val COSTO_ENVIO_ESTANDAR = 3990
    }

    val items: Flow<List<CartItemEntity>> = cartDao.listarItems()

    suspend fun agregarProducto(producto: ProductoOurSour, cantidad: Int = 1) {
        val existente = cartDao.obtenerPorId(producto.id)
        if (existente != null) {
            cartDao.actualizar(existente.copy(cantidad = existente.cantidad + cantidad))
        } else {
            cartDao.agregarOActualizar(
                CartItemEntity(
                    productoId = producto.id,
                    nombre = producto.nombre,
                    precioUnitario = producto.precio,
                    cantidad = cantidad,
                    volumenMl = producto.volumenMl
                )
            )
        }
    }

    suspend fun modificarCantidad(productoId: Int, nuevaCantidad: Int) {
        if (nuevaCantidad <= 0) {
            cartDao.eliminarPorId(productoId)
        } else {
            val item = cartDao.obtenerPorId(productoId)
            if (item != null) {
                cartDao.actualizar(item.copy(cantidad = nuevaCantidad))
            }
        }
    }

    suspend fun eliminar(productoId: Int) {
        cartDao.eliminarPorId(productoId)
    }

    suspend fun vaciar() {
        cartDao.vaciarCarro()
    }
}
