# Ktor Backend для тестування HiLoad

Цей бекенд реалізований на Ktor 3.0 з використанням двигуна CIO (Coroutine-based I/O) і оптимізований для асинхронної обробки запитів.

## Стек
- Java 23
- Kotlin 2.2 (у збірці 2.1.0)
- Ktor 3.0+ (CIO Engine)
- Exposed (PostgreSQL)
- RabbitMQ Java Client (асинхронний через Dispatchers.IO)
- Java NIO (File I/O через Dispatchers.IO)

## Ендпоїнти
- `GET /execute`: Основний тестовий ендпоїнт.
    - Робить асинхронний запит до Mock API (затримка 2с).
    - Пише лог у PostgreSQL через Exposed.
    - Відправляє повідомлення в RabbitMQ (`test_queue`).
    - Пише поточну дату в `logs/app.log`.

## Встановлення та запуск

1. Переконайтеся, що основний проект налаштований (файл `.env` у корені).
2. Запустіть контейнер:
   ```bash
   docker-compose up -d --build ktor-app
   ```

## Ліміти ресурсів
У `docker-compose.yml` встановлені наступні ліміти:
- CPU: 2.0
- RAM: 512MB
- JVM heap: -Xmx384m
