package services

import config.DatabaseFactory.dbQuery
import config.toList
import config.toMap
import models.Purificadora
import java.math.BigDecimal

class PurificadoraService {

    /**
     * Obtener todas las purificadoras activas
     */
    suspend fun getPurificadorasActivas(): List<Purificadora> {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                SELECT * FROM purificadoras 
                WHERE activo = TRUE 
                ORDER BY calificacion DESC, nombre
                """
            )

            val resultSet = statement.executeQuery()
            val purificadoras = resultSet.toList()

            purificadoras.map { data ->
                Purificadora(
                    id = data["id"] as Int,
                    nombre = data["nombre"] as String,
                    descripcion = (data["descripcion"] as? String) ?: "",
                    direccion = data["direccion"] as String,
                    telefono = data["telefono"] as String,
                    email = data["email"] as String,
                    horarioAtencion = (data["horario_atencion"] as? String) ?: "",
                    zonaCobertura = (data["zona_cobertura"] as? String) ?: "",
                    proveedorPrincipalId = data["proveedor_principal_id"] as Int,
                    activo = data["activo"] as Boolean,
                    calificacion = (data["calificacion"] as? BigDecimal)?.toDouble() ?: 0.0,
                    totalPedidos = data["total_pedidos"] as Int,
                    fechaRegistro = data["fecha_registro"].toString()
                )
            }
        }
    }

    /**
     * Obtener purificadora por ID
     */
    suspend fun getPurificadoraById(id: Int): Purificadora? {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM purificadoras WHERE id = ?"
            )
            statement.setInt(1, id)

            val resultSet = statement.executeQuery()

            if (resultSet.next()) {
                val data = resultSet.toMap()
                Purificadora(
                    id = data["id"] as Int,
                    nombre = data["nombre"] as String,
                    descripcion = (data["descripcion"] as? String) ?: "",
                    direccion = data["direccion"] as String,
                    telefono = data["telefono"] as String,
                    email = data["email"] as String,
                    horarioAtencion = (data["horario_atencion"] as? String) ?: "",
                    zonaCobertura = (data["zona_cobertura"] as? String) ?: "",
                    proveedorPrincipalId = data["proveedor_principal_id"] as Int,
                    activo = data["activo"] as Boolean,
                    calificacion = (data["calificacion"] as? BigDecimal)?.toDouble() ?: 0.0,
                    totalPedidos = data["total_pedidos"] as Int,
                    fechaRegistro = data["fecha_registro"].toString()
                )
            } else null
        }
    }

    /**
     * Obtener purificadora de un proveedor
     */
    suspend fun getPurificadoraByProveedor(proveedorId: Int): Purificadora? {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM purificadoras WHERE proveedor_principal_id = ?"
            )
            statement.setInt(1, proveedorId)

            val resultSet = statement.executeQuery()

            if (resultSet.next()) {
                val data = resultSet.toMap()
                Purificadora(
                    id = data["id"] as Int,
                    nombre = data["nombre"] as String,
                    descripcion = (data["descripcion"] as? String) ?: "",
                    direccion = data["direccion"] as String,
                    telefono = data["telefono"] as String,
                    email = data["email"] as String,
                    horarioAtencion = (data["horario_atencion"] as? String) ?: "",
                    zonaCobertura = (data["zona_cobertura"] as? String) ?: "",
                    proveedorPrincipalId = data["proveedor_principal_id"] as Int,
                    activo = data["activo"] as Boolean,
                    calificacion = (data["calificacion"] as? BigDecimal)?.toDouble() ?: 0.0,
                    totalPedidos = data["total_pedidos"] as Int,
                    fechaRegistro = data["fecha_registro"].toString()
                )
            } else null
        }
    }
}