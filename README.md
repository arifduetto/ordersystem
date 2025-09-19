# Order System POC — DDD + Hexagonal Architecture

This project is a proof-of-concept (POC) implementation of an **Order System** using **Domain-Driven Design (DDD)** and **Hexagonal Architecture (Ports & Adapters)**.  
It demonstrates how to build a clean architecture, enforce boundaries with **ArchUnit**, and document intent with **JMolecules**.

---

## 📚 Overview

- Domain modeled around `Order` aggregate.
- **Hexagonal structure**:
    - Domain (pure business logic, no frameworks).
    - Application (use cases, orchestration).
    - Infrastructure (REST API + Persistence adapters).
- **Architecture rules enforced** with ArchUnit.
- **Intent documented** with JMolecules annotations.
- **Postgres** as persistence backend via Spring Data JPA.

---

## 🏛 Project Structure
src/main/java/com/example/ordersystem
├── domain
│   ├── model        # Entities, Value Objects, Aggregate Root
│   └── spi          # Repository interface (ports)
│
├── application
│   ├── api          # Application ports
│   └── service      # Application services (use cases)
│
└── infrastructure
├── rest         # REST adapter (controllers, DTOs)
└── persistence  # JPA adapter + entities

---

## 🧩 Domain Model

- **Aggregate Root**: `Order` (`@AggregateRoot`)
- **Entity**: `OrderLine` (`@Entity`)
- **Value Objects**: `OrderId`, `ProductId` (`@ValueObject`)
- **Repository SPI**: `OrderRepository` (`@Repository`)

Domain layer contains **no Spring or JPA annotations**.

---

## 🚦 Application Layer

- **Port**: `OrderServicePort`
- **Service**: `OrderApplicationService` (`@Service`)

Responsible for orchestrating use cases and delegating persistence to `OrderRepository`.

---

## 🔌 Infrastructure Layer

- **REST Adapter**: `OrderController` (`@RestController`)
- **Persistence Adapter**: `JpaOrderRepositoryAdapter` (`@Repository`)
- **Database**: Postgres (Spring Data JPA)

---

## ✅ Architecture Enforcement

### ArchUnit rules
- **Layering**:
    - Domain → must not depend on Application or Infrastructure.
    - Application → must not depend on Infrastructure.
    - Infrastructure → outermost, no one depends on it.
- **Stereotypes**:
    - `@AggregateRoot`, `@Entity`, `@ValueObject` restricted to Domain.
    - `@Service` restricted to Application.
    - `@Repository` interface in Domain, implementations in Infrastructure.
    - `@RestController` restricted to Infrastructure.Rest.

---

## 🧪 Testing Strategy

- **Unit Tests** → Domain (`Order`, `OrderLine`).
- **Application Tests** → Application services with mocked repository.
- **Architecture Tests** → ArchUnit rules under `src/architecture-test/java`.
- **Integration Tests** → REST + Postgres roundtrip.

---

## 🔮 Future Extensions

- Add `Customer` aggregate.
- Implement domain services for cross-aggregate rules (e.g., credit limit).
- Extend API: cancel order, list orders.
- Add MongoDB persistence adapter to show swapability.

---

## ⚙️ Running Locally

### Start Postgres (Docker)
```bash
docker run --name orders-postgres \
  -e POSTGRES_DB=ordersdb \
  -e POSTGRES_USER=myuser \
  -e POSTGRES_PASSWORD=mypassword \
  -p 5432:5432 \
  -d postgres:16
  ```

### Configure application.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ordersdb
spring.datasource.username=myuser
spring.datasource.password=mypassword

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

### Build and Run
mvn spring-boot:run