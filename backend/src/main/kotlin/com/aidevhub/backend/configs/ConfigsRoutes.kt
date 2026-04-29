package com.aidevhub.backend.configs

import com.aidevhub.backend.db.ConfigScope
import com.aidevhub.backend.db.ConfigType
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.util.UUID

fun Route.configsRoutes(repository: ConfigsRepository) {
    route("/api/projects/{projectId}/configs") {

        // GET /api/projects/{projectId}/configs - List all configs for project
        get {
            val projectId = try {
                UUID.fromString(call.parameters["projectId"])
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid project UUID"))
                return@get
            }

            val configs = repository.findByProject(projectId)
            call.respond(configs)
        }

        // POST /api/projects/{projectId}/configs - Create new config
        post {
            val projectId = try {
                UUID.fromString(call.parameters["projectId"])
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid project UUID"))
                return@post
            }

            val request = call.receive<CreateConfigRequest>()

            // Validate
            if (request.name.isBlank()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Name cannot be blank"))
                return@post
            }

            if (request.content.isBlank()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Content cannot be blank"))
                return@post
            }

            // Convert enum
            val type = try {
                ConfigType.valueOf(request.type.name)
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid config type"))
                return@post
            }

            val scope = try {
                ConfigScope.valueOf(request.scope.name)
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid config scope"))
                return@post
            }

            val config = repository.create(
                projectId,
                type,
                scope,
                request.name,
                request.content,
                request.metadata ?: "{}"
            )

            call.respond(HttpStatusCode.Created, config)
        }

        // GET /api/projects/{projectId}/configs/{id} - Get config by ID
        get("/{id}") {
            val id = try {
                UUID.fromString(call.parameters["id"])
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid config UUID"))
                return@get
            }

            val config = repository.findById(id)
            if (config != null) {
                call.respond(config)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Config not found"))
            }
        }

        // PATCH /api/projects/{projectId}/configs/{id} - Update config
        patch("/{id}") {
            val id = try {
                UUID.fromString(call.parameters["id"])
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid config UUID"))
                return@patch
            }

            val request = call.receive<UpdateConfigRequest>()
            val updated = repository.update(
                id,
                request.name,
                request.content,
                request.metadata
            )

            if (updated != null) {
                call.respond(updated)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Config not found"))
            }
        }

        // DELETE /api/projects/{projectId}/configs/{id} - Delete config
        delete("/{id}") {
            val id = try {
                UUID.fromString(call.parameters["id"])
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid config UUID"))
                return@delete
            }

            val deleted = repository.delete(id)
            if (deleted) {
                call.respond(HttpStatusCode.NoContent)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Config not found"))
            }
        }
    }
}

@Serializable
data class CreateConfigRequest(
    val type: com.aidevhub.shared.dto.ConfigType,
    val scope: com.aidevhub.shared.dto.ConfigScope,
    val name: String,
    val content: String,
    val metadata: String? = null
)

@Serializable
data class UpdateConfigRequest(
    val name: String? = null,
    val content: String? = null,
    val metadata: String? = null
)
