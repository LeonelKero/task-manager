# Task Manager

A small REST API for keeping track of tasks. This project is a hands-on Spring Boot application: it demonstrates HTTP endpoints, persistence with Spring Data JPA, profile-based configuration, and a few operational features.

> **Project status:** The core task API, development setup, basic security, and automated test coverage are in place. Update/delete operations and production database setup are still under development.

## What it can do

- Create a task and retrieve all tasks or one task by ID.
- Filter tasks by status.
- Return basic API information, including its configured version and task limit.
- Seed three example tasks at startup when the database is empty.
- Persist development data with Spring Data JPA and H2.
- Expose selected Spring Boot Actuator endpoints.
- Use Java 21 virtual threads and HTTP response compression.
- Protect task creation with HTTP Basic authentication and an in-memory `ADMIN` user.
- Return structured Problem Details responses for missing tasks.

### API at a glance

The application listens on port `9090` in the default `dev` profile.

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/tasks` | List tasks |
| `GET` | `/api/tasks/{id}` | Get a task by ID |
| `GET` | `/api/tasks/status/{status}` | Filter tasks by status |
| `POST` | `/api/tasks` | Create a task |
| `GET` | `/api/tasks/info` | Get API version and configured task limit |

Example request:

```bash
curl -X POST http://localhost:9090/api/tasks \
  -u 'admin:admin123' \
  -H 'Content-Type: application/json' \
  -d '{"title":"Write project documentation","status":"PENDING"}'
```

Read-only task endpoints are public. Creating tasks requires the `ADMIN` role through HTTP Basic authentication. The development configuration currently provides `admin` / `admin123`; replace these credentials before using the application outside local development.

Task status is currently a string; example values include `PENDING`, `IN_PROGRESS`, and `COMPLETED`.

## Technology

- Java 21
- Spring Boot 4.2.1
- Spring MVC and Spring Data JPA
- H2 for development; PostgreSQL is configured as the production database
- Maven
- Spring Security, Spring Validation, Actuator, and Lombok

## Run locally

Requirements: JDK 21 and the included Maven wrapper.

```bash
./mvnw spring-boot:run
```

The default configuration activates the `dev` profile. On startup, the app creates the H2 schema and inserts example tasks if the table is empty.

Run tests with:

```bash
./mvnw test
```

The test suite currently includes 12 passing tests across three layers:

- Application context and REST integration tests
- Controller and Spring Security tests
- Repository and database tests

## H2 console

With the app running, open [http://localhost:9090/h2-console](http://localhost:9090/h2-console) and use:

| Setting | Value |
| --- | --- |
| JDBC URL | `jdbc:h2:mem:taskdb` |
| User name | `sa` |
| Password | Leave blank |

The database is in memory. Its contents are for local development and are not durable across application shutdowns; the `create-drop` schema setting recreates the tables on startup.

## Configuration profiles

- **`dev`** — H2 in-memory database, H2 console, SQL logging, and development-level application logs.
- **`prod`** — PostgreSQL connection settings and schema validation. Set `DB_USERNAME` and `DB_PASSWORD` for the database credentials.

## Current boundaries and next steps

- The development security configuration uses an in-memory `admin` user with a fixed password. It is suitable for local testing, not production.
- The API currently supports creating and reading tasks. Update and delete operations are not implemented.
- `max-tasks` is reported by the info endpoint but is not currently enforced when creating tasks.
- Validation is included as a dependency, but task fields do not yet have validation constraints.
- The production profile expects PostgreSQL, but the PostgreSQL JDBC driver is not currently declared in the Maven dependencies. Add it before running with that profile.
- Additional coverage can expand update/delete behavior, validation errors, and production configuration.

## Project layout

```text
src/main/java/com/wbt/taskmanager/
├── config/       # Typed application properties
├── controller/   # REST endpoints
├── exception/    # API exception handling
├── init/         # Startup sample data
├── model/        # JPA task entity
└── repository/   # Spring Data repository

src/main/resources/
├── application.yaml
├── application-dev.yaml
└── application-prod.yaml
```
