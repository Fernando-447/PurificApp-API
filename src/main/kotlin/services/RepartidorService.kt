package services

import config.DatabaseFactory.dbQuery
import config.toList
import config.toMap
import models.Repartidor

class RepartidorService {

    /**
     * Obtener repartidores de una purificadora
     */
    suspend fun getRepartidoresByPurificadora(purificadoraId: Int): List<Repartidor> {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM repartidores WHERE purificadora_id = ? ORDER BY id"
            )
            statement.setInt(1, purificadoraId)

            val resultSet = statement.executeQuery()
            val repartidores = resultSet.toList()

            repartidores.map { data ->
                Repartidor(
                    id = data["id"] as Int,
                    usuarioId = data["usuario_id"] as Int,
                    purificadoraId = data["purificadora_id"] as Int,
                    zonaAsignada = data["zona_asignada"] as String,
                    disponible = data["disponible"] as Boolean,
                    pedidosCompletados = data["pedidos_completados"] as Int
                )
            }
        }
    }

    /**
     * Obtener solo repartidores disponibles
     */
    suspend fun getRepartidoresDisponibles(purificadoraId: Int): List<Repartidor> {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                SELECT * FROM repartidores 
                WHERE purificadora_id = ? AND disponible = TRUE 
                ORDER BY pedidos_completados ASC
                """
            )
            statement.setInt(1, purificadoraId)

            val resultSet = statement.executeQuery()
            val repartidores = resultSet.toList()

            repartidores.map { data ->
                Repartidor(
                    id = data["id"] as Int,
                    usuarioId = data["usuario_id"] as Int,
                    purificadoraId = data["purificadora_id"] as Int,
                    zonaAsignada = data["zona_asignada"] as String,
                    disponible = data["disponible"] as Boolean,
                    pedidosCompletados = data["pedidos_completados"] as Int
                )
            }
        }
    }

    /**
     * Obtener repartidor por ID
     */
    suspend fun getRepartidorById(id: Int): Repartidor? {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM repartidores WHERE id = ?"
            )
            statement.setInt(1, id)

            val resultSet = statement.executeQuery()

            if (resultSet.next()) {
                val data = resultSet.toMap()
                Repartidor(
                    id = data["id"] as Int,
                    usuarioId = data["usuario_id"] as Int,
                    purificadoraId = data["purificadora_id"] as Int,
                    zonaAsignada = data["zona_asignada"] as String,
                    disponible = data["disponible"] as Boolean,
                    pedidosCompletados = data["pedidos_completados"] as Int
                )
            } else null
        }
    }

    /**
     * Obtener repartidor por usuario ID
     */
    suspend fun getRepartidorByUsuario(usuarioId: Int): Repartidor? {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM repartidores WHERE usuario_id = ?"
            )
            statement.setInt(1, usuarioId)

            val resultSet = statement.executeQuery()

            if (resultSet.next()) {
                val data = resultSet.toMap()
                Repartidor(
                    id = data["id"] as Int,
                    usuarioId = data["usuario_id"] as Int,
                    purificadoraId = data["purificadora_id"] as Int,
                    zonaAsignada = data["zona_asignada"] as String,
                    disponible = data["disponible"] as Boolean,
                    pedidosCompletados = data["pedidos_completados"] as Int
                )
            } else null
        }
    }
}