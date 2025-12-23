# Spring Boot 3 Backend з Virtual Threads для тестування HiLoad

Цей бекенд реалізований на Kotlin 2.2 та Spring Boot 3.4, оптимізований для обробки великої кількості паралельних з'єднань з використанням віртуальних потоків (Project Loom).

## Стек
- Java 23
- Kotlin 2.2
- Spring Boot 3.4+
- Spring Data JPA (PostgreSQL)
- Spring RabbitMQ
- Віртуальні потоки (Virtual Threads)

## Ендпоїнти
- `GET /execute`: Основний тестовий ендпоїнт.
    - Робить запит до Mock API (затримка 2с) через `RestClient`.
    - Пише лог у PostgreSQL через `Spring Data JPA`.
    - Відправляє повідомлення в RabbitMQ (`test_queue`) через `RabbitTemplate`.
    - Пише поточну дату та час у `logs/app.log` через `java.nio.file.Files`.

## Конфігурація
- **Віртуальні потоки**: Увімкнені через `spring.threads.virtual.enabled=true`.
- **JVM**: Обмеження купи `-Xmx384m`.
- **Docker Compose**: Ліміти 2 CPU та 512MB RAM.

## Встановлення та запуск
1. Переконайтеся, що основний проект налаштований (файл `.env` у корені).
2. Запустіть контейнер:
   ```bash
   docker-compose up -d --build spring-app
   ```
3. Перевірте ендпоїнт:
   ```bash
   curl http://localhost:8003/execute
   ```
