package com.example.myapplication.repository

import com.example.myapplication.dao.PedidoDao
import com.example.myapplication.model.CartItemEntity
import com.example.myapplication.model.PedidoEntity
import com.example.myapplication.network.OrderDto
import com.example.myapplication.network.OrderItemRequest
import com.example.myapplication.network.OrderRequest
import com.example.myapplication.network.RetrofitClient
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class PedidoRepository(
    private val pedidoDao: PedidoDao
) {
    val pedidos: Flow<List<PedidoEntity>> = pedidoDao.listarPedidos()

    suspend fun crearPedido(
        direccion: String,
        ciudad: String,
        items: List<CartItemEntity>
    ): PedidoEntity {
        val orden = RetrofitClient.api.crearPedido(
            OrderRequest(
                shippingAddress = direccion,
                city = ciudad,
                paymentMethod = "SANDBOX_CARD",
                items = items.map { OrderItemRequest(it.productoId.toLong(), it.cantidad) }
            )
        )
        val pedido = aEntidad(orden)
        pedidoDao.insertarPedido(pedido)
        return pedido
    }

    suspend fun sincronizar() {
        val remotos = RetrofitClient.api.misPedidos()
        pedidoDao.vaciar()
        remotos.forEach { pedidoDao.insertarPedido(aEntidad(it)) }
    }

    suspend fun vaciarLocal() = pedidoDao.vaciar()

    private fun aEntidad(o: OrderDto) = PedidoEntity(
        id = o.id.toInt(),
        codigoSeguimiento = "OS-%05d".format(o.id),
        fecha = formatearFecha(o.orderDate),
        direccion = o.shippingAddress,
        ciudad = o.city,
        total = o.total.toInt(),
        estado = if (o.status == "PAID") "PAGADO (SANDBOX)" else o.status,
        cantidadItems = o.items.sumOf { it.quantity }
    )

    private fun formatearFecha(iso: String?): String = runCatching {
        LocalDateTime.parse(iso).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
    }.getOrDefault(iso ?: "")
}
