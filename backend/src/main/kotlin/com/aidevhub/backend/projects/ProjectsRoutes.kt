package com.aidevhub.backend.projects

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.util.UUID

fun Route.projectsRoutes(repository: ProjectsRepository) {
    route("/api/projects") {

        // GET /api/projects - List all projects
        get {
            val projects = repository.findAll()
            call.respond(projects)
        }

        // POST /api/projects - Create new project
        post {
            val request = call.receive<CreateProjectRequest>()

            // Validate
            if (request.name.isBlank()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Name cannot be blank"))
                return@post
            }

            // Check if project with this name already exists
            val existing = repository.findByName(request.name)
            if (existing != null) {
                call.respond(HttpStatusCode.Conflict, mapOf("error" to "Project with this name already exists"))
                return@post
            }

            val project = repository.create(request.name, request.memoryBasePath)
            call.respond(HttpStatusCode.Created, project)
        }

        // GET /api/projects/{id} - Get project by ID
        get("/{id}") {
            val id = try {
                UUID.fromString(call.parameters["id"])
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid UUID"))
                return@get
            }

            val project = repository.findById(id)
            if (project != null) {
                call.respond(project)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Project not found"))
            }
        }

        // PATCH /api/projects/{id} - Update project
        patch("/{id}") {
            val id = try {
                UUID.fromString(call.parameters["id"])
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid UUID"))
                return@patch
            }

            val request = call.receive<UpdateProjectRequest>()
            val updated = repository.update(
                id,
                request.name,
                request.memoryBasePath,
                request.aggregationModel
            )

            if (updated != null) {
                call.respond(updated)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Project not found"))
            }
        }

        // DELETE /api/projects/{id} - Delete project
        delete("/{id}") {
            val id = try {
                UUID.fromString(call.parameters["id"])
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid UUID"))
                return@delete
            }

            val deleted = repository.delete(id)
            if (deleted) {
                call.respond(HttpStatusCode.NoContent)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Project not found"))
            }
        }
    }
}

@Serializable
data class CreateProjectRequest(
    val name: String,
    val memoryBasePath: String
)

@Serializable
data class UpdateProjectRequest(
    val name: String? = null,
    val memoryBasePath: String? = null,
    val aggregationModel: String? = null
)
