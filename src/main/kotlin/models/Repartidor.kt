package models

import kotlinx.serialization.Serializable

@Serializable
data class Repartidor(
    val id: Int = 0,
    val usuarioId: Int,
    val purificadoraId: Int,
    val zonaAsignada: String,
    val disponible: Boolean = true,
    val pedidosCompletados: Int = 0,
)

@Serializable
data class RepartidorRequest(
    val usuarioId: Int,
    val purificadoraId: Int,
    val zonaAsignada: String,
    val disponible: Boolean = true
)
