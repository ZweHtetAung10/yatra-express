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

## Current Features

- Retrieve all buses
- Retrieve bus information by ID
- Filter buses by type
- Filter buses by minimum seating capacity
- Retrieve all cities
- Retrieve city information by ID
- REST API responses using JSON
- HTTP status handling for missing resources
- Controller and service layer separation

The current implementation uses in-memory sample data.
Database integration is planned for the next development phase.

## Technology Stack

| Technology | Purpose | Status |
|---|---|---|
| Java 21 | Backend development | Implemented |
| Spring Boot | REST API development | Implemented |
| Maven | Dependency management | Implemented |
| Git and GitHub | Version control | Implemented |
| Postman | API testing | Implemented |
| MariaDB | Relational database | Planned |
| Spring Data JPA | Database access | Planned |
| React | Frontend development | Planned |
| Tailwind CSS | UI styling | Planned |
| Spring Security | Authentication | Planned |

## Architecture

The backend currently follows a layered architecture.

```mermaid
flowchart TD
    A[API Client] --> B[REST Controller]
    B --> C[Service Layer]
    C --> D[In-Memory Sample Data]
```

- **Controller** handles HTTP requests and responses.
- **Service** contains application logic.
- **DTO** defines the data returned through the API.

## API Endpoints

Base URL

`http://localhost:8080/api`

### Bus APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/buses` | Retrieve all buses |
| GET | `/buses/{id}` | Retrieve a bus by ID |
| GET | `/buses/filter?busType=VIP` | Filter by bus type |
| GET | `/buses/capacity?minSeats=40` | Filter by seating capacity |

### City APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/cities` | Retrieve all cities |
| GET | `/cities/{id}` | Retrieve a city by ID |

## Example API Response

### Request

```http
GET /api/buses/2
```

### Response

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

### Prerequisites

- Java Development Kit 21
- Git
- Internet access for the initial Maven dependency download

### Clone the Repository

```bash
git clone https://github.com/ZweHtetAung10/yatra-express.git
cd yatra-express/backend
```

### Run the Application

Windows

```bash
mvnw.cmd spring-boot:run
```

Linux or macOS

```bash
sh mvnw spring-boot:run
```

The application runs on `http://localhost:8080`.

### Run Tests

Windows

```bash
mvnw.cmd clean test
```

Linux or macOS

```bash
sh mvnw clean test
```

## Development Roadmap

- [x] Spring Boot project initialization
- [x] Bus and city REST APIs
- [x] Controller and service layer separation
- [x] DTO-based API responses
- [ ] Database design and integration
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