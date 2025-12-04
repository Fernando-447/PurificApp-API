package services

import config.DatabaseFactory.dbQuery
import config.toMap
import models.*
import java.sql.Statement

class AuthService {

    /**
     * Autentica a un usuario verificando sus credenciales (email y password).
     *
     * @param email El correo electrónico del usuario.
     * @param password La contraseña del usuario.
     * @return Un objeto [LoginResponse] indicando el éxito o fallo y los datos del usuario si aplica.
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
     * Registra un nuevo usuario en el sistema.
     * Si el tipo de usuario es "repartidor", también crea el registro correspondiente en la tabla de repartidores.
     *
     * @param request Objeto [RegisterRequest] con los datos del nuevo usuario.
     * @return Un objeto [LoginResponse] indicando el resultado del registro.
     */
    suspend fun register(request: RegisterRequest): LoginResponse {
        return dbQuery { connection ->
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

                // Si es repartidor, crear en tabla repartidores
                if (request.tipoUsuario == "repartidor") {
                    val purificadoraId = 1  // Por defecto
                    
                    val repartidorStatement = connection.prepareStatement(
                        """
                        INSERT INTO repartidores (usuario_id, purificadora_id, zona_asignada, disponible, pedidos_completados)
                        VALUES (?, ?, '', TRUE, 0)
                        """
                    )
                    repartidorStatement.setInt(1, nuevoId)
                    repartidorStatement.setInt(2, purificadoraId)
                    repartidorStatement.executeUpdate()
                }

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
     * Obtiene un usuario por su ID.
     *
     * @param id El ID del usuario.
     * @return El objeto [Usuario] si existe, null en caso contrario.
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
     * Busca un usuario por su correo electrónico.
     *
     * @param email El correo electrónico a buscar.
     * @return El objeto [Usuario] si existe, null en caso contrario.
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
     * Actualiza los datos básicos de un usuario.
     *
     * @param id El ID del usuario a actualizar.
     * @param nombre El nuevo nombre.
     * @param telefono El nuevo teléfono.
     * @return true si la actualización fue exitosa.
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
     * Cambia la contraseña de un usuario verificando primero la contraseña actual.
     *
     * @param id El ID del usuario.
     * @param passwordActual La contraseña actual para validación.
     * @param passwordNuevo La nueva contraseña a establecer.
     * @return true si el cambio fue exitoso, false si la contraseña actual es incorrecta.
     */
    suspend fun cambiarPassword(id: Int, passwordActual: String, passwordNuevo: String): Boolean {
        return dbQuery { connection ->
            val checkStatement = connection.prepareStatement(
                "SELECT id FROM usuarios WHERE id = ? AND password = ?"
            )
            checkStatement.setInt(1, id)
            checkStatement.setString(2, passwordActual)

            val checkResult = checkStatement.executeQuery()

            if (!checkResult.next()) {
                return@dbQuery false
            }

            val updateStatement = connection.prepareStatement(
                "UPDATE usuarios SET password = ? WHERE id = ?"
            )
            updateStatement.setString(1, passwordNuevo)
            updateStatement.setInt(2, id)

            updateStatement.executeUpdate() > 0
        }
    }
}