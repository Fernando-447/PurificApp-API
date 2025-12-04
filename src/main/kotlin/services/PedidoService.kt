package services

import config.DatabaseFactory.dbQuery
import config.toList
import config.toMap
import models.*
import java.sql.Statement

class PedidoService {

    /**
     * Crear pedido completo (pedido + detalle + historial)
     */
    suspend fun crearPedido(request: CrearPedidoRequest): Pedido? {
        // Primero, obtener el precio del producto
        val productoService = ProductoService()
        val producto = productoService.getProductoById(request.productoId)
            ?: return null

        // Verificar stock
        if (producto.stock < request.cantidad) {
            return null
        }

        val total = producto.precio * request.cantidad

        // Crear el pedido
        val pedidoId = dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                INSERT INTO pedidos 
                (cliente_id, purificadora_id, direccion_id, total, estado, referencias_adicionales) 
                VALUES (?, ?, ?, ?, 'Pendiente', ?)
                """,
                Statement.RETURN_GENERATED_KEYS
            )

            statement.setInt(1, request.clienteId)
            statement.setInt(2, request.purificadoraId)
            statement.setInt(3, request.direccionId)
            statement.setDouble(4, total)
            statement.setString(5, request.referenciasAdicionales)

            statement.executeUpdate()

            val generatedKeys = statement.generatedKeys
            if (generatedKeys.next()) {
                generatedKeys.getInt(1)
            } else null
        }

        if (pedidoId == null) return null

        // Crear detalle del pedido
        dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                INSERT INTO detalle_pedidos 
                (pedido_id, producto_id, cantidad, precio_unitario, sub_total) 
                VALUES (?, ?, ?, ?, ?)
                """
            )

            statement.setInt(1, pedidoId)
            statement.setInt(2, request.productoId)
            statement.setInt(3, request.cantidad)
            statement.setDouble(4, producto.precio)
            statement.setDouble(5, total)

            statement.executeUpdate()
        }

        // Registrar en historial
        dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                INSERT INTO pedido_historial 
                (pedido_id, estado_anterior, estado_nuevo, observaciones) 
                VALUES (?, '', 'Pendiente', 'Pedido creado')
                """
            )

            statement.setInt(1, pedidoId)
            statement.executeUpdate()
        }

        // Reducir stock
        productoService.reducirStock(request.productoId, request.cantidad)

        // Retornar el pedido creado
        return getPedidoById(pedidoId)
    }

    /**
     * Obtener pedido por ID
     */
    suspend fun getPedidoById(id: Int): Pedido? {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM pedidos WHERE id = ?"
            )
            statement.setInt(1, id)

            val resultSet = statement.executeQuery()

            if (resultSet.next()) {
                val data = resultSet.toMap()
                Pedido(
                    id = data["id"] as Int,
                    clienteId = data["cliente_id"] as Int,
                    purificadoraId = data["purificadora_id"] as Int,
                    repartidorId = data["repartidor_id"] as? Int,
                    direccionId = data["direccion_id"] as Int,
                    total = (data["total"] as java.math.BigDecimal).toDouble(),
                    estado = data["estado"] as String,
                    fechaPedido = data["fecha_pedido"].toString(),
                    fechaEntrega = data["fecha_entrega"]?.toString(),
                    tiempoEspera = data["tiempo_espera"] as Int,
                    referenciasAdicionales = (data["referencias_adicionales"] as? String) ?: ""
                )
            } else null
        }
    }

    /**
     * Obtener pedidos de un cliente
     */
    suspend fun getPedidosCliente(clienteId: Int): List<Pedido> {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                SELECT * FROM pedidos 
                WHERE cliente_id = ? 
                ORDER BY fecha_pedido DESC
                """
            )
            statement.setInt(1, clienteId)

            val resultSet = statement.executeQuery()
            val pedidos = resultSet.toList()

            pedidos.map { data ->
                Pedido(
                    id = data["id"] as Int,
                    clienteId = data["cliente_id"] as Int,
                    purificadoraId = data["purificadora_id"] as Int,
                    repartidorId = data["repartidor_id"] as? Int,
                    direccionId = data["direccion_id"] as Int,
                    total = (data["total"] as java.math.BigDecimal).toDouble(),
                    estado = data["estado"] as String,
                    fechaPedido = data["fecha_pedido"].toString(),
                    fechaEntrega = data["fecha_entrega"]?.toString(),
                    tiempoEspera = data["tiempo_espera"] as Int,
                    referenciasAdicionales = (data["referencias_adicionales"] as? String) ?: ""
                )
            }
        }
    }

    /**
     * Obtener pedidos pendientes de una purificadora
     */
    suspend fun getPedidosPendientes(purificadoraId: Int): List<Pedido> {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                SELECT * FROM pedidos 
                WHERE purificadora_id = ? AND estado = 'Pendiente'
                ORDER BY fecha_pedido ASC
                """
            )
            statement.setInt(1, purificadoraId)

            val resultSet = statement.executeQuery()
            val pedidos = resultSet.toList()

            pedidos.map { data ->
                Pedido(
                    id = data["id"] as Int,
                    clienteId = data["cliente_id"] as Int,
                    purificadoraId = data["purificadora_id"] as Int,
                    repartidorId = data["repartidor_id"] as? Int,
                    direccionId = data["direccion_id"] as Int,
                    total = (data["total"] as java.math.BigDecimal).toDouble(),
                    estado = data["estado"] as String,
                    fechaPedido = data["fecha_pedido"].toString(),
                    fechaEntrega = data["fecha_entrega"]?.toString(),
                    tiempoEspera = data["tiempo_espera"] as Int,
                    referenciasAdicionales = (data["referencias_adicionales"] as? String) ?: ""
                )
            }
        }
    }

    /**
     * Obtener pedidos activos de un repartidor
     */
    suspend fun getPedidosRepartidor(repartidorId: Int): List<Pedido> {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                SELECT * FROM pedidos 
                WHERE repartidor_id = ? 
                AND estado NOT IN ('Entregado', 'Cancelado')
                ORDER BY fecha_pedido ASC
                """
            )
            statement.setInt(1, repartidorId)

            val resultSet = statement.executeQuery()
            val pedidos = resultSet.toList()

            pedidos.map { data ->
                Pedido(
                    id = data["id"] as Int,
                    clienteId = data["cliente_id"] as Int,
                    purificadoraId = data["purificadora_id"] as Int,
                    repartidorId = data["repartidor_id"] as? Int,
                    direccionId = data["direccion_id"] as Int,
                    total = (data["total"] as java.math.BigDecimal).toDouble(),
                    estado = data["estado"] as String,
                    fechaPedido = data["fecha_pedido"].toString(),
                    fechaEntrega = data["fecha_entrega"]?.toString(),
                    tiempoEspera = data["tiempo_espera"] as Int,
                    referenciasAdicionales = (data["referencias_adicionales"] as? String) ?: ""
                )
            }
        }
    }

    /**
     * Obtener detalles de un pedido
     */
    suspend fun getDetallesPedido(pedidoId: Int): List<DetallePedido> {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM detalle_pedidos WHERE pedido_id = ?"
            )
            statement.setInt(1, pedidoId)

            val resultSet = statement.executeQuery()
            val detalles = resultSet.toList()

            detalles.map { data ->
                DetallePedido(
                    id = data["id"] as Int,
                    pedidoId = data["pedido_id"] as Int,
                    productoId = data["producto_id"] as Int,
                    cantidad = data["cantidad"] as Int,
                    precioUnitario = (data["precio_unitario"] as java.math.BigDecimal).toDouble(),
                    subTotal = (data["sub_total"] as java.math.BigDecimal).toDouble()
                )
            }
        }
    }

    /**
     * Asignar repartidor a pedido
     * Permitir múltiples pedidos por repartidor
     */
    suspend fun asignarRepartidor(pedidoId: Int, repartidorId: Int): Boolean {
        val success = dbQuery { connection ->
            // Actualizar pedido
            val statement = connection.prepareStatement(
                """
            UPDATE pedidos 
            SET repartidor_id = ?, estado = 'En proceso'
            WHERE id = ?
            """
            )
            statement.setInt(1, repartidorId)
            statement.setInt(2, pedidoId)

            statement.executeUpdate() > 0
        }

        if (success) {
            // Registrar en historial
            dbQuery { connection ->
                val statement = connection.prepareStatement(
                    """
                INSERT INTO pedido_historial 
                (pedido_id, estado_anterior, estado_nuevo, observaciones) 
                VALUES (?, 'Pendiente', 'En proceso', 'Asignado a repartidor')
                """
                )
                statement.setInt(1, pedidoId)
                statement.executeUpdate()
            }

            // Actualizar disponibilidad basada en cantidad de pedidos activos
            actualizarDisponibilidadRepartidor(repartidorId)
        }

        return success
    }

    /**
     * Actualiza la disponibilidad del repartidor según sus pedidos activos
     */
    private suspend fun actualizarDisponibilidadRepartidor(repartidorId: Int) {
        dbQuery { connection ->
            // Contar pedidos activos del repartidor
            val countStatement = connection.prepareStatement(
                """
            SELECT COUNT(*) as total 
            FROM pedidos 
            WHERE repartidor_id = ? 
            AND estado NOT IN ('Entregado', 'Cancelado')
            """
            )
            countStatement.setInt(1, repartidorId)
            val resultSet = countStatement.executeQuery()

            var pedidosActivos = 0
            if (resultSet.next()) {
                pedidosActivos = resultSet.getInt("total")
            }

            // Marcar como no disponible si tiene 5 o más pedidos activos
            val disponible = pedidosActivos <= 20

            val updateStatement = connection.prepareStatement(
                "UPDATE repartidores SET disponible = ? WHERE usuario_id = ?"
            )
            updateStatement.setBoolean(1, disponible)
            updateStatement.setInt(2, repartidorId)
            updateStatement.executeUpdate()
        }
    }

    /**
     * Actualizar estado de pedido
     * Actualizar disponibilidad al entregar
     */
    suspend fun actualizarEstado(pedidoId: Int, nuevoEstado: String, observaciones: String = ""): Boolean {
        val pedido = getPedidoById(pedidoId) ?: return false
        val estadoAnterior = pedido.estado

        val success = dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
            UPDATE pedidos 
            SET estado = ?, fecha_entrega = ${if (nuevoEstado == "Entregado") "NOW()" else "fecha_entrega"}
            WHERE id = ?
            """
            )
            statement.setString(1, nuevoEstado)
            statement.setInt(2, pedidoId)

            statement.executeUpdate() > 0
        }

        if (success) {
            // Registrar en historial
            dbQuery { connection ->
                val statement = connection.prepareStatement(
                    """
                INSERT INTO pedido_historial 
                (pedido_id, estado_anterior, estado_nuevo, observaciones) 
                VALUES (?, ?, ?, ?)
                """
                )
                statement.setInt(1, pedidoId)
                statement.setString(2, estadoAnterior)
                statement.setString(3, nuevoEstado)
                statement.setString(4, observaciones.ifEmpty { "Estado actualizado" })
                statement.executeUpdate()
            }

            // Si se entregó o canceló, actualizar estadísticas del repartidor
            if (pedido.repartidorId != null && (nuevoEstado == "Entregado" || nuevoEstado == "Cancelado")) {
                dbQuery { connection ->
                    // Si se entregó, incrementar contador
                    if (nuevoEstado == "Entregado") {
                        val statement = connection.prepareStatement(
                            """
                        UPDATE repartidores 
                        SET pedidos_completados = pedidos_completados + 1
                        WHERE usuario_id = ?
                        """
                        )
                        statement.setInt(1, pedido.repartidorId)
                        statement.executeUpdate()
                    }
                }

                // Actualizar disponibilidad basada en pedidos restantes
                actualizarDisponibilidadRepartidor(pedido.repartidorId)
            }
        }

        return success
    }

    /**
     * Marcar pedido como entregado
     */
    suspend fun marcarComoEntregado(pedidoId: Int, observaciones: String = ""): Boolean {
        return actualizarEstado(pedidoId, "Entregado", observaciones)
    }

    /**
     * Cancela un pedido y restaura el stock de productos
     */
    suspend fun cancelarPedido(pedidoId: Int, motivo: String): Map<String, Any> {
        // Obtener el pedido
        val pedido = getPedidoById(pedidoId)
            ?: return mapOf("success" to false, "error" to "Pedido no encontrado")

        // Validar que el pedido puede cancelarse
        if (pedido.estado !in listOf("Pendiente", "En proceso")) {
            return mapOf(
                "success" to false,
                "error" to "No se puede cancelar un pedido en estado '${pedido.estado}'"
            )
        }

        // Obtener los detalles del pedido para restaurar el stock
        val detalles = getDetallesPedido(pedidoId)
        if (detalles.isEmpty()) {
            return mapOf("success" to false, "error" to "No se encontraron detalles del pedido")
        }

        // Actualizar el estado del pedido a "Cancelado"
        val success = actualizarEstado(pedidoId, "Cancelado", motivo.ifEmpty { "Cancelado por el cliente" })

        if (success) {
            // Restaurar el stock de cada producto
            val productoService = ProductoService()
            detalles.forEach { detalle ->
                try {
                    productoService.aumentarStock(detalle.productoId, detalle.cantidad)
                } catch (e: Exception) {
                    e.printStackTrace()
                    // Continuar con los demás productos aunque uno falle
                }
            }

            return mapOf(
                "success" to true,
                "message" to "Pedido cancelado exitosamente y stock restaurado"
            )
        } else {
            return mapOf(
                "success" to false,
                "error" to "Error al cancelar el pedido"
            )
        }
    }
}