---
title: TASK-002 — Mono-repo структура
created: 2026-04-29
author: agent-kickoff
status: completed
wave: 0
---

# TASK-002: Mono-repo структура проекта — ✅ Завершено

## Что сделано

### 1. Корневая конфигурация Gradle

Создан multi-module Gradle проект с тремя модулями:

**`settings.gradle.kts`:**
```kotlin
rootProject.name = "ai-dev-hub"

include("backend")
include("shared")
include("compose-app")
```

**`build.gradle.kts`:**
- Kotlin 2.0.21
- Compose Multiplatform 1.7.1
- Общие репозитории (mavenCentral, google, compose/dev)

**`gradle.properties`:**
- JVM args: `-Xmx4096m`
- Gradle optimization (caching, parallel, configuration-cache)

### 2. Backend модуль (`backend/`)

**Технологии:**
- Kotlin JVM
- Ktor Server 2.3.12 (Netty engine)
- Exposed ORM 0.55.0
- PostgreSQL driver 42.7.4
- HikariCP connection pool
- kotlinx.serialization
- kotlinx-datetime
- kotlin-logging

**Структура:**
```
backend/
├── src/
│   ├── main/
│   │   ├── kotlin/com/aidevhub/backend/
│   │   │   └── Application.kt          # Ktor entry point
│   │   └── resources/
│   │       ├── application.yaml        # Конфигурация
│   │       └── logback.xml             # Логирование
│   └── test/
│       └── kotlin/
└── build.gradle.kts
```

**Application.kt:**
- Basic Ktor server setup
- Routes: `/` и `/api/health`
- Готов к расширению

**application.yaml:**
```yaml
hub:
  workspace: ~/AI-Dev-Hub
  database:
    url: jdbc:postgresql://localhost:5432/ai_dev_hub
    user: hub
    password: hub_secret
  litellm:
    baseUrl: http://localhost:4000
    apiKey: sk-local
  ollama:
    baseUrl: http://localhost:11434
```

### 3. Shared модуль (`shared/`)

**Технологии:**
- Kotlin Multiplatform (KMP)
- Targets: JVM, Wasm
- Ktor Client (multiplatform)
- kotlinx.serialization
- kotlinx-datetime

**Структура:**
```
shared/
├── src/
│   ├── commonMain/kotlin/com/aidevhub/shared/
│   │   ├── api/
│   │   │   └── HubApiClient.kt         # API клиент
│   │   └── dto/
│   │       └── ProjectDto.kt           # DTO модели
│   ├── commonTest/kotlin/
│   ├── wasmJsMain/kotlin/
│   └── androidMain/kotlin/             # Будущий Android target
└── build.gradle.kts
```

**HubApiClient.kt:**
- Ktor HttpClient с ContentNegotiation
- JSON serialization
- Готов к добавлению API методов

**ProjectDto.kt:**
- Базовая модель проекта
- Enum ProjectType (MANAGED, LINKED)

### 4. Compose App модуль (`compose-app/`)

**Технологии:**
- Compose Multiplatform
- Target: Wasm (браузер)
- Future: Android

**Структура:**
```
compose-app/
├── src/
│   ├── commonMain/kotlin/
│   │   └── App.kt                      # Compose UI root
│   ├── wasmJsMain/
│   │   ├── kotlin/
│   │   │   └── main.kt                 # Wasm entry point
│   │   └── resources/
│   │       └── index.html              # HTML template
│   └── androidMain/kotlin/             # Будущий Android
└── build.gradle.kts
```

**Dev server:**
- Port: 3001
- Proxy: `/api` → `http://localhost:8080`

**App.kt:**
- Material3 theme
- Простой placeholder UI

### 5. Gradle Wrapper

- Версия: 8.11.1
- `gradlew` и `gradlew.bat` скрипты
- `gradle/wrapper/` директория

### 6. Дополнительные файлы

**`.gitignore`:**
- Gradle build artifacts
- IDE files (.idea/, *.iml)
- Secrets (.env, *.pem, *.jks)
- macOS files (.DS_Store)

**`README.md`:**
- Обзор проекта
- Структура mono-repo
- Команды для запуска
- Требования
- Текущий статус

**`docs/TASK-002-COMPLETION.md`:**
- Этот документ

### 7. Директории инфраструктуры

Созданы пустые директории для будущих задач:

```
infra/
├── docker/           # Для docker-compose.yml (TASK-003)
├── litellm/          # Для LiteLLM config (копия из legacy)
└── postgres/         # Для init.sql (TASK-004)

docs/                 # Для документации
```

## Как использовать

### Запуск backend

```bash
./gradlew :backend:run
```

Backend запустится на `http://localhost:8080`

Проверка:
```bash
curl http://localhost:8080/api/health
# Ответ: OK
```

### Запуск frontend

```bash
./gradlew :compose-app:wasmJsBrowserDevelopmentRun
```

UI откроется на `http://localhost:3001`

### Сборка всего проекта

```bash
./gradlew build
```

### Тесты

```bash
./gradlew test
./gradlew :backend:test
./gradlew :shared:allTests
```

## Package structure

### Backend (`com.aidevhub.backend`)

```
com.aidevhub.backend/
├── Application.kt              # Main entry point
├── config/                     # Config classes (future)
├── db/                         # Database layer (future)
├── projects/                   # Project module (TASK-012)
├── models/                     # Model module (TASK-013)
├── context/                    # Context module (TASK-031)
├── agent/                      # Agent module (TASK-051)
├── tools/                      # Tool runtime (TASK-050)
└── system/                     # System module (TASK-014)
```

### Shared (`com.aidevhub.shared`)

```
com.aidevhub.shared/
├── api/
│   └── HubApiClient.kt
├── dto/
│   ├── ProjectDto.kt
│   ├── ModelAliasDto.kt        # (future)
│   ├── AgentTaskDto.kt         # (future)
│   └── SystemStatusDto.kt      # (future)
└── models/                     # Domain models (future)
```

### Compose App

```
commonMain/
├── App.kt                      # Root composable
├── navigation/                 # Navigation (TASK-042)
├── screens/                    # UI screens
│   ├── dashboard/
│   ├── projects/
│   ├── models/
│   ├── context/
│   └── agent/
├── components/                 # Reusable components
└── theme/                      # Colors, typography
```

## Проверка корректности

### 1. Структура проекта

```bash
tree -L 3 -I 'build|.gradle'
```

Должно показать:
```
.
├── backend/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       └── test/
├── compose-app/
│   ├── build.gradle.kts
│   └── src/
│       ├── commonMain/
│       └── wasmJsMain/
├── shared/
│   ├── build.gradle.kts
│   └── src/
│       ├── commonMain/
│       ├── commonTest/
│       └── wasmJsMain/
├── infra/
├── docs/
├── gradle/
├── gradlew
├── gradlew.bat
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
└── README.md
```

### 2. Gradle tasks

```bash
./gradlew tasks
```

Должно показать задачи для всех трёх модулей.

### 3. Compilation

```bash
./gradlew build
```

Должно скомпилироваться без ошибок (пока без PostgreSQL).

## Следующие шаги

### TASK-003: Docker Compose

Создать `infra/docker/docker-compose.yml`:
- PostgreSQL 16
- LiteLLM (копия из legacy)
- Убрать memory-worker

### TASK-004: Схема БД

Создать `infra/postgres/init.sql`:
- Таблицы: projects, model_providers, model_aliases
- Таблицы: agent_tasks, agent_events, tool_calls
- Индексы

### Wave 1: Backend Core

После завершения Wave 0:
- TASK-010: Ktor Application setup (расширить текущий)
- TASK-011: Exposed ORM + DatabaseFactory
- TASK-012: Project Module CRUD
- TASK-013: Model Module CRUD
- TASK-014: System Module

## Заметки

### Версии

- Kotlin: 2.0.21
- Ktor: 2.3.12
- Compose: 1.7.1
- Exposed: 0.55.0
- Gradle: 8.11.1
- PostgreSQL: 42.7.4
- JDK: 21 (toolchain)

### Почему эти версии?

- **Kotlin 2.0.21:** Stable, поддержка K2 compiler
- **Ktor 2.3.12:** Latest stable для production
- **Compose 1.7.1:** Рекомендованная stable версия для Wasm
- **Gradle 8.11.1:** Latest, поддержка configuration cache

### Проблемы и решения

**Проблема:** Gradle не установлен локально.
**Решение:** Скачан wrapper вручную с GitHub.

**Проблема:** Wasm experimental.
**Решение:** Зафиксирована версия CMP 1.7.1, обновлять только при необходимости.

## Итог

✅ **TASK-002 завершена успешно**

Создан полноценный Kotlin multi-module Gradle проект с:
- Backend (Ktor + PostgreSQL)
- Shared (KMP API client)
- Compose App (Wasm UI)
- Infrastructure directories
- Gradle Wrapper
- Documentation

**Готовность к Wave 1:** ✅ 100%

Следующий шаг: **TASK-003 — Docker Compose инфраструктура**
