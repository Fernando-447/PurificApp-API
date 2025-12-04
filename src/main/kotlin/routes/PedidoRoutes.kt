package routes

import models.CrearPedidoRequest
import services.PedidoService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.pedidoRoutes() {
    val pedidoService = PedidoService()

    route("/pedidos") {

        // POST /api/pedidos
        post {
            val request = call.receive<CrearPedidoRequest>()
            val pedido = pedidoService.crearPedido(request)

            if (pedido != null) {
                call.respond(HttpStatusCode.Created, pedido)
            } else {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Error al crear pedido (verifica stock)"))
            }
        }

        // GET /api/pedidos/{id}
        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val pedido = pedidoService.getPedidoById(id)

            if (pedido != null) {
                call.respond(HttpStatusCode.OK, pedido)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Pedido no encontrado"))
            }
        }

        // GET /api/pedidos/cliente/{id}
        get("/cliente/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val pedidos = pedidoService.getPedidosCliente(id)
            call.respond(HttpStatusCode.OK, pedidos)
        }

        // GET /api/pedidos/purificadora/{id}/pendientes
        get("/purificadora/{id}/pendientes") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val pedidos = pedidoService.getPedidosPendientes(id)
            call.respond(HttpStatusCode.OK, pedidos)
        }

        // GET /api/pedidos/repartidor/{id}
        get("/repartidor/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val pedidos = pedidoService.getPedidosRepartidor(id)
            call.respond(HttpStatusCode.OK, pedidos)
        }

        // GET /api/pedidos/{id}/detalles
        get("/{id}/detalles") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val detalles = pedidoService.getDetallesPedido(id)
            call.respond(HttpStatusCode.OK, detalles)
        }

        // PATCH /api/pedidos/{id}/asignar-repartidor
        patch("/{id}/asignar-repartidor") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@patch
            }

            val body = call.receive<Map<String, Int>>()
            val repartidorId = body["repartidorId"]

            if (repartidorId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "repartidorId requerido"))
                return@patch
            }

            val success = pedidoService.asignarRepartidor(id, repartidorId)

            if (success) {
                call.respond(HttpStatusCode.OK, mapOf("success" to true, "message" to "Repartidor asignado"))
            } else {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al asignar repartidor"))
            }
        }

        // PATCH /api/pedidos/{id}/estado
        patch("/{id}/estado") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@patch
            }

            val body = call.receive<Map<String, String>>()
            val nuevoEstado = body["estado"]
            val observaciones = body["observaciones"] ?: ""

            if (nuevoEstado == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "estado requerido"))
                return@patch
            }

            val success = pedidoService.actualizarEstado(id, nuevoEstado, observaciones)

            if (success) {
                call.respond(HttpStatusCode.OK, mapOf("success" to true, "message" to "Estado actualizado"))
            } else {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al actualizar estado"))
            }
        }

        // PATCH /api/pedidos/{id}/entregar
        patch("/{id}/entregar") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@patch
            }

            val body = call.receive<Map<String, String>>()
            val observaciones = body["observaciones"] ?: "Entregado exitosamente"

            val success = pedidoService.marcarComoEntregado(id, observaciones)

            if (success) {
                call.respond(HttpStatusCode.OK, mapOf("success" to true, "message" to "Pedido entregado"))
            } else {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al marcar como entregado"))
            }
        }

        // Cancelar pedido
        patch("/{id}/cancelar") {
            try {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@patch call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))

                val body = call.receive<Map<String, String>>()
                val motivo = body["motivo"] ?: ""

                val resultado = pedidoService.cancelarPedido(id, motivo)

                // Convertir a un mapa con tipos consistentes
                val response = if (resultado["success"] as? Boolean == true) {
                    mapOf(
                        "success" to "true",
                        "message" to (resultado["message"] as? String ?: "Pedido cancelado")
                    )
                } else {
                    mapOf(
                        "success" to "false",
                        "error" to (resultado["error"] as? String ?: "Error al cancelar")
                    )
                }

                if (resultado["success"] as? Boolean == true) {
                    call.respond(HttpStatusCode.OK, response)
                } else {
                    call.respond(HttpStatusCode.BadRequest, response)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("success" to "false", "error" to "Error: ${e.message}")
                )
            }
        }
    }
}