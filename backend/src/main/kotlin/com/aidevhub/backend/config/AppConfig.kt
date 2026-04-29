package com.aidevhub.backend.config

import com.typesafe.config.ConfigFactory
import io.ktor.server.config.*

data class AppConfig(
    val hub: HubConfig
)

data class HubConfig(
    val database: DatabaseConfig,
    val litellm: LiteLLMConfig,
    val ollama: OllamaConfig,
    val memory: MemoryConfig
)

data class DatabaseConfig(
    val url: String,
    val driver: String,
    val user: String,
    val password: String,
    val maxPoolSize: Int = 10
)

data class LiteLLMConfig(
    val baseUrl: String,
    val apiKey: String
)

data class OllamaConfig(
    val baseUrl: String
)

data class MemoryConfig(
    val runIntervalMs: Long = 60000,  // 1 minute
    val minEventsThreshold: Int = 3,
    val maxAgeMinutes: Long = 10,
    val maxTranscriptChars: Int = 24000
)

fun loadConfig(): AppConfig {
    val config = HoconApplicationConfig(ConfigFactory.load())

    return AppConfig(
        hub = HubConfig(
            database = DatabaseConfig(
                url = config.property("hub.database.url").getString(),
                driver = config.property("hub.database.driver").getString(),
                user = config.property("hub.database.user").getString(),
                password = config.property("hub.database.password").getString(),
                maxPoolSize = config.propertyOrNull("hub.database.maxPoolSize")?.getString()?.toInt() ?: 10
            ),
            litellm = LiteLLMConfig(
                baseUrl = config.property("hub.litellm.baseUrl").getString(),
                apiKey = config.property("hub.litellm.apiKey").getString()
            ),
            ollama = OllamaConfig(
                baseUrl = config.property("hub.ollama.baseUrl").getString()
            ),
            memory = MemoryConfig(
                runIntervalMs = config.propertyOrNull("hub.memory.runIntervalMs")?.getString()?.toLong() ?: 60000,
                minEventsThreshold = config.propertyOrNull("hub.memory.minEventsThreshold")?.getString()?.toInt() ?: 3,
                maxAgeMinutes = config.propertyOrNull("hub.memory.maxAgeMinutes")?.getString()?.toLong() ?: 10,
                maxTranscriptChars = config.propertyOrNull("hub.memory.maxTranscriptChars")?.getString()?.toInt() ?: 24000
            )
        )
    )
}
