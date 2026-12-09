# zapasOk Backend

Бекенд-сервіс для системи обліку запасів кав'ярні «ЗапасОк» (FEFO-списання, прогнозування залишків, формування плану закупівель, аутентифікація за сесіями та відновлення пароля).

## Технологічний стек

- **Java 21**, **Spring Boot 4.2.0** (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-validation`)
- **PostgreSQL 16** + **Flyway** (`src/main/resources/db/migration/{schema,data,function}`)
- **OpenAPI-first**: генерація API-інтерфейсів і DTO з `src/main/resources/openapi/*.yaml` (`openapi-generator-maven-plugin`)
- **MapStruct 1.6.3** + **Lombok**
- **Тестування**: JUnit, **Testcontainers** (`postgres:16-alpine`), **RestAssured**, **JSONAssert**

## Архітектура проєкту

```text
src/main/java/com/zapasok/
├── config/          конфігурація додатку
├── domain/          JPA-сутності, enum-и та доменні винятки (exception/)
├── logic/           чиста бізнес-логіка (FEFO, прогнози, розрахунок закупівель, CSV)
├── mail/            інтерфейс та клієнти розсилки листів відновлення пароля
├── repository/      Spring Data JPA репозиторії
├── security/        Spring Security, cookie-сесії, CSRF та UserDetailsService
├── service/         сервісний шар (@Transactional) та MapStruct-мапери (mapper/)
└── web/             тонкі контролери (controller/), GlobalExceptionHandler (exception/), мапери (mapper/)
```

## Швидкий старт (локально)

### 1. Запустити PostgreSQL у Docker

```bash
docker compose up -d
```

### 2. Запустити Spring Boot застосунок

Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

Linux / macOS:

```bash
./mvnw spring-boot:run
```

Сервер запуститься на `http://localhost:8080`. Flyway автоматично застосує схему (`V1__schema.sql`) та демо-дані (`R__demo_data.sql`).

### Демо-облікові записи

| Роль | Логін | Пароль |
| --- | --- | --- |
| `Employee` | `irina` | `employee123` |
| `Owner` | `olena` | `owner12345` |

## Тестування

Усі інтеграційні тести (`com.zapasok.repository.*`, `com.zapasok.web.*`) працюють проти реального PostgreSQL 16 у **Testcontainers** (потрібен запущений Docker):

```powershell
.\mvnw.cmd test
```

## Колекція запитів Bruno

Готові HTTP-запити для ручної перевірки API знаходяться в папці `bruno/`.
