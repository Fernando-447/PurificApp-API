package services

import config.DatabaseFactory.dbQuery
import config.toList
import config.toMap
import models.Repartidor
import java.sql.Statement

class RepartidorService {

    /**
     * Obtiene la lista de todos los repartidores asociados a una purificadora específica.
     *
     * @param purificadoraId El ID de la purificadora.
     * @return Una lista de objetos [Repartidor].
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
     * Obtiene la lista de repartidores que están marcados como disponibles para una purificadora.
     * Los resultados se ordenan por número de pedidos completados de forma ascendente para equilibrar la carga.
     *
     * @param purificadoraId El ID de la purificadora.
     * @return Una lista de objetos [Repartidor] disponibles.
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
     * Busca un repartidor por su ID único.
     *
     * @param id El ID del repartidor.
     * @return El objeto [Repartidor] si se encuentra, o null si no existe.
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
     * Busca un repartidor asociado a un ID de usuario específico.
     *
     * @param usuarioId El ID del usuario.
     * @return El objeto [Repartidor] si se encuentra, o null si no existe.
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

    /**
     * Crea un nuevo registro de repartidor en la base de datos.
     *
     * @param usuarioId El ID del usuario existente que será repartidor.
     * @param purificadoraId El ID de la purificadora a la que pertenece.
     * @param zonaAsignada (Opcional) La zona geográfica asignada.
     * @return El objeto [Repartidor] creado, o null si falla la creación.
     */
    suspend fun crearRepartidor(usuarioId: Int, purificadoraId: Int, zonaAsignada: String = ""): Repartidor? {
        val nuevoId = dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
            INSERT INTO repartidores (usuario_id, purificadora_id, zona_asignada, disponible, pedidos_completados)
            VALUES (?, ?, ?, TRUE, 0)
            """,
                Statement.RETURN_GENERATED_KEYS
            )

            statement.setInt(1, usuarioId)
            statement.setInt(2, purificadoraId)
            statement.setString(3, zonaAsignada)
            statement.executeUpdate()

            val keys = statement.generatedKeys
            if (keys.next()) {
                keys.getInt(1)
            } else null
        }


        return if (nuevoId != null) {
            getRepartidorById(nuevoId)
        } else null
    }

    suspend fun actualizarRepartidor(
        id: Int,
        zonaAsignada: String,
        nombre: String,
        telefono: String,
        email: String,
        password: String? = null
    ): Boolean {
        // Obtener repartidor ANTES del dbQuery
        val repartidor = getRepartidorById(id) ?: return false

        return dbQuery { connection ->
            // Actualizar datos del usuario (incluyendo email y opcionalmente password)
            val updateSql = if (password != null && password.isNotEmpty()) {
                "UPDATE usuarios SET nombre = ?, telefono = ?, email = ?, password = ? WHERE id = ?"
            } else {
                "UPDATE usuarios SET nombre = ?, telefono = ?, email = ? WHERE id = ?"
            }

            val updateUsuario = connection.prepareStatement(updateSql)
            updateUsuario.setString(1, nombre)
            updateUsuario.setString(2, telefono)
            updateUsuario.setString(3, email)

            if (password != null && password.isNotEmpty()) {
                updateUsuario.setString(4, password)
                updateUsuario.setInt(5, repartidor.usuarioId)
            } else {
                updateUsuario.setInt(4, repartidor.usuarioId)
            }
            updateUsuario.executeUpdate()

            // Actualizar zona del repartidor
            val updateRepartidor = connection.prepareStatement(
                "UPDATE repartidores SET zona_asignada = ? WHERE id = ?"
            )
            updateRepartidor.setString(1, zonaAsignada)
            updateRepartidor.setInt(2, id)

            updateRepartidor.executeUpdate() > 0
        }
    }

    /**
     * Elimina un repartidor de la base de datos.
     * Nota: Esto elimina el registro de repartidor, pero no necesariamente el usuario asociado.
     *
     * @param id El ID del repartidor a eliminar.
     * @return true si la eliminación fue exitosa.
     */
    suspend fun eliminarRepartidor(id: Int): Boolean {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "DELETE FROM repartidores WHERE id = ?"
            )
            statement.setInt(1, id)
            statement.executeUpdate() > 0
        }
    }
}