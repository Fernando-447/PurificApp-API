package routes

import models.DireccionRequest
import services.DireccionService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.direccionRoutes() {
    val direccionService = DireccionService()

    route("/direcciones") {

        // GET /api/direcciones/usuario/{id}
        get("/usuario/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val direcciones = direccionService.getDireccionesByUsuario(id)
            call.respond(HttpStatusCode.OK, direcciones)
        }

        // GET /api/direcciones/{id}
        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val direccion = direccionService.getDireccionById(id)

            if (direccion != null) {
                call.respond(HttpStatusCode.OK, direccion)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Dirección no encontrada"))
            }
        }

        // POST /api/direcciones
        post {
            val request = call.receive<DireccionRequest>()
            val direccion = direccionService.createDireccion(request)

            if (direccion != null) {
                call.respond(HttpStatusCode.Created, direccion)
            } else {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al crear dirección"))
            }
        }

        // PUT /api/direcciones/{id}
        put("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@put
            }

            val request = call.receive<DireccionRequest>()
            val success = direccionService.updateDireccion(id, request)

            if (success) {
                call.respond(HttpStatusCode.OK, mapOf("success" to true, "message" to "Dirección actualizada"))
            } else {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al actualizar"))
            }
        }

        // DELETE /api/direcciones/{id}
        delete("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@delete
            }

            val success = direccionService.deleteDireccion(id)

            if (success) {
                call.respond(HttpStatusCode.OK, mapOf("success" to true, "message" to "Dirección eliminada"))
            } else {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al eliminar"))
            }
        }

        // PATCH /api/direcciones/{id}/principal
        patch("/{id}/principal") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@patch
            }

            val body = call.receive<Map<String, Int>>()
            val usuarioId = body["usuarioId"]

            if (usuarioId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "usuarioId requerido"))
                return@patch
            }

            val success = direccionService.marcarComoPrincipal(id, usuarioId)

            if (success) {
                call.respond(HttpStatusCode.OK, mapOf("success" to true, "message" to "Dirección marcada como principal"))
            } else {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al actualizar"))
            }
        }
    }
}