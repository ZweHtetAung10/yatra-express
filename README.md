# Yatra Express

An online bus ticket booking and management system designed
for intercity express bus services in Myanmar.

🚧 **Project Status — Under Development**

## Overview

Yatra Express aims to simplify the process of searching for
bus trips, selecting seats, booking tickets, and managing
express bus operations.

The project is being developed incrementally using Java,
Spring Boot, and React, with a focus on maintainable code,
RESTful API design, and reliable seat reservation logic.

## Technology Stack

| Component | Role |
| --- | --- |
| Java 21, Spring Boot 4.2.1 | Backend runtime and application framework |
| Spring Web MVC, Jackson | REST controllers and JSON responses |
| Spring Data JPA, Hibernate ORM | Repositories and entity mapping |
| MariaDB, MariaDB Connector/J | Persistent storage and JDBC connectivity |
| Flyway, `flyway-mysql` | Versioned database migrations with MariaDB support |
| Maven Wrapper (Maven 3.10.2), Spring Boot DevTools | Builds and local development |
| Spring Boot Web MVC Test, JUnit Jupiter, H2 | Application context testing |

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

Use `http://localhost:8080` with the paths below. All endpoints are read-only.
Query parameters shown in the examples are required. Successful requests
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

With only the initial data, the count example returns `3` for Mandalay,
Bagan, and Pyin Oo Lwin.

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
   to `yatra_express_db`. The **application user** needs read access to
   `cities` for the current endpoints. The **migration user** needs to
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
| Run tests | `.\mvnw.cmd clean test` | `sh mvnw clean test` |

### Isolated context test

You can run the tests without MariaDB or the four database environment
variables. `BackendApplicationTests.contextLoads()` activates the `test`
profile and starts the Spring Boot context with an in-memory H2 database
in MySQL compatibility mode. Hibernate creates and drops the test schema
(`create-drop`). Flyway is disabled, so the test has no V2 seed data.

This test checks that the application context starts. It does not verify
MariaDB compatibility, Flyway migrations, database privileges, repository
query results, HTTP responses, or booking logic.

## Development Roadmap

- [x] Spring Boot project initialization
- [x] Bus and city REST APIs
- [x] Controller and service layer separation
- [x] DTO-based API responses
- [x] City database design and integration with MariaDB and Flyway
- [x] City search, filtering, and regional counts
- [x] Isolated H2 context test
- [ ] Database-backed bus APIs
- [ ] MariaDB integration tests for migrations and repository queries
- [ ] CRUD operations
- [ ] Input validation and exception handling
- [ ] User authentication and authorization
- [ ] Route and trip management
- [ ] React frontend
- [ ] Interactive bus seat selection
- [ ] Temporary seat reservations
- [ ] Concurrent booking prevention
- [ ] Payment simulation
- [ ] QR code ticket generation
- [ ] Admin dashboard
- [ ] Automated business logic tests

## Author

**Zwe Htet Aung**

[GitHub Profile](https://github.com/ZweHtetAung10)