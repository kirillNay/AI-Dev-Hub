package com.aidevhub.backend

import com.aidevhub.backend.config.loadConfig
import com.aidevhub.backend.configs.ConfigsRepository
import com.aidevhub.backend.configs.configsRoutes
import com.aidevhub.backend.db.DatabaseFactory
import com.aidevhub.backend.links.linksRoutes
import com.aidevhub.backend.projects.ProjectsRepository
import com.aidevhub.backend.projects.projectsRoutes
import com.aidevhub.backend.system.systemRoutes
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // Load configuration
    val config = loadConfig()

    // Initialize database
    DatabaseFactory.init(config.hub.database)

    // Configure plugins
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }

    // Configure routing
    configureRouting(config)
}

fun Application.configureRouting(config: com.aidevhub.backend.config.AppConfig) {
    val projectsRepository = ProjectsRepository()
    val configsRepository = ConfigsRepository()

    routing {
        get("/") {
            call.respondText("AI Dev Hub Backend v1.1.0 - Memory-First Architecture")
        }

        // System routes (health, info)
        systemRoutes(config)

        // Projects routes
        projectsRoutes(projectsRepository)

        // Configs routes
        configsRoutes(configsRepository)

        // Links routes
        linksRoutes(projectsRepository, config)
    }
}
