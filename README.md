# Finance Dashboard Backend

A production-ready REST API built with Spring Boot 3, Java 17, and PostgreSQL for managing financial records securely with strict Role-Based Access Control (RBAC).

## Setup Steps

### Prerequisites
- JDK 17+ installed.
- PostgreSQL 14+ installed and running locally on port `5432`.

### 1. Database Configuration
Create a fresh database in PostgreSQL:
```sql
CREATE DATABASE finance_dashboard;
```
If you wish to use the dev profile (`application-dev.yml`):
```sql
CREATE DATABASE finance_dashboard_dev;
```

### 2. Build & Run
The application employs Liquibase for automated schema migrations. Once configured, running the application will automatically construct the required schema tables.

```bash
# Build the project
./gradlew clean build

# Run locally 
./gradlew bootRun
```
*Seed Data Note*: The `DataSeeder` component automatically intercepts startup and ensures an `ADMIN`, `ANALYST`, and `VIEWER` account exist natively so you can begin testing out of the box.

---

## Swagger / OpenAPI

The application automatically exposes a Swagger UI for live interactive testing.
- **URL**: `http://localhost:8080/swagger-ui.html`

---

## API List & Role Permissions

The API routes map directly through Spring Security filtering, verifying the attached `Bearer <token>` against the permissions granted below.

### Authentication
| Method | Endpoint | Description | Access | 
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Exchanges `{email, password}` for a JWT Token. | `PUBLIC` |

### Financial Records
| Method | Endpoint | Description | Access |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/records` | Fetches a paginated, filtered list of all records. | `ADMIN`, `ANALYST` |
| `GET` | `/api/records/{id}` | Fetches details of a specific record by ID. | `ADMIN`, `ANALYST` |
| `POST` | `/api/records` | Inserts a new financial record. | `ADMIN` only |
| `PUT` | `/api/records/{id}` | Updates an existing financial record. | `ADMIN` only |
| `DELETE` | `/api/records/{id}` | Permanently deletes a financial record. | `ADMIN` only |

### Dashboard Summaries
| Method | Endpoint | Description | Access |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/dashboard/summary` | Aggregates all global metrics, math, and trends. | `ADMIN`, `ANALYST`, `VIEWER` |

---

## DB Schema Design

The datastore utilizes PostgreSQL optimized efficiently using strictly constrained tables.

1. **`users` Table:**
    - `id` (BIGSERIAL PK)
    - `full_name`, `email` (UNIQUE Index), `password` (BCrypt encoded)
    - `role` (Restricted natively to `ADMIN, ANALYST, VIEWER`)
    - Tracks auditing with `created_at` and `updated_at`.

2. **`financial_records` Table:**
    - `id` (BIGSERIAL PK)
    - `type` (Restricted check to `INCOME, EXPENSE, INVESTMENT, TRANSFER`)
    - `amount` (DECIMAL/NUMERIC enforced `> 0`)
    - `category`, `currency`, `description`
    - `transaction_date` 
    - `created_by` (Foreign Key heavily tied to `users.id`)
    - Heavy indexing exists on `type`, `category`, and `transaction_date` for Dashboard query optimization.

---

## Assumptions

- **Stateless Approach**: All security validations assume the user passes the generated JWT cleanly in the `Authorization` header. Sessions are strictly stateless so no caching of users occurs across instances.
- **User Association**: If a request accesses `POST /api/records`, the `createdBy` field is inferred silently and safely by unpacking the requesting client's own JWT token and injecting them contextually, eliminating the risk of a client spoofing the creator ID on insert.
- **Timezones**: Standard `LocalDateTime.now()` is recorded implicitly in UTC defaults.

---

## Design Decisions

- **JPA Specifications vs Custom Queries**: Dynamic REST filtering in `GET /api/records` executes over JPA `Specification` clauses. Rather than stringing together custom `@Query` branches for every potential filter combination (date range, type, category), we dynamically compile `Predicates` minimizing code clutter.
- **Performance-Oriented Aggregation**: Instead of crunching the Dashboard numbers in-memory using Java (`records.stream().map(...).sum()`), memory is kept lean by forcing PostgreSQL to execute math dynamically using Native `@Query` selections combined with custom projection DTOs (`CategorySummaryProjection`, `MonthlySummaryProjection`).
- **Data Transfer Objects (DTOs)**: The underlying DB entities (`User`, `FinancialRecord`) are never leaked externally. Controllers bind incoming data against `{...}Request` DTOs performing hard constraint validation before hitting services.
- **Centralized Errors**: Business logic handles null-cases by throwing custom Runtime exceptions (like `ResourceNotFoundException`). A `@RestControllerAdvice` intercepts all exceptions implicitly standardizing error blobs uniformly for frontend integrators.
