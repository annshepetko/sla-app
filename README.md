# Support Triage Queue Service

A Spring Boot 3.4.x service for generating and prioritizing support tickets according to strict Service Level Agreement (SLA) business hours. This project is built following **Domain-Driven Design (DDD)** and **Clean Architecture** principles to separate business logic from the underlying framework and infrastructure.

## Core Features

* **SLA Calculation Algorithms**: Mathematically calculates ticket `dueAt` priorities bounding dynamically against `Europe/Warsaw` working hours (Mon-Fri 09:00 - 17:00).
* **SLA Compliance Status**: Automatically flags tickets as `ACTIVE` or `OVERDUE` based on the calculated SLA target.
* **Smart Prioritization Queue**: Exposes realistic ticketing triage queue REST APIs sorted by Earliest `DueAt` -> Highest `Severity` -> Highest `Tier` -> Earliest `CreatedAt`.
* **Strategy Pattern with Abstractions**: SLA rules and calculation logic are decoupled through interfaces, allowing flexible strategy swapping for different business requirements.
* **Interactive Documentation**: Full OpenAPI 3 and Swagger UI integration for API exploration.

---

## Architectural Breakdown (DDD)

The project is organized into layers to ensure a clean separation of concerns and a rich domain model.

### 1. Domain Layer (`com.test.sla.domain`)
The core of the application, representing pure business logic.
* **`model`**: Contains the **Rich Domain Entity** `Ticket` which encapsulates its own SLA assignment logic. Includes value objects `Tier` and `Category`.
* **`service`**: Domain service interfaces (`SlaRules`, `SLACalculator`) defining the contract for SLA strategies.
* **`repository`**: The `TicketRepository` interface (Port) for persistence.

### 2. Application Layer (`com.test.sla.application`)
Orchestrates domain operations and handles use cases (e.g., `TicketService`, `QueueService`). It acts as a bridge between the API and the Domain.

### 3. Infrastructure Layer (`com.test.sla.infrastructure`)
Contains technical implementations and configurations.
* **`sla`**: Concrete implementations of domain services (`DefaultSlaRules`, `DefaultSLACalculator`).
* **`config`**: Spring configurations, including OpenAPI/Swagger setup.
* **`web`**: Global cross-cutting concerns like the `GlobalExceptionHandler`.

### 4. API Layer (`com.test.sla.api`)
The REST entry point of the application.
* **Controllers**: `TicketController` and `QueueController`.
* **DTOs**: `TicketRequest` and `TicketResponse` (implements the status abstraction).
* **Mappers**: `TicketMapper` for converting between Domain and API models.

---

## Pattern: Strategy & Abstractions

The project heavily utilizes the **Strategy Pattern** for SLA logic:
- **`SlaRules` Strategy**: Defines *how long* a ticket should take based on its metadata.
- **`SLACalculator` Strategy**: Defines *how to compute* the final timestamp, accounting for complex business hours and calendars.

This abstraction allows the system to easily support different working hours, holiday calendars, or shifting SLA priorities without modifying the core `Ticket` entity.

---

## Getting Started

### Prerequisites
- Java 21+
- Maven (or use the provided `./mvnw`)

### Running the Application
```bash
./mvnw spring-boot:run
```

### API Documentation (Swagger)
Once the app is running, explore the interactive documentation:
- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI Spec**: `http://localhost:8080/v3/api-docs`

---

## Testing

```bash
# Run the full test suite
./mvnw clean test
```

The test suite includes:
- **Unit Tests**: Deep validation of SLA calculation edge cases (weekends, off-hours, multi-day jumps).
- **Integration Tests**: End-to-end validation of the API, persistence, and sorting logic.
