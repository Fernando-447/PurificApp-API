package models

import kotlinx.serialization.Serializable

@Serializable
data class Pedido(
    val id: Int = 0,
    val clienteId: Int,
    val purificadoraId: Int,
    val repartidorId: Int? = null,
    val direccionId: Int,
    val total: Double,
    val estado: String,
    val fechaPedido: String = "",
    val fechaEntrega: String? = null,
    val tiempoEspera: Int = 30,
    val referenciasAdicionales: String = ""
)

@Serializable
data class DetallePedido(
    val id: Int = 0,
    val pedidoId: Int,
    val productoId: Int,
    val cantidad: Int,
    val precioUnitario: Double,
    val subTotal: Double
)

@Serializable
data class CrearPedidoRequest(
    val clienteId: Int,
    val purificadoraId: Int,
    val direccionId: Int,
    val productoId: Int,
    val cantidad: Int,
    val referenciasAdicionales: String = ""
)