package models

import kotlinx.serialization.Serializable

@Serializable
data class Usuario(
    val id: Int = 0,
    val nombre: String,
    val email: String,
    val telefono: String,
    val password: String = "", // No incluir en respuestas
    val tipoUsuario: String, // cliente, proveedor, repartidor
    val fechaRegistro: String = ""
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val nombre: String,
    val email: String,
    val telefono: String,
    val password: String,
    val tipoUsuario: String = "cliente"
)

@Serializable
data class LoginResponse(
    val success: Boolean,
    val message: String,
    val usuario: Usuario? = null
)