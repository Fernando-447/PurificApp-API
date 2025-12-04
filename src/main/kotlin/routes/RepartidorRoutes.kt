package routes

import services.RepartidorService
import io.ktor.http.*
import io.ktor.server.request.receive
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.repartidorRoutes() {
    val repartidorService = RepartidorService()

    route("/repartidores") {

        // GET /api/repartidores/purificadora/{id}
        get("/purificadora/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val repartidores = repartidorService.getRepartidoresByPurificadora(id)
            call.respond(HttpStatusCode.OK, repartidores)
        }

        // GET /api/repartidores/purificadora/{id}/disponibles
        get("/purificadora/{id}/disponibles") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val repartidores = repartidorService.getRepartidoresDisponibles(id)
            call.respond(HttpStatusCode.OK, repartidores)
        }

        // GET /api/repartidores/{id}
        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val repartidor = repartidorService.getRepartidorById(id)

            if (repartidor != null) {
                call.respond(HttpStatusCode.OK, repartidor)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Repartidor no encontrado"))
            }
        }

        // GET /api/repartidores/usuario/{id}
        get("/usuario/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val repartidor = repartidorService.getRepartidorByUsuario(id)

            if (repartidor != null) {
                call.respond(HttpStatusCode.OK, repartidor)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Repartidor no encontrado"))
            }
        }

        // POST /api/repartidores
        post {
            try {
                val body = call.receive<Map<String, Any>>()
                val usuarioId = (body["usuarioId"] as? Double)?.toInt() ?: (body["usuarioId"] as Int)
                val purificadoraId = (body["purificadoraId"] as? Double)?.toInt() ?: (body["purificadoraId"] as Int)
                val zonaAsignada = body["zonaAsignada"] as? String ?: ""

                val repartidor = repartidorService.crearRepartidor(usuarioId, purificadoraId, zonaAsignada)

                if (repartidor != null) {
                    call.respond(HttpStatusCode.Created, repartidor)
                } else {
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al crear repartidor"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
            }
        }

        // PUT /api/repartidores/{id}
        put("/{id}") {
            try {
                val id = call.parameters["id"]?.toIntOrNull() ?: return@put call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "ID inválido")
                )

                val body = call.receive<Map<String, String>>()
                val zonaAsignada = body["zonaAsignada"] ?: ""
                val nombre = body["nombre"] ?: ""
                val telefono = body["telefono"] ?: ""
                val email = body["email"] ?: ""
                val password = body["password"] // Puede ser null o vacío
                val success = repartidorService.actualizarRepartidor(id, zonaAsignada, nombre, telefono, email, password)

                if (success) {
                    call.respond(HttpStatusCode.OK, mapOf("success" to "true", "message" to "Repartidor actualizado"))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Repartidor no encontrado"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
            }
        }

        // DELETE /api/repartidores/{id}
        delete("/{id}") {
            try {
                val id = call.parameters["id"]?.toIntOrNull() ?: return@delete call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "ID inválido")
                )

                val success = repartidorService.eliminarRepartidor(id)

                if (success) {
                    call.respond(HttpStatusCode.OK, mapOf("success" to "true", "message" to "Repartidor eliminado"))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Repartidor no encontrado"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
            }
        }
    }
}