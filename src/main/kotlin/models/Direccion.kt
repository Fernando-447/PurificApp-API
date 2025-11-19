package models

import kotlinx.serialization.Serializable

@Serializable
data class Direccion(
    val id: Int = 0,
    val usuarioId: Int,
    val calleNumero: String,
    val colonia: String,
    val ciudad: String,
    val codigoPostal: String,
    val referencia: String = "",
    val esPrincipal: Boolean = false
)

@Serializable
data class DireccionRequest(
    val usuarioId: Int,
    val calleNumero: String,
    val colonia: String,
    val ciudad: String,
    val codigoPostal: String,
    val referencia: String = "",
    val esPrincipal: Boolean = false
)