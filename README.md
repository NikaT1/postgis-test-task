# POI Service — Points of Interest с геоаналитикой

Сервис для хранения и анализа городских объектов (парки, остановки, магазины и т.д.) с поддержкой пространственных запросов на базе **PostGIS**.

> **Стек:** Java 21, Spring Boot 3, Gradle, PostgreSQL + PostGIS, Docker, Testcontainers.

---

## Запуск

### 1. Соберите приложение
``` bash
./gradlew clean build
```

### 2. Запустите через Docker Compose

``` bash
docker-compose up --build
```
Сервис станет доступен по адресу: http://localhost:8080

### 3. Для взаимодействия с сервисом откройте Swagger UI:
👉 http://localhost:8080/swagger-ui.html