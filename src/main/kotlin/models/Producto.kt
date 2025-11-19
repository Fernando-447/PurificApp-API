package models

import kotlinx.serialization.Serializable

@Serializable
data class Producto(
    val id: Int = 0,
    val purificadoraId: Int,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val stock: Int = 0,
    val activo: Boolean = true,
    val fechaCreacion: String = ""
)

@Serializable
data class ProductoRequest(
    val purificadoraId: Int,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val stock: Int
)