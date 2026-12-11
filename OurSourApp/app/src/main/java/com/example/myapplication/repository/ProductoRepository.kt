package com.example.myapplication.repository

import com.example.myapplication.model.ProductoOurSour
import com.example.myapplication.network.RetrofitClient

class ProductoRepository {
    suspend fun cargarProductos(): List<ProductoOurSour> =
        RetrofitClient.api.productos().map { p ->
            ProductoOurSour(
                id = p.id.toInt(),
                nombre = p.name,
                descripcion = p.description ?: "",
                precio = p.price.toInt(),
                volumenMl = p.volumeMl ?: 0,
                stock = p.stock,
                badge = when {
                    p.volumeMl == null -> "Accesorios"
                    p.stock <= 0 -> "Agotado"
                    else -> "Our Sour"
                }
            )
        }
}
