package routes

import models.LoginRequest
import models.RegisterRequest
import models.ApiResponse
import services.AuthService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes() {
    val authService = AuthService()

    route("/auth") {

        // POST /api/auth/login
        post("/login") {
            val request = call.receive<LoginRequest>()
            val response = authService.login(request.email, request.password)

            if (response.success) {
                call.respond(HttpStatusCode.OK, response)
            } else {
                call.respond(HttpStatusCode.Unauthorized, response)
            }
        }

        // POST /api/auth/register
        post("/register") {
            val request = call.receive<RegisterRequest>()
            val response = authService.register(request)

            if (response.success) {
                call.respond(HttpStatusCode.Created, response)
            } else {
                call.respond(HttpStatusCode.BadRequest, response)
            }
        }

        // GET /api/auth/usuario/{id}
        get("/usuario/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val usuario = authService.getUsuarioById(id)

            if (usuario != null) {
                call.respond(HttpStatusCode.OK, usuario)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Usuario no encontrado"))
            }
        }

        // GET /api/auth/usuario/email/{email}
        get("/usuario/email/{email}") {
            val email = call.parameters["email"]

            if (email == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Email inválido"))
                return@get
            }

            val usuario = authService.getUsuarioByEmail(email)

            if (usuario != null) {
                call.respond(HttpStatusCode.OK, usuario)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Usuario no encontrado"))
            }
        }

        // PUT /api/auth/usuario/{id}
        put("/usuario/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@put
            }

            val body = call.receive<Map<String, String>>()
            val nombre = body["nombre"] ?: ""
            val telefono = body["telefono"] ?: ""

            if (nombre.isEmpty() || telefono.isEmpty()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Datos incompletos"))
                return@put
            }

            val success = authService.updateUsuario(id, nombre, telefono)

            if (success) {
                call.respond(
                    HttpStatusCode.OK,
                    ApiResponse(
                        success = true,
                        message = "Usuario actualizado",
                        data = null as Unit?
                    )
                )
            } else {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al actualizar"))
            }
        }

        // ✅ PATCH /api/auth/usuario/{id}/password
        patch("/usuario/{id}/password") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@patch
            }

            val body = call.receive<Map<String, String>>()
            val passwordActual = body["passwordActual"] ?: ""
            val passwordNuevo = body["passwordNuevo"] ?: ""

            if (passwordActual.isEmpty() || passwordNuevo.isEmpty()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Datos incompletos"))
                return@patch
            }

            if (passwordNuevo.length < 6) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "La contraseña debe tener al menos 6 caracteres"))
                return@patch
            }

            val success = authService.cambiarPassword(id, passwordActual, passwordNuevo)

            if (success) {
                call.respond(
                    HttpStatusCode.OK,
                    ApiResponse(
                        success = true,
                        message = "Contraseña actualizada",
                        data = null as Unit?
                    )
                )
            } else {
                call.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf("error" to "Contraseña actual incorrecta")
                )
            }
        }
    }
}