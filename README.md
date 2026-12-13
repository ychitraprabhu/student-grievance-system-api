# Student Grievance Portal API

A REST API for managing student grievances on a campus. Students submit and track grievances, and staff process them through a defined workflow with role-based access, a complete audit trail and automatic escalation of unattended cases.

## Features

- **JWT authentication** with BCrypt-hashed passwords and stateless sessions
- **Role-based access control** for `STUDENT`, `COORDINATOR` and `ADMIN`, with ownership rules so that students can only view their own grievances
- **Status workflow** implemented as a finite state machine; invalid transitions are rejected with `409 Conflict`
- **Audit history** recording every status change, including who made it, within the same transaction as the change
- **Automatic escalation** of active grievances that have not been updated within a configurable period, applied through the same service layer so workflow and audit rules still hold
- **Consistent JSON error responses** for 400, 401, 403, 404, 409 and 500
- **Interactive API documentation** with Swagger UI and Bearer-token support

## Tech Stack

| Area | Technology |
|---|---|
| Language and framework | Java 21, Spring Boot 4.1 |
| Security | Spring Security 7, JWT (jjwt), BCrypt |
| Persistence | Spring Data JPA (Hibernate), MySQL 8 |
| API documentation | springdoc OpenAPI |
| Testing | JUnit 5, Mockito |

## Architecture

```mermaid
flowchart LR
    Client --> Filter[JwtAuthFilter]
    Filter --> Controller
    Controller --> Service
    Service --> Repo[Repositories]
    Repo --> DB[(MySQL)]
    Scheduler[EscalationScheduler] -->|finds stale grievances| Repo
    Scheduler -->|changes status| Service
```

Requests pass through a JWT filter and reach the controllers, which enforce role-based access. The service layer contains the business rules for ownership, the status workflow and the audit history. Repositories handle persistence. The escalation scheduler reads stale grievances from the repository and changes their status through the service.

## Grievance Workflow

```mermaid
stateDiagram-v2
    [*] --> SUBMITTED
    SUBMITTED --> UNDER_REVIEW
    SUBMITTED --> REJECTED
    SUBMITTED --> ESCALATED
    UNDER_REVIEW --> IN_PROGRESS
    UNDER_REVIEW --> REJECTED
    UNDER_REVIEW --> ESCALATED
    IN_PROGRESS --> RESOLVED
    IN_PROGRESS --> ESCALATED
    ESCALATED --> IN_PROGRESS
    ESCALATED --> REJECTED
    RESOLVED --> CLOSED
    REJECTED --> CLOSED
    CLOSED --> [*]
```

A grievance can be escalated from any active status (`SUBMITTED`, `UNDER_REVIEW` or `IN_PROGRESS`). `CLOSED` is a terminal status with no outgoing transitions.

## API Endpoints

| Method | Path | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a new student account |
| POST | `/api/auth/login` | Public | Authenticate and receive a JWT |
| POST | `/api/grievances` | Student | Submit a grievance |
| GET | `/api/grievances` | Authenticated | Students receive their own grievances; staff receive all |
| GET | `/api/grievances/{id}` | Owner or staff | Retrieve a grievance |
| PUT | `/api/grievances/{id}` | Owner or staff | Update title and description |
| DELETE | `/api/grievances/{id}` | Admin | Delete a grievance and its history |
| PATCH | `/api/grievances/{id}/status` | Coordinator, Admin | Change status, validated by the workflow |
| PATCH | `/api/grievances/{id}/assign` | Admin | Assign a coordinator |
| GET | `/api/grievances/{id}/history` | Owner or staff | Retrieve status history, newest first |

Interactive documentation is available at `http://localhost:8080/swagger-ui/index.html`.

## Getting Started

### Prerequisites

- Java 21
- MySQL 8

### Setup

1. Create the database:

   ```sql
   CREATE DATABASE grievance_portal_db;
   ```

2. Set the required environment variables:

   | Variable | Description |
   |---|---|
   | `DB_USERNAME` | MySQL username |
   | `DB_PASSWORD` | MySQL password |
   | `JWT_SECRET` | Token signing key, at least 32 characters |

   Windows (PowerShell):

   ```
   $env:DB_USERNAME="your_user"
   $env:DB_PASSWORD="your_password"
   $env:JWT_SECRET="a-random-string-of-at-least-32-characters"
   ```

   macOS / Linux:

   ```
   export DB_USERNAME=your_user
   export DB_PASSWORD=your_password
   export JWT_SECRET=a-random-string-of-at-least-32-characters
   ```

3. Start the application.

   Windows:

   ```
   .\mvnw.cmd spring-boot:run
   ```

   macOS / Linux:

   ```
   ./mvnw spring-boot:run
   ```

Database tables are created automatically on the first start.

### Creating staff accounts

Registration always creates student accounts. To create a coordinator or admin, update the role directly in the database:

```sql
UPDATE users SET role = 'COORDINATOR' WHERE email = 'coord@example.com';
```

## Configuration

| Property | Default | Description |
|---|---|---|
| `app.jwt.expiration-ms` | `86400000` | Token lifetime (24 hours) |
| `app.escalation.threshold-minutes` | `4320` | Inactivity period before escalation (72 hours) |
| `app.escalation.scan-interval-ms` | `3600000` | Interval between scheduler runs (1 hour) |

## Testing

The test suite covers the workflow rules, the service layer (with Mockito) and the error responses. Run it from the IDE, or with `.\mvnw.cmd test` (Windows) or `./mvnw test` (macOS / Linux). The context-load test requires a running MySQL instance and the environment variables listed above.

## Design Decisions

- **Workflow rules are defined in the `GrievanceStatus` enum and enforced in the service layer**, so the REST endpoints and the scheduler apply identical rules.
- **A status change and its history entry are saved in one transaction**, so the audit trail cannot diverge from the data.
- **Ownership checks are implemented in the service layer**, because they depend on data from the database.
- **The scheduler delegates to the service** rather than updating records directly, so it cannot bypass validation or auditing.

## Planned Features

- User profiles (username, roll number, department, year) and registration restricted to college accounts
- Anonymous and private grievance options
- A public feed of grievances with upvotes
- Notification when a similar grievance has already been submitted
- Endpoints for the current user, the coordinator list and role management
- A React front end
