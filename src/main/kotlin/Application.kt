import config.DatabaseFactory
import routes.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.plugins.defaultheaders.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import kotlinx.serialization.json.Json
import org.slf4j.event.Level

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // Inicializar base de datos
    DatabaseFactory.init()

    // Configurar plugins
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
            encodeDefaults = true  // 👈 AGREGAR ESTA LÍNEA, Esta línea resolvió el problema
        })
    }

    install(CORS) {
        anyHost() // En producción, especifica hosts permitidos
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)
        allowHeader("ngrok-skip-browser-warning")
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Patch)
    }

    install(CallLogging) {
        level = Level.INFO
    }

    install(DefaultHeaders) {
        header("X-Engine", "Ktor")
    }

    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respond(
                HttpStatusCode.InternalServerError,
                mapOf("error" to (cause.message ?: "Error desconocido"))
            )
        }
    }

    // Configurar rutas
    routing {
        route("/api") {
            authRoutes()
            productoRoutes()
            pedidoRoutes()
            direccionRoutes()
            purificadoraRoutes()
            repartidorRoutes()
            estadisticasRoutes()

            // Ruta de prueba
            get("/health") {
                call.respond(mapOf("status" to "OK", "message" to "PurificApp API funcionando"))
            }
        }
    }
}