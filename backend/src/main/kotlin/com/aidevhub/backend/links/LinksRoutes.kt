package com.aidevhub.backend.links

import com.aidevhub.backend.config.AppConfig
import com.aidevhub.backend.projects.ProjectsRepository
import com.aidevhub.shared.dto.ProjectLinksDto
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.UUID

fun Route.linksRoutes(
    projectsRepository: ProjectsRepository,
    config: AppConfig
) {
    route("/api/projects/{projectId}/links") {

        // GET /api/projects/{projectId}/links - Get project links
        get {
            val projectId = try {
                UUID.fromString(call.parameters["projectId"])
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid project UUID"))
                return@get
            }

            val project = projectsRepository.findById(projectId)
            if (project == null) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Project not found"))
                return@get
            }

            // Generate links
            val litellmBaseUrl = config.hub.litellm.baseUrl
            val openWebUIBaseUrl = "http://localhost:3000" // TODO: Make configurable

            val links = ProjectLinksDto(
                litellmEndpoint = "$litellmBaseUrl/v1/chat/completions",
                litellmApiKey = project.litellmProjectKey,
                openWebUIUrl = "$openWebUIBaseUrl/workspace/${project.name}"
            )

            call.respond(links)
        }
    }
}
