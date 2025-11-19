package routes

import services.EstadisticasService
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.estadisticasRoutes() {
    val estadisticasService = EstadisticasService()

    route("/estadisticas") {

        // GET /api/estadisticas/purificadora/{id}
        get("/purificadora/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val estadisticas = estadisticasService.getEstadisticasPurificadora(id)

            if (estadisticas != null) {
                call.respond(HttpStatusCode.OK, estadisticas)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Estadísticas no encontradas"))
            }
        }

        // GET /api/estadisticas/repartidores/{purificadoraId}
        get("/repartidores/{purificadoraId}") {
            val id = call.parameters["purificadoraId"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val rendimiento = estadisticasService.getRendimientoRepartidores(id)
            call.respond(HttpStatusCode.OK, rendimiento)
        }
    }
}