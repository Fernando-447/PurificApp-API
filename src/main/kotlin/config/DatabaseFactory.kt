package config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.ResultSet

object DatabaseFactory {
    private lateinit var dataSource: HikariDataSource

    fun init() {
        val config = HikariConfig().apply {
            jdbcUrl = System.getenv("DB_URL")
                ?: "jdbc:mysql://localhost:3306/purificapp_db?useSSL=false&serverTimezone=UTC"
            driverClassName = "com.mysql.cj.jdbc.Driver"
            username = System.getenv("DB_USER") ?: "root"
            password = System.getenv("DB_PASSWORD") ?: "" // Set DB_PASSWORD as an environment variable
            maximumPoolSize = 10
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }

        dataSource = HikariDataSource(config)

        println("Base de datos inicializada correctamente")
    }

    suspend fun <T> dbQuery(block: (Connection) -> T): T =
        withContext(Dispatchers.IO) {
            dataSource.connection.use { connection ->
                try {
                    val result = block(connection)
                    connection.commit()
                    result
                } catch (e: Exception) {
                    connection.rollback()
                    throw e
                }
            }
        }
}

// Extensiones útiles para ResultSet
fun ResultSet.toMap(): Map<String, Any?> {
    val metaData = this.metaData
    val columns = (1..metaData.columnCount).map { metaData.getColumnLabel(it) }
    return columns.associateWith { this.getObject(it) }
}

fun ResultSet.toList(): List<Map<String, Any?>> {
    val list = mutableListOf<Map<String, Any?>>()
    while (this.next()) {
        list.add(this.toMap())
    }
    return list
}