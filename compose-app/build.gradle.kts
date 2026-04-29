plugins {
    kotlin("multiplatform")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    wasmJs {
        browser {
            commonWebpackConfig {
                devServer = (devServer ?: org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpackConfig.DevServer()).apply {
                    port = 3001
                    proxy = mutableMapOf(
                        "/api" to "http://localhost:8080"
                    )
                }
            }
        }
        binaries.executable()
    }

    // Android target будет добавлен позже
    // androidTarget()

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.components.resources)

                // Shared module
                implementation(project(":shared"))
            }
        }

        val wasmJsMain by getting {
            dependencies {
                // Wasm-specific dependencies
            }
        }
    }
}

compose {
    experimental {
        web.application {}
    }
}
