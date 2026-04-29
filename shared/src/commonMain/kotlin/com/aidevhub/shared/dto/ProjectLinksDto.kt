package com.aidevhub.shared.dto

import kotlinx.serialization.Serializable

@Serializable
data class ProjectLinksDto(
    val litellmEndpoint: String,
    val litellmApiKey: String,
    val openWebUIUrl: String
)
