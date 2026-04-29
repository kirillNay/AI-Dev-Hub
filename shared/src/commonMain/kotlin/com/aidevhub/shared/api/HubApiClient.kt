package com.aidevhub.shared.api

import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

/**
 * Multiplatform API client for AI Dev Hub backend.
 * Works on Wasm (browser) and Android.
 */
class HubApiClient(
    private val baseUrl: String = "http://localhost:8080"
) {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
    }

    // TODO: Add API methods (getProjects, createProject, etc.)
}
