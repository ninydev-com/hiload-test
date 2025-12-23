#!/bin/bash

# Цвета для вывода
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}=== Запуск серії тестів навантаження ===${NC}"

# Піднімаємо всі бекенди перед тестом
echo -e "${BLUE}Піднімаємо контейнери з профілем demo...${NC}"
docker compose --profile demo up -d

# Список бэкендов: Назва | URL docker-сети
BACKENDS=(
#    "Symfony (PHP-FPM)|http://nginx-symfony/execute"
    "Laravel (Octane)|http://laravel-app:8000/execute"
#    "NestJS (Node.js)|http://nestjs-app:3000/execute"
#    "Spring Boot (Virtual Threads)|http://spring-app:8080/execute"
#    "Ktor (Coroutines)|http://ktor-app:8080/execute"
#    "ASP.NET Core 10 (Minimal API)|http://asp-app:8080/execute"
#    "Go (std http)|http://go-app:8080/execute"
)

for ITEM in "${BACKENDS[@]}"; do
    NAME=$(echo $ITEM | cut -d'|' -f1)
    URL=$(echo $ITEM | cut -d'|' -f2)

    echo -e "\n${GREEN}--- тестування: $NAME ---${NC}"
    echo "URL: $URL"

    # Запуск k6 через docker compose з профілем demo
    # TARGET_URL як змінна оточення
    docker compose --profile demo run --rm -e TARGET_URL="$URL" k6 run /load-tests/stress-test.js

    echo -e "${BLUE}Пауза 10 секунд ...${NC}"
    sleep 10
done

echo -e "\n${GREEN}=== Всі тести завершені ===${NC}"
echo "Дивіться результат в форматі k6 summary."
