package com.aidevhub.backend.configs

import com.aidevhub.backend.db.ConfigScope
import com.aidevhub.backend.db.ConfigType
import com.aidevhub.backend.db.DatabaseFactory.dbQuery
import com.aidevhub.backend.db.ProjectConfigs
import com.aidevhub.shared.dto.ConfigDto
import org.jetbrains.exposed.sql.*
import java.time.Instant
import java.util.UUID

class ConfigsRepository {

    suspend fun create(
        projectId: UUID,
        type: ConfigType,
        scope: ConfigScope,
        name: String,
        content: String,
        metadata: String = "{}"
    ): ConfigDto = dbQuery {
        val now = Instant.now()

        val id = ProjectConfigs.insert {
            it[ProjectConfigs.projectId] = projectId
            it[ProjectConfigs.type] = type.toDbValue()
            it[ProjectConfigs.scope] = scope.toDbValue()
            it[ProjectConfigs.name] = name
            it[ProjectConfigs.content] = content
            it[ProjectConfigs.metadata] = metadata
            it[createdAt] = now
            it[updatedAt] = now
        }[ProjectConfigs.id]

        ConfigDto(
            id = id.toString(),
            projectId = projectId.toString(),
            type = com.aidevhub.shared.dto.ConfigType.valueOf(type.name),
            scope = com.aidevhub.shared.dto.ConfigScope.valueOf(scope.name),
            name = name,
            content = content,
            metadata = metadata,
            createdAt = now.toString(),
            updatedAt = now.toString()
        )
    }

    suspend fun findByProject(projectId: UUID): List<ConfigDto> = dbQuery {
        ProjectConfigs.select { ProjectConfigs.projectId eq projectId }
            .orderBy(ProjectConfigs.type, SortOrder.ASC)
            .orderBy(ProjectConfigs.name, SortOrder.ASC)
            .map { rowToDto(it) }
    }

    suspend fun findById(id: UUID): ConfigDto? = dbQuery {
        ProjectConfigs.select { ProjectConfigs.id eq id }
            .mapNotNull { rowToDto(it) }
            .singleOrNull()
    }

    suspend fun findByProjectAndType(projectId: UUID, type: ConfigType): List<ConfigDto> = dbQuery {
        ProjectConfigs.select {
            (ProjectConfigs.projectId eq projectId) and
            (ProjectConfigs.type eq type.toDbValue())
        }
            .orderBy(ProjectConfigs.name, SortOrder.ASC)
            .map { rowToDto(it) }
    }

    suspend fun update(
        id: UUID,
        name: String?,
        content: String?,
        metadata: String?
    ): ConfigDto? = dbQuery {
        val exists = ProjectConfigs.select { ProjectConfigs.id eq id }.count() > 0
        if (!exists) return@dbQuery null

        ProjectConfigs.update({ ProjectConfigs.id eq id }) {
            name?.let { value -> it[ProjectConfigs.name] = value }
            content?.let { value -> it[ProjectConfigs.content] = value }
            metadata?.let { value -> it[ProjectConfigs.metadata] = value }
            it[updatedAt] = Instant.now()
        }

        findById(id)
    }

    suspend fun delete(id: UUID): Boolean = dbQuery {
        ProjectConfigs.deleteWhere { ProjectConfigs.id eq id } > 0
    }

    private fun rowToDto(row: ResultRow) = ConfigDto(
        id = row[ProjectConfigs.id].toString(),
        projectId = row[ProjectConfigs.projectId].toString(),
        type = com.aidevhub.shared.dto.ConfigType.valueOf(
            ConfigType.fromDbValue(row[ProjectConfigs.type]).name
        ),
        scope = com.aidevhub.shared.dto.ConfigScope.valueOf(
            ConfigScope.fromDbValue(row[ProjectConfigs.scope]).name
        ),
        name = row[ProjectConfigs.name],
        content = row[ProjectConfigs.content],
        metadata = row[ProjectConfigs.metadata],
        createdAt = row[ProjectConfigs.createdAt].toString(),
        updatedAt = row[ProjectConfigs.updatedAt].toString()
    )
}
