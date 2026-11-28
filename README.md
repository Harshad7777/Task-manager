# TaskFlow — Full-Stack Task Manager

A full-stack, multi-user daily task management application built with **Java 21**, **Spring Boot 3.4.3**, **Spring Security**, **Spring Data JPA (Hibernate)**, **SQLite / TiDB Cloud (MySQL)**, and **Vanilla HTML5 / CSS3 / JavaScript**.

---

## Table of Contents

1. [Features](#features)
2. [Tech Stack](#tech-stack)
3. [Architecture & Request Flow](#architecture--request-flow)
4. [Project Structure](#project-structure)
5. [Database Design & Dual-DB Configuration](#database-design--dual-db-configuration)
6. [REST API Reference](#rest-api-reference)
7. [Setup, Testing & Deployment](#setup-testing--deployment)
8. [Interview Questions & Answers](#interview-questions--answers)

---

## Features

- **User Authentication & Isolation**: Register and sign in with email/password (`BCrypt` hashed) and stateless **HMAC-SHA256 JWT** tokens. Every task belongs to a user (`user_id`), and users can only view, edit, or delete their own tasks.
- **Starter Task Onboarding**: Registering a new account automatically provisions 3 starter tasks (`AuthService.seedStarterTasks`).
- **Full Task CRUD**: Create, view details, full update (`PUT`), partial update (`PATCH` for quick inline status changes), and delete tasks with confirmation modal.
- **Search, Filter, Sort & Pagination**: Search by title (case-insensitive `LIKE`), filter by `status` (`todo`, `in_progress`, `done`) and `priority` (`low`, `medium`, `high`), sort by `created_at`, `due_date`, `priority`, or `title` (`asc`/`desc`), and paginate results.
- **Live Summary Metrics**: Dashboard cards for **Total**, **To Do**, **In Progress**, **Completed**, and **Overdue** tasks (`due_date < today AND status != 'DONE'`).
- **Validation & Structured Errors**: Client-side checks plus server-side Jakarta Bean Validation returning consistent `400`, `401`, `404`, and `500` JSON error payloads via `GlobalExceptionHandler`.
- **Dual Database Support**: Defaults to local file-based **SQLite**, automatically switches to **TiDB Cloud / MySQL** when `SPRING_DATASOURCE_URL` starts with `jdbc:mysql:`, and uses in-memory **H2** for tests.
- **Single-Artifact Deployment**: Spring Boot serves both `/api/**` and the static vanilla frontend (`/`), packaged via multi-stage **Docker** for **Render** or local Docker Compose.

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| **Language** | Java 21 |
| **Backend Framework** | Spring Boot 3.4.3 (Web, Security, Data JPA / Hibernate 6.6, Validation) |
| **Authentication** | Stateless custom HMAC-SHA256 JWT (`javax.crypto.Mac`) + `BCryptPasswordEncoder` |
| **JSON Serialization** | Jackson (`SNAKE_CASE` naming strategy, non-null inclusion) |
| **Frontend** | Vanilla HTML5, CSS3, ES6+ JavaScript (`fetch` API, `localStorage`) |
| **Databases** | SQLite (`sqlite-jdbc` + `hibernate-community-dialects`), TiDB Cloud / MySQL (`mysql-connector-j`), H2 (tests) |
| **Testing** | JUnit 5, Spring Boot Test, `MockMvc`, Hamcrest |
| **Container & Hosting** | Maven, multi-stage Docker (`maven:3.9.9-eclipse-temurin-21` → `eclipse-temurin:21-jre-alpine`), Docker Compose, Render |

---

## Architecture & Request Flow

```text
Browser (Vanilla HTML/CSS/JS)
   │  Static assets: /, /css/**, /js/**
   │  REST calls:    /api/auth/**, /api/tasks/** (Authorization: Bearer <jwt>)
   ▼
Spring Security Filter Chain (SecurityConfig)
   ├── Public: / , /index.html , /css/** , /js/** , /api/health , /api/auth/login , /api/auth/register
   └── Protected (/api/**): JwtAuthFilter (OncePerRequestFilter)
          │  Verifies HS256 signature + exp, loads User from UserRepository,
          │  sets SecurityContextHolder principal
          ▼
Controllers (AuthController, TaskController, HealthController)
   │  @Valid DTO binding + @AuthenticationPrincipal User
   ▼
Services (AuthService, TaskService)
   │  Business logic, BCrypt hashing, starter task seeding,
   │  JPA Specification dynamic filtering, sorting & pagination
   ▼
Repositories (UserRepository, TaskRepository)
   │  Spring Data JPA + JpaSpecificationExecutor
   ▼
Database (SQLite by default | TiDB Cloud / MySQL via SPRING_DATASOURCE_URL | H2 in tests)
```

### Startup Auto-Detection (`TaskManagerApplication.java`)
Before `SpringApplication.run(...)` executes, `TaskManagerApplication.main` inspects the `SPRING_DATASOURCE_URL` environment variable:
- If it starts with `jdbc:mysql:`, it sets `com.mysql.cj.jdbc.Driver` and `org.hibernate.dialect.MySQLDialect`.
- Otherwise, it creates the local `data/` directory and sets `org.sqlite.JDBC` and `org.hibernate.community.dialect.SQLiteDialect`.

---

## Project Structure

```text
├── backend/
│   ├── db/
│   │   ├── migrations/
│   │   │   ├── 001_create_tasks.sql                 # Initial SQLite tasks schema
│   │   │   └── 002_add_users_and_task_owner.sql     # Users table & user_id FK migration
│   │   ├── initdb.sql                               # Combined SQLite initialization script
│   │   ├── seed.sql                                 # Sample SQL seed records
│   │   └── tidb_schema.sql                          # TiDB / MySQL DDL schema
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/taskmanager/
│   │   │   │   ├── TaskManagerApplication.java      # Entry point & DB driver/dialect detection
│   │   │   │   ├── config/DataInitializer.java      # Config marker (seeding done per user on register)
│   │   │   │   ├── controller/
│   │   │   │   │   ├── AuthController.java          # /api/auth/register, /login, /me
│   │   │   │   │   ├── HealthController.java        # /api/health
│   │   │   │   │   └── TaskController.java          # /api/tasks CRUD + filter/sort/page
│   │   │   │   ├── dto/                             # AuthResponse, LoginRequest, RegisterRequest,
│   │   │   │   │                                    # CreateTaskRequest, UpdateTaskRequest,
│   │   │   │   │                                    # TaskListResponseDto, TaskSummaryDto
│   │   │   │   ├── exception/
│   │   │   │   │   ├── GlobalExceptionHandler.java  # @RestControllerAdvice JSON error mapper
│   │   │   │   │   └── ResourceNotFoundException.java
│   │   │   │   ├── model/
│   │   │   │   │   ├── Task.java                    # Task JPA entity
│   │   │   │   │   ├── TaskPriority.java            # LOW, MEDIUM, HIGH enum (@JsonValue/@JsonCreator)
│   │   │   │   │   ├── TaskStatus.java              # TODO, IN_PROGRESS, DONE enum
│   │   │   │   │   └── User.java                    # User JPA entity
│   │   │   │   ├── repository/
│   │   │   │   │   ├── TaskRepository.java          # Queries + JpaSpecificationExecutor
│   │   │   │   │   └── UserRepository.java          # Case-insensitive email lookup
│   │   │   │   ├── security/
│   │   │   │   │   ├── JwtAuthFilter.java           # Bearer token extraction & authentication
│   │   │   │   │   ├── JwtService.java              # HS256 JWT sign & verify
│   │   │   │   │   └── SecurityConfig.java          # Stateless filter chain & BCrypt bean
│   │   │   │   └── service/
│   │   │   │       ├── AuthService.java             # Register, login, starter task seeding
│   │   │   │       └── TaskService.java             # CRUD, Specifications, summary counts
│   │   │   └── resources/
│   │   │       ├── application.properties           # Port, datasource env bindings, Jackson, static paths
│   │   │       └── schema.sql                       # Reference SQLite DDL
│   │   └── test/
│   │       ├── java/com/taskmanager/TaskControllerTest.java
│   │       └── resources/application.properties     # H2 in-memory test config
│   ├── mvnw / mvnw.cmd
│   └── pom.xml
├── frontend/
│   ├── index.html                                   # Auth screen, dashboard, task/detail/delete modals
│   ├── css/styles.css                               # Responsive styles
│   └── js/app.js                                    # State management, API client, DOM rendering
├── Dockerfile                                       # Multi-stage build embedding frontend into JAR
├── docker-compose.yml                               # Local container + persistent task_data volume
└── render.yaml                                        # Render web service blueprint
```

---

## Database Design & Dual-DB Configuration

### Tables
- **`users`**: `id` (PK, auto-increment), `name` (varchar 100), `email` (unique, varchar 150), `password_hash` (varchar 255), `created_at`.
- **`tasks`**: `id` (PK, auto-increment), `title` (varchar 200), `description` (`TEXT`), `status` (`TODO` | `IN_PROGRESS` | `DONE`), `priority` (`LOW` | `MEDIUM` | `HIGH`), `due_date` (`DATE`), `created_at`, `updated_at`, `user_id` (FK → `users.id`).
- **Indexes on `tasks`**: `status`, `priority`, `due_date`, `created_at`, `user_id`.

### Environment Variables (`backend/src/main/resources/application.properties`)

| Variable | Default | Description |
| --- | --- | --- |
| `PORT` | `4000` | HTTP server port |
| `SPRING_DATASOURCE_URL` | `jdbc:sqlite:./data/tasks.db` | JDBC URL (use `jdbc:mysql://...` for TiDB/MySQL) |
| `SPRING_DATASOURCE_USERNAME` | *(empty)* | Database username (TiDB Cloud Serverless requires `<prefix>.root`) |
| `SPRING_DATASOURCE_PASSWORD` | *(empty)* | Database password |
| `JWT_SECRET` | *(random 32-byte key if blank)* | Secret key for HMAC-SHA256 JWT signing (**set in production** so tokens survive restarts) |

---

## REST API Reference

### Health & Auth

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/api/health` | Public | Returns `{"status": "ok"}` (`200`) |
| `POST` | `/api/auth/register` | Public | Registers user, seeds 3 starter tasks, returns `201` `{ token, user }` |
| `POST` | `/api/auth/login` | Public | Authenticates email/password, returns `200` `{ token, user }` or `401` |
| `GET` | `/api/auth/me` | Bearer JWT | Returns `200` `{ user }` for the current token |

### Tasks (All require `Authorization: Bearer <token>`)

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/tasks` | List current user's tasks. Query params: `status`, `priority`, `search`, `sortBy` (`created_at`, `due_date`, `priority`, `title`), `sortOrder` (`asc`, `desc`), `page` (default `1`), `limit` (default `10`, clamped `1..100`). Returns `{ tasks, pagination, summary }`. |
| `GET` | `/api/tasks/{id}` | Get a single task owned by the user (`200` `{ task }`, or `404` if missing/owned by another user) |
| `POST` | `/api/tasks` | Create a task (`201` `{ task }`) |
| `PUT` | `/api/tasks/{id}` | Full update of a task (`200` `{ task }`) |
| `PATCH` | `/api/tasks/{id}` | Partial update (only non-null fields are updated, e.g. `{ "status": "done" }`) |
| `DELETE` | `/api/tasks/{id}` | Delete a task (`200` `{ "deleted": true, "id": <id> }`) |

### Error Response Format
Handled centrally by `GlobalExceptionHandler`:
- `400 Bad Request`: Validation failures (`{ "error": { "message": "Validation failed", "details": { "field": ["..."] } } }`), invalid enum values, duplicate email, or malformed JSON.
- `401 Unauthorized`: Invalid login credentials (`SecurityException`) or missing/invalid JWT (`AuthenticationEntryPoint`).
- `404 Not Found`: Task not found or belongs to a different user (`ResourceNotFoundException`).

---

## Setup, Testing & Deployment

### 1. Run Locally (SQLite)
```bash
# From backend/ (requires JDK 21)
./mvnw spring-boot:run        # macOS / Linux
.\mvnw.cmd spring-boot:run    # Windows
```
Open **`http://localhost:4000`**.

### 2. Run Backend Tests (H2 In-Memory)
```bash
cd backend
./mvnw test                   # macOS / Linux
.\mvnw.cmd test               # Windows
```

### 3. Run with Docker Compose
```bash
docker compose up --build
```
Persists `/app/data/tasks.db` in the `task_data` volume on port `4000`.

### 4. Deploy on Render with TiDB Cloud Serverless
1. Create a database (e.g. `taskflow`) in TiDB Cloud (optional: run `backend/db/tidb_schema.sql`, or let Hibernate `ddl-auto=update` create tables if the database exists).
2. Set Render Environment Variables:
   - `SPRING_DATASOURCE_URL`: `jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/taskflow?sslMode=VERIFY_IDENTITY&enabledTLSProtocols=TLSv1.2,TLSv1.3`
   - `SPRING_DATASOURCE_USERNAME`: `<your-cluster-prefix>.root` (must include the prefix from TiDB Cloud **Connect**)
   - `SPRING_DATASOURCE_PASSWORD`: `<your-tidb-password>`
   - `JWT_SECRET`: strong random string (auto-generated by `render.yaml`)

---

## Interview Questions & Answers

### 1. Walk me through the architecture of this project.
**Answer:**  
TaskFlow is a monolithic full-stack web app where Spring Boot serves both the REST API (`/api/**`) and the static vanilla HTML/CSS/JS frontend (`/`) from a single JAR. Requests pass through Spring Security's stateless filter chain (`JwtAuthFilter`), then hit REST controllers (`AuthController`, `TaskController`), which delegate to service classes (`AuthService`, `TaskService`) and Spring Data JPA repositories (`UserRepository`, `TaskRepository`). In local/Docker mode it uses SQLite; in cloud production (Render) it connects to TiDB Cloud (MySQL-compatible) using `SPRING_DATASOURCE_URL`.

### 2. How is authentication implemented? Why didn't you use server sessions?
**Answer:**  
It uses **stateless JWT authentication** (`SessionCreationPolicy.STATELESS` in `SecurityConfig`). On `/api/auth/register` or `/api/auth/login`, `AuthService` verifies credentials with `BCryptPasswordEncoder` and calls `JwtService.generateToken(userId, email)` to sign a JWT (`HS256` with `iat` and 7-day `exp`). On subsequent requests, the frontend sends `Authorization: Bearer <token>`. `JwtAuthFilter` (`OncePerRequestFilter`) verifies the signature using `MessageDigest.isEqual` (constant-time comparison to prevent timing attacks), checks expiration, loads the `User` from `UserRepository`, and populates `SecurityContextHolder`. Stateless auth avoids sticky sessions and scales cleanly across instances.

### 3. What happens if `JWT_SECRET` is not set?
**Answer:**  
In `JwtService`, if `app.jwt.secret` is blank, it generates a random 32-byte key at startup via `SecureRandom`. While convenient for local dev, any restart invalidates previously issued tokens—so in production (`render.yaml`), `JWT_SECRET` is explicitly configured via environment variable.

### 4. How do you prevent one user from reading, modifying, or deleting another user's tasks (IDOR)?
**Answer:**  
Every controller method injects `@AuthenticationPrincipal User currentUser` from the verified JWT context rather than trusting a `userId` passed by the client. In `TaskService`, single-item lookups (`getTaskById`, `updateTask`, `deleteTask`) call `taskRepository.findByIdAndUserId(id, userId)`, and list queries always add `cb.equal(root.get("userId"), userId)` in the JPA `Specification`. If another user requests a task ID they don't own, it throws `ResourceNotFoundException` (`404`) rather than `403` so the API doesn't confirm whether that ID exists.

### 5. How are dynamic filtering, search, sorting, and pagination implemented?
**Answer:**  
`TaskRepository` extends `JpaSpecificationExecutor<Task>`. `TaskService.listTasks` constructs a JPA Criteria API `Specification<Task>` dynamically adding predicates for `userId`, optional `status`, optional `priority`, and case-insensitive title search (`cb.like(cb.lower(root.get("title")), "%" + search.trim().toLowerCase() + "%")`). It maps `sortBy` allow-listed strings (`created_at`, `due_date`, `priority`, `title`) to entity fields, clamps `page >= 1` and `1 <= limit <= 100`, builds a `PageRequest`, and returns the page alongside summary counts (`total`, `todo`, `in_progress`, `done`, `overdue`).

### 6. How does the app support both SQLite locally and TiDB Cloud (MySQL) in production?
**Answer:**  
`pom.xml` includes drivers for H2, SQLite (`sqlite-jdbc` + `hibernate-community-dialects`), and MySQL/TiDB (`mysql-connector-j`). In `TaskManagerApplication.main`, before starting Spring, it inspects `SPRING_DATASOURCE_URL`: if it begins with `jdbc:mysql:`, it configures `com.mysql.cj.jdbc.Driver` and `MySQLDialect`; otherwise it falls back to `org.sqlite.JDBC` and `SQLiteDialect`. Tests override datasource properties in `src/test/resources/application.properties` to run fast against an isolated in-memory **H2** database.

### 7. What issues did you encounter deploying Spring Boot with TiDB Cloud on Render, and how did you solve them?
**Answer:**  
1. **Driver/Dialect mismatch**: Spring Boot defaulted to SQLite unless told to use `com.mysql.cj.jdbc.Driver` and `MySQLDialect` dynamically via `SPRING_DATASOURCE_URL`.  
2. **TLS requirement**: TiDB Cloud Serverless requires TLS on public endpoints, so the JDBC URL must include `sslMode=VERIFY_IDENTITY&enabledTLSProtocols=TLSv1.2,TLSv1.3`.  
3. **DNS & Credential formatting**: Hostnames follow the AWS region format (`gateway01.ap-southeast-1.prod.aws.tidbcloud.com`), and TiDB Cloud Serverless usernames require the cluster prefix (`<prefix>.root`).

### 8. How does Jackson & enum handling work across the API?
**Answer:**  
`application.properties` sets `spring.jackson.property-naming-strategy=SNAKE_CASE` and `default-property-inclusion=non_null`, so Java camelCase fields (`dueDate`, `totalPages`) serialize as snake_case (`due_date`, `total_pages`). `TaskStatus` and `TaskPriority` use `@JsonValue` to serialize lowercase strings (`"todo"`, `"in_progress"`, `"done"`) and `@JsonCreator` (`fromValue`) to accept case-insensitive enum names or values while throwing an `IllegalArgumentException` (mapped to `400` by `GlobalExceptionHandler`) on invalid values.

### 9. Why did you choose `@RestControllerAdvice` for error handling?
**Answer:**  
`GlobalExceptionHandler` centralizes exception-to-HTTP mapping across all controllers so every error returns a uniform `{"error": {"message": "...", "details": ...}}` JSON structure—handling `ResourceNotFoundException` (`404`), `MethodArgumentNotValidException` (`400` with field-level `details`), `SecurityException` (`401`), `IllegalArgumentException` (`400`), `HttpMessageNotReadableException` (`400`), and fallback `Exception` (`500`).

### 10. What are the known trade-offs or improvements you would make next?
**Answer:**  
- **JWT storage**: Currently stored in `localStorage` for simplicity; moving to `HttpOnly; Secure; SameSite=Lax` cookies reduces XSS token-theft risk.
- **Priority sorting**: Because `priority` is `@Enumerated(EnumType.STRING)`, sorting by `priority` orders alphabetically (`HIGH`, `LOW`, `MEDIUM`) rather than severity (`LOW` < `MEDIUM` < `HIGH`); storing a numeric weight or using a `CASE` expression fixes this.
- **PATCH validation**: `TaskController.updateTaskPartial` should include `@Valid` on `@RequestBody UpdateTaskRequest` so `@Size` constraints are enforced on `PATCH` just like `POST`/`PUT`.
- **Pagination key alignment**: With Jackson `SNAKE_CASE`, `PaginationMetaDto.totalPages` serializes as `total_pages`, whereas `frontend/js/app.js` checks `pagination.totalPages` (should check `pagination.total_pages ?? pagination.totalPages`).
- **Database migrations**: Moving from `spring.jpa.hibernate.ddl-auto=update` to **Flyway** or **Liquibase** makes production schema changes deterministic and auditable.
