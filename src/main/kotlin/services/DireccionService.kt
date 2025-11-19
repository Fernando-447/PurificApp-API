package services

import config.DatabaseFactory.dbQuery
import config.toList
import config.toMap
import models.Direccion
import models.DireccionRequest
import java.sql.Statement

class DireccionService {

    /**
     * Obtener direcciones de un usuario
     */
    suspend fun getDireccionesByUsuario(usuarioId: Int): List<Direccion> {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM direcciones WHERE usuario_id = ? ORDER BY es_principal DESC, id"
            )
            statement.setInt(1, usuarioId)

            val resultSet = statement.executeQuery()
            val direcciones = resultSet.toList()

            direcciones.map { data ->
                Direccion(
                    id = data["id"] as Int,
                    usuarioId = data["usuario_id"] as Int,
                    calleNumero = data["calle_numero"] as String,
                    colonia = data["colonia"] as String,
                    ciudad = data["ciudad"] as String,
                    codigoPostal = data["codigo_postal"] as String,
                    referencia = (data["referencia"] as? String) ?: "",
                    esPrincipal = data["es_principal"] as Boolean
                )
            }
        }
    }

    /**
     * Obtener dirección por ID
     */
    suspend fun getDireccionById(id: Int): Direccion? {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM direcciones WHERE id = ?"
            )
            statement.setInt(1, id)

            val resultSet = statement.executeQuery()

            if (resultSet.next()) {
                val data = resultSet.toMap()
                Direccion(
                    id = data["id"] as Int,
                    usuarioId = data["usuario_id"] as Int,
                    calleNumero = data["calle_numero"] as String,
                    colonia = data["colonia"] as String,
                    ciudad = data["ciudad"] as String,
                    codigoPostal = data["codigo_postal"] as String,
                    referencia = (data["referencia"] as? String) ?: "",
                    esPrincipal = data["es_principal"] as Boolean
                )
            } else null
        }
    }

    /**
     * Crear dirección
     */
    suspend fun createDireccion(request: DireccionRequest): Direccion? {
        val nuevoId = dbQuery { connection ->
            // Si es la primera dirección o se marca como principal, desmarcar las demás
            if (request.esPrincipal) {
                val updateStatement = connection.prepareStatement(
                    "UPDATE direcciones SET es_principal = FALSE WHERE usuario_id = ?"
                )
                updateStatement.setInt(1, request.usuarioId)
                updateStatement.executeUpdate()
            }

            val statement = connection.prepareStatement(
                """
            INSERT INTO direcciones (usuario_id, calle_numero, colonia, ciudad, codigo_postal, referencia, es_principal) 
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """,
                Statement.RETURN_GENERATED_KEYS
            )

            statement.setInt(1, request.usuarioId)
            statement.setString(2, request.calleNumero)
            statement.setString(3, request.colonia)
            statement.setString(4, request.ciudad)
            statement.setString(5, request.codigoPostal)
            statement.setString(6, request.referencia)
            statement.setBoolean(7, request.esPrincipal)

            statement.executeUpdate()

            val generatedKeys = statement.generatedKeys
            if (generatedKeys.next()) {
                generatedKeys.getInt(1)
            } else null
        }

        return if (nuevoId != null) {
            getDireccionById(nuevoId)
        } else null
    }

    /**
     * Actualizar dirección
     */
    suspend fun updateDireccion(id: Int, request: DireccionRequest): Boolean {
        return dbQuery { connection ->
            // Si se marca como principal, desmarcar las demás
            if (request.esPrincipal) {
                val updateStatement = connection.prepareStatement(
                    "UPDATE direcciones SET es_principal = FALSE WHERE usuario_id = ? AND id != ?"
                )
                updateStatement.setInt(1, request.usuarioId)
                updateStatement.setInt(2, id)
                updateStatement.executeUpdate()
            }

            val statement = connection.prepareStatement(
                """
                UPDATE direcciones 
                SET calle_numero = ?, colonia = ?, ciudad = ?, codigo_postal = ?, referencia = ?, es_principal = ?
                WHERE id = ?
                """
            )

            statement.setString(1, request.calleNumero)
            statement.setString(2, request.colonia)
            statement.setString(3, request.ciudad)
            statement.setString(4, request.codigoPostal)
            statement.setString(5, request.referencia)
            statement.setBoolean(6, request.esPrincipal)
            statement.setInt(7, id)

            statement.executeUpdate() > 0
        }
    }

    /**
     * Eliminar dirección
     */
    suspend fun deleteDireccion(id: Int): Boolean {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "DELETE FROM direcciones WHERE id = ?"
            )
            statement.setInt(1, id)

            statement.executeUpdate() > 0
        }
    }

    /**
     * Marcar como principal
     */
    suspend fun marcarComoPrincipal(id: Int, usuarioId: Int): Boolean {
        return dbQuery { connection ->
            // Desmarcar todas
            val updateAll = connection.prepareStatement(
                "UPDATE direcciones SET es_principal = FALSE WHERE usuario_id = ?"
            )
            updateAll.setInt(1, usuarioId)
            updateAll.executeUpdate()

            // Marcar la seleccionada
            val updateOne = connection.prepareStatement(
                "UPDATE direcciones SET es_principal = TRUE WHERE id = ?"
            )
            updateOne.setInt(1, id)

            updateOne.executeUpdate() > 0
        }
    }
}