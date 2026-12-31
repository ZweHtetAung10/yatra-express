# Yatra Express

An online bus ticket booking and management system designed
for intercity express bus services in Myanmar.

🚧 **Project Status — Under Development**

## Overview

Yatra Express aims to simplify the process of searching for
bus trips, selecting seats, booking tickets, and managing
express bus operations.

The Java and Spring Boot backend supports city management and
read-only bus queries using sample data. The React frontend and
seat reservations are planned.

## Technology Stack

| Component | Role |
| --- | --- |
| Java 21, Spring Boot 4.2.1 | Backend runtime and application framework |
| Spring Web MVC, Jackson | REST controllers and JSON responses |
| Spring Validation (Jakarta Bean Validation) | City request validation |
| Spring Data JPA, Hibernate ORM | Repositories and entity mapping |
| MariaDB, MariaDB Connector/J | Persistent storage and JDBC connectivity |
| Flyway, `flyway-mysql` | Versioned database migrations with MariaDB support |
| Maven Wrapper (Maven 3.10.2), Spring Boot DevTools | Builds and local development |
| JUnit Jupiter, Mockito | Automated tests and mock dependencies |
| Spring Boot Web MVC Test, MockMvc | Controller tests without a running HTTP server |
| Spring Data JPA testing (`@DataJpaTest`), H2 | Repository queries against an in-memory database |

## Architecture

```mermaid
flowchart TD
    Client[API client] --> Controller[REST Controller]
    Controller --> Service[Service]
    Service -->|Cities| Repository[CityRepository]
    Repository --> JPA[Spring Data JPA]
    JPA --> Hibernate[Hibernate ORM]
    Hibernate --> DB[(MariaDB)]
    Service -->|Buses| Samples[Hardcoded bus records]
    Flyway[Flyway] -->|Migrations at startup| DB
```

`CityService` maps persisted entities to `CityResponse` objects.
`BusService` builds four `BusResponse` objects in memory. The application
still requires MariaDB at startup, even when you only call the Bus APIs.

## REST API

Use `http://localhost:8080` with the paths below.
Query parameters shown in the examples are required. Successful GET requests
return HTTP 200 with JSON. A missing ID returns HTTP 404. List queries
with no matches return `[]`.

### Cities — MariaDB

Each city has an `id`, `name`, and `region`. Text comparisons ignore case.

| Method | Path and example query | Result |
| --- | --- | --- |
| GET | `/api/cities` | All cities |
| GET | `/api/cities/{id}` | One city by numeric ID |
| GET | `/api/cities/filter?region=Mandalay%20Region` | Cities in the specified region |
| GET | `/api/cities/name?name=Bagan` | Cities with the exact name |
| GET | `/api/cities/search?keyword=yan` | Cities whose names contain the keyword |
| GET | `/api/cities/count?region=Mandalay%20Region` | A numeric count of cities in the region |
| POST | `/api/cities` | 201 Created with the saved city |
| PUT | `/api/cities/{id}` | 200 OK with the updated city |
| DELETE | `/api/cities/{id}` | 204 No Content with an empty body |

With only the initial data, the count example returns `3` for Mandalay,
Bagan, and Pyin Oo Lwin.

#### Create, update, and delete a city

Send POST and PUT requests with `Content-Type: application/json`.
Use the ID returned by POST in subsequent requests. The examples use `11`.

**POST `/api/cities`** — Request

```json
{
  "name": "Kalaw",
  "region": "Shan State"
}
```

**201 Created**

```json
{
  "id": 11,
  "name": "Kalaw",
  "region": "Shan State"
}
```

**PUT `/api/cities/11`** — Send both fields even when only one changes.

```json
{
  "name": "Kalaw",
  "region": "Southern Shan State"
}
```

**200 OK** — A subsequent `GET /api/cities/11` returns the same JSON.

```json
{
  "id": 11,
  "name": "Kalaw",
  "region": "Southern Shan State"
}
```

**DELETE `/api/cities/11`** takes no request body. A successful deletion
returns **204 No Content**. A subsequent GET for that ID returns **404 Not Found**
with an empty body.

#### Validation and duplicate prevention

Spring validates both request DTOs with `@Valid` before calling `CityService`.
Both `name` and `region` are required, must contain non-whitespace text
(`@NotBlank`), and may contain up to 100 characters each (`@Size`).
The length limit applies before the service strips leading and trailing
whitespace from both fields.

The service checks the name and region together, ignoring case. The same
city name can appear in different regions. PUT excludes the current city's
ID so it can keep its own name and region. The database also enforces a
unique constraint on the pair.

#### Global exception handling

`GlobalExceptionHandler` uses `@RestControllerAdvice` and `@ExceptionHandler`
to return JSON for the following exceptions.

| HTTP status | Exception | When it occurs |
| --- | --- | --- |
| 400 Bad Request | `MethodArgumentNotValidException` | POST or PUT fails field validation |
| 404 Not Found | `CityNotFoundException` | PUT or DELETE targets a missing city |
| 409 Conflict | `DuplicateCityException` | POST or PUT matches another city's name and region |

**400 Bad Request** — Sending `{"name": "   ", "region": ""}` returns
the first validation message for each invalid field.

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "name": "City name is required",
    "region": "Region is required"
  }
}
```

**404 Not Found** — PUT or DELETE for a missing ID returns the following
body. GET by ID uses `ResponseEntity.of` directly and returns an empty 404.

```json
{
  "status": 404,
  "message": "City not found with id: 999"
}
```

**409 Conflict** — For example, posting `{"name": "yangon", "region": "yangon region"}`
matches the seeded Yangon record.

```json
{
  "status": 409,
  "message": "City already exists in this region"
}
```

### Buses — hardcoded sample data

| Method | Path and example query | Result |
| --- | --- | --- |
| GET | `/api/buses` | All four buses |
| GET | `/api/buses/{id}` | One bus by numeric ID |
| GET | `/api/buses/filter?busType=VIP` | Exact bus type match, ignoring case |
| GET | `/api/buses/capacity?minSeats=40` | Buses with at least 40 seats |

For example, `GET /api/buses/2` returns the following JSON.

```json
{
  "id": 2,
  "busNumber": "MDY-5678",
  "busType": "Normal",
  "totalSeats": 45,
  "airConditioned": true
}
```

## Getting Started

Install Git and JDK 21. The Maven Wrapper needs internet access on the
first run to download Maven and project dependencies.

```bash
git clone https://github.com/ZweHtetAung10/yatra-express.git
cd yatra-express/backend
```

### Set up MariaDB

Use **MariaDB 10.6 or later**. Hibernate ORM 7.4.18.Final sets 10.6 as
the minimum supported version for its MariaDB dialect.

1. Start MariaDB at `127.0.0.1:3306`.
2. As a database administrator, create the database used by
   `jdbc:mariadb://127.0.0.1:3306/yatra_express_db`.

   ```sql
   CREATE DATABASE IF NOT EXISTS yatra_express_db
       CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

3. Provision two accounts for local TCP connections. Scope their privileges
   to `yatra_express_db`. The **application user** needs `SELECT`, `INSERT`,
   `UPDATE`, and `DELETE` on `cities`. The **migration user** needs to
   create tables and indexes, insert seed data, and maintain Flyway's schema
   history. Separate accounts keep schema changes out of normal API queries.
4. Set these environment variables in the shell or IDE run configuration
   that starts Spring Boot. Keep their values out of version control.

| Variable | Purpose |
| --- | --- |
| `DB_USERNAME` | Application datasource username |
| `DB_PASSWORD` | Application datasource password |
| `DB_MIGRATION_USERNAME` | Flyway migration username |
| `DB_MIGRATION_PASSWORD` | Flyway migration password |

### Database migrations

At startup, Flyway validates migration history and applies pending scripts
from [db/migration](backend/src/main/resources/db/migration) in version order.
Hibernate then validates the entity mappings against the schema
(`ddl-auto=validate`). Flyway clean is disabled.

| Script | Effect |
| --- | --- |
| `V1__create_cities_table.sql` | Creates the InnoDB `cities` table with an auto-incrementing `BIGINT` primary key, required `name` and `region` fields of up to 100 characters each, and a unique constraint on the pair. |
| `V2__insert_initial_cities.sql` | Inserts ten cities and their regions, including Yangon, Mandalay, and Bagan. |

### Maven Wrapper commands

Run these commands from `backend/`. The application listens on
`http://localhost:8080` by default.

| Task | Windows (PowerShell) | Linux (shell) |
| --- | --- | --- |
| Start the application | `.\mvnw.cmd spring-boot:run` | `sh mvnw spring-boot:run` |
| Run all tests | `.\mvnw.cmd clean test` | `sh mvnw clean test` |
| Service tests | `.\mvnw.cmd test -Dtest=CityServiceTest` | `sh mvnw test -Dtest=CityServiceTest` |
| Controller tests | `.\mvnw.cmd test -Dtest=CityControllerTest` | `sh mvnw test -Dtest=CityControllerTest` |
| Repository tests | `.\mvnw.cmd test -Dtest=CityRepositoryTest` | `sh mvnw test -Dtest=CityRepositoryTest` |
| Context test | `.\mvnw.cmd test -Dtest=BackendApplicationTests` | `sh mvnw test -Dtest=BackendApplicationTests` |

## Automated Testing

Run the test commands above from `backend/` without MariaDB or the four
database environment variables.

| Test class | Tests | Coverage |
| --- | ---: | --- |
| `CityServiceTest` | 11 | City operations, duplicate checks, and missing IDs with a mocked repository |
| `CityControllerTest` | 11 | MockMvc requests, HTTP status codes, JSON responses, and validation with a mocked service |
| `CityRepositoryTest` | 7 | Case-insensitive searches, regional counts, and duplicate checks with and without ID exclusion |
| `BackendApplicationTests` | 1 | Spring Boot application context startup |
| **Total** | **30** | |

The repository and context tests use the `test` profile with in-memory H2.
Hibernate creates and drops the schema. Flyway is disabled, so repository
tests insert their own data and `@DataJpaTest` rolls back each test.
MariaDB-specific SQL, database privileges, and Flyway migrations still
require separate verification against MariaDB.

## Development Roadmap

### Completed

- [x] Spring Boot project initialization
- [x] Read-only bus REST API with sample data
- [x] City CRUD REST API
- [x] Controller and service layer separation
- [x] DTO-based API responses
- [x] City database design and integration with MariaDB and Flyway
- [x] City search, filtering, and regional counts
- [x] City request validation, duplicate prevention, and global exception handling
- [x] Automated service, controller, repository, and context tests (30 tests)

### Planned

- [ ] Database-backed bus APIs
- [ ] MariaDB integration tests for migrations and repository queries
- [ ] User authentication and authorization
- [ ] Route and trip management
- [ ] React frontend
- [ ] Interactive bus seat selection
- [ ] Temporary seat reservations
- [ ] Concurrent booking prevention
- [ ] Payment simulation
- [ ] QR code ticket generation
- [ ] Admin dashboard

## Author

**Zwe Htet Aung**

[GitHub Profile](https://github.com/ZweHtetAung10)
