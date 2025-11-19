package routes

import services.RepartidorService
import io.ktor.http.*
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
    }
}