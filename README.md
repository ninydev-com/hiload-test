# HiLoad Test Suite

Цей проект призначений для нагрузочного тестування та порівняння продуктивності різних бекенд-стеків (PHP, Node.js, Kotlin) в однакових інфраструктурних умовах.

## Мета проекту
Основна мета — наочно продемонструвати, як різні архітектурні підходи (блокуючий I/O, Event Loop, Coroutines, Virtual Threads) справляються з високим навантаженням при імітації реальних умов (запити до зовнішніх API, робота з базою даних, чергами та файловою системою).

## Бекенд-стеки
Проект включає 5 реалізацій одного і того ж функціоналу:
1. **Symfony 8 (PHP-FPM)**: Класичний підхід з блокуючим I/O.
2. **Laravel 12 (Octane/FrankenPHP)**: Оптимізований PHP з використанням воркерів.
3. **NestJS 11 (Node.js 24)**: Асинхронний підхід на базі Event Loop.
4. **Spring Boot 3.4 (Java 23/Kotlin)**: Використання Virtual Threads (Project Loom).
5. **Ktor 3.0 (Kotlin Coroutines)**: Реактивний підхід на корутинах.
6. **ASP.NET Core 10**: Високопродуктивний фреймворк від Microsoft.
7. **Go**: Стандартний Go http сервер з горутинами.

## Інфраструктура
Всі сервіси працюють у Docker і обмежені однаковими ресурсами (2 CPU, 768MB RAM).
- **Mock API (Go)**: Імітує повільне зовнішнє API (High performance).
- **PostgreSQL**: База даних для логування.
- **RabbitMQ**: Брокер повідомлень.
- **Моніторинг**: Prometheus, Grafana та cAdvisor для збору метрик споживання ресурсів у реальному часі.
- **k6**: Інструмент для нагрузочного тестування.

## Швидкий запуск

1. Створіть файл `.env` на основі прикладу (або залиште стандартні значення):
   ```bash
   cp .env.example .env
   ```

2. Запустіть всю інфраструктуру:
   ```bash
   docker-compose up -d --build
   ```

3. Запустіть автоматичний тест всіх бекендів:
   ```bash
   ./run-tests.sh
   ```

## Автор
- **Автор:** Oleksandr Nykytin
- **Email:** [keeper@ninydev.com](mailto:keeper@ninydev.com)
- **Сайт:** [https://ninydev.com](https://ninydev.com)
- **Репозиторій:** [https://github.com/ninydev-com/hiload-test](https://github.com/ninydev-com/hiload-test)

---
© 2025 [Ninydev.com](https://ninydev.com). Всі права захищені.
