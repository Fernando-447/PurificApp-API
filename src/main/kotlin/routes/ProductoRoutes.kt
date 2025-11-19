package routes

import models.ProductoRequest
import services.ProductoService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.productoRoutes() {
    val productoService = ProductoService()

    route("/productos") {

        // GET /api/productos/purificadora/{id}
        get("/purificadora/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val productos = productoService.getProductosPorPurificadora(id)
            call.respond(HttpStatusCode.OK, productos)
        }

        // GET /api/productos/purificadora/{id}/todos
        get("/purificadora/{id}/todos") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val productos = productoService.getTodosLosProductos(id)
            call.respond(HttpStatusCode.OK, productos)
        }

        // GET /api/productos/{id}
        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }

            val producto = productoService.getProductoById(id)

            if (producto != null) {
                call.respond(HttpStatusCode.OK, producto)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Producto no encontrado"))
            }
        }

        // POST /api/productos
        post {
            val request = call.receive<ProductoRequest>()
            val producto = productoService.createProducto(request)

            if (producto != null) {
                call.respond(HttpStatusCode.Created, producto)
            } else {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al crear producto"))
            }
        }

        // PUT /api/productos/{id}
        put("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@put
            }

            val request = call.receive<ProductoRequest>()
            val success = productoService.updateProducto(id, request)

            if (success) {
                call.respond(HttpStatusCode.OK, mapOf("success" to true, "message" to "Producto actualizado"))
            } else {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al actualizar"))
            }
        }

        // DELETE /api/productos/{id}
        delete("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@delete
            }

            val success = productoService.deleteProducto(id)

            if (success) {
                call.respond(HttpStatusCode.OK, mapOf("success" to true, "message" to "Producto eliminado"))
            } else {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al eliminar"))
            }
        }

        // PATCH /api/productos/{id}/estado
        patch("/{id}/estado") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@patch
            }

            val body = call.receive<Map<String, Boolean>>()
            val activo = body["activo"] ?: true

            val success = productoService.cambiarEstado(id, activo)

            if (success) {
                call.respond(HttpStatusCode.OK, mapOf("success" to true, "message" to "Estado actualizado"))
            } else {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al cambiar estado"))
            }
        }
    }
}