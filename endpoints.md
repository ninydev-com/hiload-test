# Ендпоїнти проекту HiLoad Test

У цьому файлі зібрані всі посилання на сервіси бекендів, документацію та інструменти моніторингу.

### 🚀 Тестові ендпоїнти (Бекенди)

Кожен ендпоїнт виконує однакову логіку: запит до Mock API (2с затримка), запис у БД, повідомлення в RabbitMQ та запис у лог-файл.

*   **Symfony (PHP 8.4-FPM + Nginx):** [http://localhost:8000/execute](http://localhost:8000/execute)
*   **Laravel 12 (Octane + FrankenPHP):** [http://localhost:8001/execute](http://localhost:8001/execute)
*   **NestJS 11 (Node.js 24):** [http://localhost:8002/execute](http://localhost:8002/execute)
*   **Spring Boot 3.4 (Virtual Threads):** [http://localhost:8003/execute](http://localhost:8003/execute)
*   **Ktor 3.0 (Kotlin Coroutines):** [http://localhost:8004/execute](http://localhost:8004/execute)
*   **ASP.NET Core 10 (Minimal API):** [http://localhost:8005/execute](http://localhost:8005/execute)
*   **Go (Standard HTTP):** [http://localhost:8006/execute](http://localhost:8006/execute)

---

### 📖 Документація API (Swagger UI)

*   **Symfony API Doc:** [http://localhost:8000/api/doc](http://localhost:8000/api/doc)
*   **Laravel API Doc:** [http://localhost:8001/api/documentation](http://localhost:8001/api/documentation)
*   **NestJS API Doc:** [http://localhost:8002/api/docs](http://localhost:8002/api/docs)

---

### 📊 Моніторинг та Інфраструктура

*   **Grafana:** [http://localhost:3000](http://localhost:3000) — Візуалізація метрик (login: `admin`, password: `admin`).
*   **Prometheus:** [http://localhost:9090](http://localhost:9090) — Збір метрик.
*   **cAdvisor:** [http://localhost:8081](http://localhost:8081) — Метрики споживання ресурсів контейнерами (CPU/RAM).
*   **RabbitMQ Management:** [http://localhost:15672](http://localhost:15672) — Панель керування чергами (login: `user`, password: `password`).
*   **Mock API:** [http://localhost:8080/slow-rpc](http://localhost:8080/slow-rpc) — Зовнішній сервіс-заглушка.

---

### 🛠 Інструменти тестування

*   **k6 (Load Testing):** Скрипт знаходиться в `./load-tests/stress-test.js`.
*   **Автоматичний запуск:** Використовуйте `./run-tests.sh` для послідовного тестування всіх сервісів.