package com.aidevhub.backend.system

import com.aidevhub.backend.config.AppConfig
import com.aidevhub.backend.db.DatabaseFactory
import com.aidevhub.backend.db.Projects
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.selectAll

fun Route.systemRoutes(config: AppConfig) {

    // GET /api/health - Enhanced health check
    get("/api/health") {
        try {
            // Check database connectivity
            val dbStatus = checkDatabaseHealth()

            if (dbStatus.healthy) {
                call.respond(
                    HttpStatusCode.OK,
                    HealthCheckResponse(
                        status = "healthy",
                        version = "1.1.0",
                        database = dbStatus
                    )
                )
            } else {
                call.respond(
                    HttpStatusCode.ServiceUnavailable,
                    HealthCheckResponse(
                        status = "unhealthy",
                        version = "1.1.0",
                        database = dbStatus
                    )
                )
            }
        } catch (e: Exception) {
            call.respond(
                HttpStatusCode.ServiceUnavailable,
                mapOf(
                    "status" to "unhealthy",
                    "error" to e.message
                )
            )
        }
    }

    // GET /api/system/info - System information
    get("/api/system/info") {
        val dbStatus = try {
            checkDatabaseHealth()
        } catch (e: Exception) {
            DatabaseStatus(false, e.message)
        }

        val info = SystemInfo(
            version = "1.1.0",
            architecture = "memory-first",
            database = DatabaseInfo(
                status = dbStatus,
                url = maskDatabaseUrl(config.hub.database.url),
                maxPoolSize = config.hub.database.maxPoolSize
            ),
            litellm = LiteLLMInfo(
                baseUrl = config.hub.litellm.baseUrl,
                configured = config.hub.litellm.apiKey.isNotBlank()
            ),
            ollama = OllamaInfo(
                baseUrl = config.hub.ollama.baseUrl
            ),
            memory = MemoryInfo(
                runIntervalMs = config.hub.memory.runIntervalMs,
                minEventsThreshold = config.hub.memory.minEventsThreshold,
                maxAgeMinutes = config.hub.memory.maxAgeMinutes
            )
        )

        call.respond(info)
    }
}

private suspend fun checkDatabaseHealth(): DatabaseStatus {
    return try {
        DatabaseFactory.dbQuery {
            // Simple query to check connectivity
            Projects.selectAll().limit(1).count()
        }
        DatabaseStatus(healthy = true, message = "Connected")
    } catch (e: Exception) {
        DatabaseStatus(healthy = false, message = e.message)
    }
}

private fun maskDatabaseUrl(url: String): String {
    // Mask password in JDBC URL
    return url.replace(Regex("password=[^&;]+"), "password=***")
}

@Serializable
data class HealthCheckResponse(
    val status: String,
    val version: String,
    val database: DatabaseStatus
)

@Serializable
data class DatabaseStatus(
    val healthy: Boolean,
    val message: String? = null
)

@Serializable
data class SystemInfo(
    val version: String,
    val architecture: String,
    val database: DatabaseInfo,
    val litellm: LiteLLMInfo,
    val ollama: OllamaInfo,
    val memory: MemoryInfo
)

@Serializable
data class DatabaseInfo(
    val status: DatabaseStatus,
    val url: String,
    val maxPoolSize: Int
)

@Serializable
data class LiteLLMInfo(
    val baseUrl: String,
    val configured: Boolean
)

@Serializable
data class OllamaInfo(
    val baseUrl: String
)

@Serializable
data class MemoryInfo(
    val runIntervalMs: Long,
    val minEventsThreshold: Int,
    val maxAgeMinutes: Long
)
