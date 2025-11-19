package services

import config.DatabaseFactory.dbQuery
import config.toMap
import models.EstadisticasProveedor
import models.ProductoEstadistica
import models.RepartidorRendimiento
import java.math.BigDecimal

class EstadisticasService {

    /**
     * Obtener estadísticas generales de una purificadora
     */
    suspend fun getEstadisticasPurificadora(purificadoraId: Int): EstadisticasProveedor {
        return dbQuery { connection ->
            // Ventas totales
            val ventasStatement = connection.prepareStatement(
                """
                SELECT 
                    COALESCE(SUM(total), 0) as ventas_totales,
                    COUNT(*) as total_pedidos
                FROM pedidos 
                WHERE purificadora_id = ?
                AND estado = 'Entregado'
                """
            )
            ventasStatement.setInt(1, purificadoraId)
            val ventasResult = ventasStatement.executeQuery()

            var ventasTotales = 0.0
            var pedidosEntregados = 0

            if (ventasResult.next()) {
                ventasTotales = (ventasResult.getObject("ventas_totales") as? BigDecimal)?.toDouble() ?: 0.0
                pedidosEntregados = ventasResult.getInt("total_pedidos")
            }

            // Pedidos por estado
            val estadosStatement = connection.prepareStatement(
                """
                SELECT 
                    SUM(CASE WHEN estado = 'Pendiente' THEN 1 ELSE 0 END) as pendientes,
                    SUM(CASE WHEN estado = 'En proceso' THEN 1 ELSE 0 END) as en_proceso,
                    SUM(CASE WHEN estado = 'Cancelado' THEN 1 ELSE 0 END) as cancelados
                FROM pedidos 
                WHERE purificadora_id = ?
                """
            )
            estadosStatement.setInt(1, purificadoraId)
            val estadosResult = estadosStatement.executeQuery()

            var pendientes = 0
            var enProceso = 0
            var cancelados = 0

            if (estadosResult.next()) {
                pendientes = estadosResult.getInt("pendientes")
                enProceso = estadosResult.getInt("en_proceso")
                cancelados = estadosResult.getInt("cancelados")
            }

            // Clientes únicos
            val clientesStatement = connection.prepareStatement(
                """
                SELECT COUNT(DISTINCT cliente_id) as clientes_unicos
                FROM pedidos
                WHERE purificadora_id = ?
                """
            )
            clientesStatement.setInt(1, purificadoraId)
            val clientesResult = clientesStatement.executeQuery()

            var clientesUnicos = 0
            if (clientesResult.next()) {
                clientesUnicos = clientesResult.getInt("clientes_unicos")
            }

            // Total de repartidores
            val repartidoresStatement = connection.prepareStatement(
                "SELECT COUNT(*) as total FROM repartidores WHERE purificadora_id = ?"
            )
            repartidoresStatement.setInt(1, purificadoraId)
            val repartidoresResult = repartidoresStatement.executeQuery()

            var totalRepartidores = 0
            if (repartidoresResult.next()) {
                totalRepartidores = repartidoresResult.getInt("total")
            }

            // Productos más vendidos
            val productosStatement = connection.prepareStatement(
                """
                SELECT 
                    p.nombre,
                    SUM(dp.cantidad) as cantidad_vendida
                FROM detalle_pedidos dp
                JOIN pedidos ped ON dp.pedido_id = ped.id
                JOIN productos p ON dp.producto_id = p.id
                WHERE ped.purificadora_id = ?
                AND ped.estado = 'Entregado'
                GROUP BY p.id, p.nombre
                ORDER BY cantidad_vendida DESC
                LIMIT 5
                """
            )
            productosStatement.setInt(1, purificadoraId)
            val productosResult = productosStatement.executeQuery()

            val productosMasVendidos = mutableListOf<ProductoEstadistica>()
            while (productosResult.next()) {
                productosMasVendidos.add(
                    ProductoEstadistica(
                        nombre = productosResult.getString("nombre"),
                        cantidadVendida = productosResult.getInt("cantidad_vendida")
                    )
                )
            }

            EstadisticasProveedor(
                ventasTotales = ventasTotales,
                pedidosEntregados = pedidosEntregados,
                pedidosPendientes = pendientes,
                pedidosEnProceso = enProceso,
                pedidosCancelados = cancelados,
                clientesUnicos = clientesUnicos,
                totalRepartidores = totalRepartidores,
                productosMasVendidos = productosMasVendidos
            )
        }
    }

    /**
     * Obtener rendimiento de repartidores
     */
    suspend fun getRendimientoRepartidores(purificadoraId: Int): List<RepartidorRendimiento> {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                SELECT 
                    u.nombre,
                    r.pedidos_completados,
                    r.zona_asignada,
                    r.disponible,
                    COUNT(CASE WHEN p.estado NOT IN ('Entregado', 'Cancelado') THEN 1 END) as pedidos_activos
                FROM repartidores r
                JOIN usuarios u ON r.usuario_id = u.id
                LEFT JOIN pedidos p ON p.repartidor_id = r.usuario_id
                WHERE r.purificadora_id = ?
                GROUP BY r.id, u.nombre, r.pedidos_completados, r.zona_asignada, r.disponible
                ORDER BY r.pedidos_completados DESC
                """
            )
            statement.setInt(1, purificadoraId)

            val resultSet = statement.executeQuery()
            val repartidores = mutableListOf<RepartidorRendimiento>()

            while (resultSet.next()) {
                repartidores.add(
                    RepartidorRendimiento(
                        nombre = resultSet.getString("nombre"),
                        pedidosCompletados = resultSet.getInt("pedidos_completados"),
                        pedidosActivos = resultSet.getInt("pedidos_activos"),
                        zonaAsignada = resultSet.getString("zona_asignada"),
                        disponible = resultSet.getBoolean("disponible")
                    )
                )
            }

            repartidores
        }
    }
}