# Laravel 12 Octane Backend для тестування HiLoad

Цей бекенд реалізований на Laravel 12 з використанням Laravel Octane та FrankenPHP.

## Стек
- PHP 8.4
- Laravel 12
- Laravel Octane (FrankenPHP)
- PostgreSQL
- RabbitMQ (через `php-amqplib`)
- Swagger (L5-Swagger)

## Ендпоїнти
- `GET /execute`: Основний тестовий ендпоїнт.
    - Робить запит до Mock API (затримка 2с).
    - Пише лог у PostgreSQL.
    - Відправляє повідомлення в RabbitMQ (`test_queue`).
    - Пише поточну дату в `storage/logs/app.log`.
- `GET /api/documentation`: Swagger документація.

## Встановлення та запуск

1. Переконайтеся, що основний проект налаштований (файл `.env` у корені).
2. Запустіть контейнери (залежності встановляться автоматично під час збірки):
   ```bash
   docker-compose up -d --build laravel-app
   ```
3. (Опціонально) Якщо ви хочете оновити залежності або згенерувати новий ключ:
   ```bash
   docker-compose exec laravel-app composer install
   docker-compose exec laravel-app php artisan key:generate
   ```

## Тюнінг Octane
У `Dockerfile` та `docker-compose.yml` налаштовано запуск Octane з 20 воркерами (`--workers=20`) для відповідності конфігурації PHP-FPM у Symfony.

## Ліміти ресурсів
У `docker-compose.yml` встановлені наступні ліміти:
- CPU: 2.0
- RAM: 512MB
