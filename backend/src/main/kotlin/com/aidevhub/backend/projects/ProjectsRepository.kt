package com.aidevhub.backend.projects

import com.aidevhub.backend.db.DatabaseFactory.dbQuery
import com.aidevhub.backend.db.Projects
import com.aidevhub.shared.dto.ProjectDto
import org.jetbrains.exposed.sql.*
import java.time.Instant
import java.util.UUID

class ProjectsRepository {

    suspend fun create(name: String, memoryBasePath: String): ProjectDto = dbQuery {
        val key = generateProjectKey(name)
        val now = Instant.now()

        val id = Projects.insert {
            it[Projects.name] = name
            it[litellmProjectKey] = key
            it[Projects.memoryBasePath] = memoryBasePath
            it[createdAt] = now
            it[updatedAt] = now
        }[Projects.id]

        ProjectDto(
            id = id.toString(),
            name = name,
            litellmProjectKey = key,
            aggregationModel = "qwen3:30b",
            memoryBasePath = memoryBasePath,
            createdAt = now.toString(),
            updatedAt = now.toString()
        )
    }

    suspend fun findAll(): List<ProjectDto> = dbQuery {
        Projects.selectAll()
            .orderBy(Projects.createdAt, SortOrder.DESC)
            .map { rowToDto(it) }
    }

    suspend fun findById(id: UUID): ProjectDto? = dbQuery {
        Projects.select { Projects.id eq id }
            .mapNotNull { rowToDto(it) }
            .singleOrNull()
    }

    suspend fun findByName(name: String): ProjectDto? = dbQuery {
        Projects.select { Projects.name eq name }
            .mapNotNull { rowToDto(it) }
            .singleOrNull()
    }

    suspend fun update(id: UUID, name: String?, memoryBasePath: String?, aggregationModel: String?): ProjectDto? = dbQuery {
        val exists = Projects.select { Projects.id eq id }.count() > 0
        if (!exists) return@dbQuery null

        Projects.update({ Projects.id eq id }) {
            name?.let { value -> it[Projects.name] = value }
            memoryBasePath?.let { value -> it[Projects.memoryBasePath] = value }
            aggregationModel?.let { value -> it[Projects.aggregationModel] = value }
            it[updatedAt] = Instant.now()
        }

        findById(id)
    }

    suspend fun delete(id: UUID): Boolean = dbQuery {
        Projects.deleteWhere { Projects.id eq id } > 0
    }

    private fun generateProjectKey(name: String): String {
        val token = UUID.randomUUID().toString().take(8)
        val safeName = name.lowercase().replace(Regex("[^a-z0-9-]"), "-")
        return "sk-proj-$safeName-$token"
    }

    private fun rowToDto(row: ResultRow) = ProjectDto(
        id = row[Projects.id].toString(),
        name = row[Projects.name],
        litellmProjectKey = row[Projects.litellmProjectKey],
        aggregationModel = row[Projects.aggregationModel],
        memoryBasePath = row[Projects.memoryBasePath],
        createdAt = row[Projects.createdAt].toString(),
        updatedAt = row[Projects.updatedAt].toString()
    )
}
