# Symfony 8 Backend для тестування HiLoad

Цей бекенд реалізований на Symfony 8 і налаштований для роботи з PHP-FPM 8.4 та Nginx.

## Стек
- PHP 8.4 (FPM)
- Symfony 8 (мінімальний набір компонентів)
- Nginx
- PostgreSQL (через Doctrine DBAL)
- RabbitMQ (через розширення `amqp`)
- Swagger (NelmioApiDocBundle)

## Ендпоїнти
- `GET /execute`: Основний тестовий ендпоїнт.
    - Робить запит до Mock API (затримка 2с).
    - Пише лог у PostgreSQL.
    - Відправляє повідомлення в RabbitMQ (`test_queue`).
    - Пише поточну дату в `storage/logs/app.log`.
- `GET /api/doc`: Swagger документація.

## Встановлення та запуск

1. Переконайтеся, що основний проект налаштований (файл `.env` у корені).
2. Запустіть контейнери (залежності встановляться автоматично під час збірки):
   ```bash
   docker-compose up -d --build symfony-app
   ```
3. (Опціонально) Якщо потрібно оновити залежності:
   ```bash
   docker-compose exec symfony-app composer install
   ```

## Конфігурація PHP-FPM
У файлі `php-fpm/www.conf` встановлено обмеження `pm.max_children = 20`. Це дозволяє симулювати блокування ресурсів при великій кількості одночасних запитів.

## Ліміти ресурсів
У `docker-compose.yml` для цього сервісу встановлені наступні ліміти:
- CPU: 2.0
- RAM: 512MB
