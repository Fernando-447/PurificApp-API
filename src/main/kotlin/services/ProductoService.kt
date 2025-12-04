package services

import config.DatabaseFactory.dbQuery
import config.toList
import config.toMap
import models.Producto
import models.ProductoRequest
import java.math.BigDecimal
import java.sql.Statement

class ProductoService {

    suspend fun getProductosPorPurificadora(purificadoraId: Int): List<Producto> {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                SELECT * FROM productos 
                WHERE purificadora_id = ? AND activo = TRUE
                ORDER BY id
                """
            )
            statement.setInt(1, purificadoraId)

            val resultSet = statement.executeQuery()
            val productos = resultSet.toList()

            productos.map { data ->
                Producto(
                    id = data["id"] as Int,
                    purificadoraId = data["purificadora_id"] as Int,
                    nombre = data["nombre"] as String,
                    descripcion = (data["descripcion"] as? String) ?: "",
                    precio = (data["precio"] as BigDecimal).toDouble(),
                    stock = data["stock"] as Int,
                    activo = data["activo"] as Boolean,
                    fechaCreacion = data["fecha_creacion"].toString()
                )
            }
        }
    }

    suspend fun getTodosLosProductos(purificadoraId: Int): List<Producto> {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM productos WHERE purificadora_id = ? ORDER BY id"
            )
            statement.setInt(1, purificadoraId)

            val resultSet = statement.executeQuery()
            val productos = resultSet.toList()

            productos.map { data ->
                Producto(
                    id = data["id"] as Int,
                    purificadoraId = data["purificadora_id"] as Int,
                    nombre = data["nombre"] as String,
                    descripcion = (data["descripcion"] as? String) ?: "",
                    precio = (data["precio"] as BigDecimal).toDouble(),
                    stock = data["stock"] as Int,
                    activo = data["activo"] as Boolean,
                    fechaCreacion = data["fecha_creacion"].toString()
                )
            }
        }
    }

    suspend fun getProductoById(id: Int): Producto? {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM productos WHERE id = ?"
            )
            statement.setInt(1, id)

            val resultSet = statement.executeQuery()

            if (resultSet.next()) {
                val data = resultSet.toMap()
                Producto(
                    id = data["id"] as Int,
                    purificadoraId = data["purificadora_id"] as Int,
                    nombre = data["nombre"] as String,
                    descripcion = (data["descripcion"] as? String) ?: "",
                    precio = (data["precio"] as BigDecimal).toDouble(),
                    stock = data["stock"] as Int,
                    activo = data["activo"] as Boolean,
                    fechaCreacion = data["fecha_creacion"].toString()
                )
            } else null
        }
    }

    suspend fun createProducto(request: ProductoRequest): Producto? {
        val nuevoId = dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                INSERT INTO productos (purificadora_id, nombre, descripcion, precio, stock, activo) 
                VALUES (?, ?, ?, ?, ?, TRUE)
                """,
                Statement.RETURN_GENERATED_KEYS
            )

            statement.setInt(1, request.purificadoraId)
            statement.setString(2, request.nombre)
            statement.setString(3, request.descripcion)
            statement.setDouble(4, request.precio)
            statement.setInt(5, request.stock)

            statement.executeUpdate()

            val generatedKeys = statement.generatedKeys
            if (generatedKeys.next()) {
                generatedKeys.getInt(1)
            } else null
        }

        return if (nuevoId != null) {
            getProductoById(nuevoId)
        } else null
    }

    suspend fun updateProducto(id: Int, request: ProductoRequest): Boolean {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                UPDATE productos 
                SET nombre = ?, descripcion = ?, precio = ?, stock = ?
                WHERE id = ?
                """
            )

            statement.setString(1, request.nombre)
            statement.setString(2, request.descripcion)
            statement.setDouble(3, request.precio)
            statement.setInt(4, request.stock)
            statement.setInt(5, id)

            statement.executeUpdate() > 0
        }
    }

    suspend fun deleteProducto(id: Int): Boolean {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "DELETE FROM productos WHERE id = ?"
            )
            statement.setInt(1, id)

            statement.executeUpdate() > 0
        }
    }

    suspend fun cambiarEstado(id: Int, activo: Boolean): Boolean {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "UPDATE productos SET activo = ? WHERE id = ?"
            )
            statement.setBoolean(1, activo)
            statement.setInt(2, id)

            statement.executeUpdate() > 0
        }
    }

    suspend fun reducirStock(productoId: Int, cantidad: Int): Boolean {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                UPDATE productos 
                SET stock = stock - ? 
                WHERE id = ? AND stock >= ?
                """
            )
            statement.setInt(1, cantidad)
            statement.setInt(2, productoId)
            statement.setInt(3, cantidad)

            statement.executeUpdate() > 0
        }
    }

    /**
     * Aumenta el stock de un producto (para restaurar en cancelaciones)
     */
    suspend fun aumentarStock(productoId: Int, cantidad: Int): Boolean {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                """
                UPDATE productos 
                SET stock = stock + ? 
                WHERE id = ?
                """
            )
            statement.setInt(1, cantidad)
            statement.setInt(2, productoId)

            statement.executeUpdate() > 0
        }
    }
}