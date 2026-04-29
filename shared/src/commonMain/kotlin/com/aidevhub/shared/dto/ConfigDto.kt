package com.aidevhub.shared.dto

import kotlinx.serialization.Serializable

@Serializable
data class ConfigDto(
    val id: String,
    val projectId: String,
    val type: ConfigType,
    val scope: ConfigScope,
    val name: String,
    val content: String,
    val metadata: String = "{}",
    val createdAt: String,
    val updatedAt: String
)

@Serializable
enum class ConfigType {
    SYSTEM_PROMPT,
    CUSTOM_INSTRUCTION,
    TOOL_DEFINITION,
    TEMPLATE,
    SKILL
}

@Serializable
enum class ConfigScope {
    GLOBAL,
    ROLE,
    TEMPLATE
}
