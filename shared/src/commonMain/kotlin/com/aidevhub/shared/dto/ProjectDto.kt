package com.aidevhub.shared.dto

import kotlinx.serialization.Serializable

@Serializable
data class ProjectDto(
    val id: String,
    val name: String,
    val litellmProjectKey: String,
    val aggregationModel: String,
    val memoryBasePath: String,
    val createdAt: String,
    val updatedAt: String
)
