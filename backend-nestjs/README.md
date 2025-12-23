# NestJS Backend для тестування HiLoad

Цей бекенд реалізований на NestJS 11 і оптимізований для асинхронної роботи.

## Стек
- Node.js 24 (LTS)
- NestJS 11
- TypeORM (PostgreSQL)
- @nestjs/microservices (RabbitMQ)
- Swagger

## Ендпоїнти
- `GET /execute`: Основний тестовий ендпоїнт.
    - Робить запит до Mock API (затримка 2с) через `HttpService`.
    - Пише лог у PostgreSQL через `TypeORM`.
    - Відправляє повідомлення в RabbitMQ (`test_queue`).
    - Пише поточну дату в `logs/app.log` через `fs/promises`.
- `GET /api/docs`: Swagger документація.

## Встановлення та запуск

1. Переконайтеся, що основний проект налаштований (файл `.env` у корені).
2. Запустіть контейнери:
   ```bash
   docker-compose up -d --build nestjs-app
   ```

## Ліміти ресурсів
У `docker-compose.yml` для цього сервісу встановлені наступні лимити:
- CPU: 2.0
- RAM: 512MB
