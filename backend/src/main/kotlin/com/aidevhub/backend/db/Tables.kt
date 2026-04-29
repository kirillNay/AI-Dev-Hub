package com.aidevhub.backend.db

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant

// Projects Table (memory-first)
object Projects : UUIDTable("projects") {
    val name = varchar("name", 255).uniqueIndex()
    val litellmProjectKey = varchar("litellm_project_key", 500).uniqueIndex()
    val aggregationModel = varchar("aggregation_model", 100).default("qwen3:30b")
    val memoryBasePath = varchar("memory_base_path", 500)
    val createdAt = timestamp("created_at").clientDefault { Instant.now() }
    val updatedAt = timestamp("updated_at").clientDefault { Instant.now() }
}

// Project Configs Table (roles, skills, templates, prompts)
object ProjectConfigs : UUIDTable("project_configs") {
    val projectId = reference("project_id", Projects)
    val type = varchar("type", 50) // config_type enum
    val scope = varchar("scope", 50) // config_scope enum
    val name = varchar("name", 255)
    val content = text("content")
    val metadata = text("metadata").default("{}") // JSONB as text
    val createdAt = timestamp("created_at").clientDefault { Instant.now() }
    val updatedAt = timestamp("updated_at").clientDefault { Instant.now() }
}

// Agent Events Table (for memory aggregation)
object AgentEvents : Table("agent_events") {
    val id = long("id").autoIncrement()
    val projectId = reference("project_id", Projects)
    val userMessage = text("user_message").nullable()
    val assistantMessage = text("assistant_message").nullable()
    val model = varchar("model", 100).nullable()
    val metadata = text("metadata").default("{}") // JSONB as text
    val createdAt = timestamp("created_at").clientDefault { Instant.now() }
    val processedAt = timestamp("processed_at").nullable()

    override val primaryKey = PrimaryKey(id)
}

// Memory Aggregations Table (LLM results with dynamic structure)
object MemoryAggregations : UUIDTable("memory_aggregations") {
    val projectId = reference("project_id", Projects)
    val suggestedStructure = text("suggested_structure") // JSONB as text
    val appliedFiles = text("applied_files") // Array as text (comma-separated)
    val aggregationModel = varchar("aggregation_model", 100)
    val eventCount = integer("event_count")
    val createdAt = timestamp("created_at").clientDefault { Instant.now() }
}

// Config Type Enum
enum class ConfigType {
    SYSTEM_PROMPT,
    CUSTOM_INSTRUCTION,
    TOOL_DEFINITION,
    TEMPLATE,
    SKILL;

    fun toDbValue(): String = name.lowercase()

    companion object {
        fun fromDbValue(value: String): ConfigType =
            valueOf(value.uppercase())
    }
}

// Config Scope Enum
enum class ConfigScope {
    GLOBAL,
    ROLE,
    TEMPLATE;

    fun toDbValue(): String = name.lowercase()

    companion object {
        fun fromDbValue(value: String): ConfigScope =
            valueOf(value.uppercase())
    }
}
