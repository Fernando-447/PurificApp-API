package services

import config.DatabaseFactory.dbQuery
import config.toMap
import models.*
import java.sql.Statement

class AuthService {

    /**
     * Login de usuario
     */
    suspend fun login(email: String, password: String): LoginResponse {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM usuarios WHERE email = ? AND password = ?"
            )
            statement.setString(1, email)
            statement.setString(2, password)

            val resultSet = statement.executeQuery()

            if (resultSet.next()) {
                val data = resultSet.toMap()
                val usuario = Usuario(
                    id = data["id"] as Int,
                    nombre = data["nombre"] as String,
                    email = data["email"] as String,
                    telefono = data["telefono"] as String,
                    tipoUsuario = data["tipo_usuario"] as String,
                    fechaRegistro = data["fecha_registro"].toString()
                )

                LoginResponse(
                    success = true,
                    message = "Login exitoso",
                    usuario = usuario
                )
            } else {
                LoginResponse(
                    success = false,
                    message = "Credenciales incorrectas"
                )
            }
        }
    }

    /**
     * Registro de nuevo usuario
     */
    suspend fun register(request: RegisterRequest): LoginResponse {
        return dbQuery { connection ->
            // Verificar si el email ya existe
            val checkStatement = connection.prepareStatement(
                "SELECT id FROM usuarios WHERE email = ?"
            )
            checkStatement.setString(1, request.email)
            val checkResult = checkStatement.executeQuery()

            if (checkResult.next()) {
                return@dbQuery LoginResponse(
                    success = false,
                    message = "El email ya está registrado"
                )
            }

            // Insertar nuevo usuario
            val statement = connection.prepareStatement(
                """
                INSERT INTO usuarios (nombre, email, telefono, password, tipo_usuario) 
                VALUES (?, ?, ?, ?, ?)
                """,
                Statement.RETURN_GENERATED_KEYS
            )

            statement.setString(1, request.nombre)
            statement.setString(2, request.email)
            statement.setString(3, request.telefono)
            statement.setString(4, request.password)
            statement.setString(5, request.tipoUsuario)

            statement.executeUpdate()

            val generatedKeys = statement.generatedKeys
            if (generatedKeys.next()) {
                val nuevoId = generatedKeys.getInt(1)

                val usuario = Usuario(
                    id = nuevoId,
                    nombre = request.nombre,
                    email = request.email,
                    telefono = request.telefono,
                    tipoUsuario = request.tipoUsuario,
                    fechaRegistro = ""
                )

                LoginResponse(
                    success = true,
                    message = "Registro exitoso",
                    usuario = usuario
                )
            } else {
                LoginResponse(
                    success = false,
                    message = "Error al registrar usuario"
                )
            }
        }
    }

    /**
     * Obtener usuario por ID
     */
    suspend fun getUsuarioById(id: Int): Usuario? {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM usuarios WHERE id = ?"
            )
            statement.setInt(1, id)

            val resultSet = statement.executeQuery()

            if (resultSet.next()) {
                val data = resultSet.toMap()
                Usuario(
                    id = data["id"] as Int,
                    nombre = data["nombre"] as String,
                    email = data["email"] as String,
                    telefono = data["telefono"] as String,
                    tipoUsuario = data["tipo_usuario"] as String,
                    fechaRegistro = data["fecha_registro"].toString()
                )
            } else null
        }
    }

    /**
     * ⭐ NUEVO: Obtener usuario por email
     */
    suspend fun getUsuarioByEmail(email: String): Usuario? {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "SELECT * FROM usuarios WHERE email = ?"
            )
            statement.setString(1, email)

            val resultSet = statement.executeQuery()

            if (resultSet.next()) {
                val data = resultSet.toMap()
                Usuario(
                    id = data["id"] as Int,
                    nombre = data["nombre"] as String,
                    email = data["email"] as String,
                    telefono = data["telefono"] as String,
                    tipoUsuario = data["tipo_usuario"] as String,
                    fechaRegistro = data["fecha_registro"].toString()
                )
            } else null
        }
    }

    /**
     * Actualizar usuario
     */
    suspend fun updateUsuario(id: Int, nombre: String, telefono: String): Boolean {
        return dbQuery { connection ->
            val statement = connection.prepareStatement(
                "UPDATE usuarios SET nombre = ?, telefono = ? WHERE id = ?"
            )
            statement.setString(1, nombre)
            statement.setString(2, telefono)
            statement.setInt(3, id)

            statement.executeUpdate() > 0
        }
    }

    /**
     * Cambiar contraseña
     */
    suspend fun cambiarPassword(id: Int, passwordActual: String, passwordNuevo: String): Boolean {
        return dbQuery { connection ->
            // Verificar que la contraseña actual sea correcta
            val checkStatement = connection.prepareStatement(
                "SELECT id FROM usuarios WHERE id = ? AND password = ?"
            )
            checkStatement.setInt(1, id)
            checkStatement.setString(2, passwordActual)

            val checkResult = checkStatement.executeQuery()

            if (!checkResult.next()) {
                // Contraseña actual incorrecta
                return@dbQuery false
            }

            // Actualizar con la nueva contraseña
            val updateStatement = connection.prepareStatement(
                "UPDATE usuarios SET password = ? WHERE id = ?"
            )
            updateStatement.setString(1, passwordNuevo)
            updateStatement.setInt(2, id)

            updateStatement.executeUpdate() > 0
        }
    }
}