package routes

import services.PurificadoraService
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.purificadoraRoutes() {
    val purificadoraService = PurificadoraService()

    route("/purificadoras") {

        // GET /api/purificadoras
        get {
            val purificadoras = purificadoraService.getPurificadorasActivas()
            call.respond(HttpStatusCode.OK, purificadoras)
        }

        // GET /api/purificadoras/{id}
        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val purificadora = purificadoraService.getPurificadoraById(id)

            if (purificadora != null) {
                call.respond(HttpStatusCode.OK, purificadora)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Purificadora no encontrada"))
            }
        }

        // GET /api/purificadoras/proveedor/{id}
        get("/proveedor/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val purificadora = purificadoraService.getPurificadoraByProveedor(id)

            if (purificadora != null) {
                call.respond(HttpStatusCode.OK, purificadora)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Purificadora no encontrada"))
            }
        }
    }
}