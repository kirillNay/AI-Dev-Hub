# AI Dev Hub v1

Локальная AI-операционная система для управления проектами, их контекстом, агентами и моделями.

## Архитектура

- **Backend:** Kotlin + Ktor + PostgreSQL + Exposed ORM
- **Frontend:** Compose Multiplatform (Wasm для браузера, Android позже)
- **Shared:** KMP модуль с API клиентом и DTO
- **Infrastructure:** Docker Compose (PostgreSQL + Ollama + LiteLLM)

## Структура проекта

```
ai-dev-hub-v1/
├── backend/           # Kotlin/Ktor backend (JVM)
├── shared/            # KMP модуль (API client, DTO)
├── compose-app/       # Compose Multiplatform UI (Wasm + Android)
├── infra/             # Docker Compose, PostgreSQL, LiteLLM
├── docs/              # Документация
├── settings.gradle.kts
└── build.gradle.kts
```

## Быстрый старт

### Требования

- JDK 21+
- Docker Desktop
- PostgreSQL (через Docker)
- Ollama (для локальных моделей)

### Шаг 1: Запуск инфраструктуры

```bash
cd infra
docker compose up -d
```

Это запустит:
- PostgreSQL (порт 5432)
- LiteLLM (порт 4000)
- Ollama (порт 11434 — опционально, если не запущен локально)

### Шаг 2: Запуск backend

```bash
./gradlew :backend:run
```

Backend стартует на `http://localhost:8080`

### Шаг 3: Запуск frontend

```bash
./gradlew :compose-app:wasmJsBrowserDevelopmentRun
```

UI открывается на `http://localhost:3001`

## Команды разработки

### Backend

```bash
# Запуск backend
./gradlew :backend:run

# Тесты
./gradlew :backend:test

# Сборка
./gradlew :backend:build
```

### Frontend

```bash
# Dev-сервер (Wasm)
./gradlew :compose-app:wasmJsBrowserDevelopmentRun

# Production build
./gradlew :compose-app:wasmJsBrowserProductionWebpack
```

### Shared module

```bash
# Тесты (все таргеты)
./gradlew :shared:allTests
```

## Документация

- [Архитектура v1](../architecture/ai_dev_hub_architecture_v_1.md)
- [План реализации](../AI_Dev_Hub_Implementation_Plan.md)
- [Legacy аудит](../legacy_audit.md)

## Текущий статус

**Wave 0 — Kickoff:** ✅ Завершено
- TASK-001: Legacy код аудит ✅
- TASK-002: Mono-repo структура ✅
- TASK-003: Docker Compose (в процессе)
- TASK-004: Схема БД (в процессе)

**Wave 1 — Backend Core:** Планируется

## Контакты и поддержка

Проект находится в активной разработке. Версия: **1.0.0-alpha**
