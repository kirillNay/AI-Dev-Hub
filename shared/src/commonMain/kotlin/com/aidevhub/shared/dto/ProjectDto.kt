package com.aidevhub.shared.dto

import kotlinx.serialization.Serializable

@Serializable
data class ProjectDto(
    val id: String,
    val name: String,
    val type: ProjectType,
    val rootPath: String,
    val contextPath: String,
    val vcs: String? = null,
    val defaultModelAliasId: String? = null,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
enum class ProjectType {
    MANAGED,
    LINKED
}
