# TaskFlow — Full-Stack Task Manager

A full-stack daily task management application built with **Spring Boot 3 (Java 21)**, **Spring Data JPA**, **SQLite**, and **Vanilla HTML5 / CSS3 / JavaScript** (no frontend framework).

## Features

- **Full CRUD**: Create, view, edit, and delete tasks with title, description, status (`todo`, `in_progress`, `done`), priority (`low`, `medium`, `high`), and due date (`YYYY-MM-DD`).
- **Search & Filtering**: Search tasks by title and filter by status and priority.
- **Sorting & Pagination**: Sort by due date, priority, created date, or title (ascending/descending) with paginated results.
- **Summary Metrics**: Live counts for Total, To Do, In Progress, Completed, and Overdue tasks.
- **Delete Confirmation**: Modal confirmation before permanently deleting a task.
- **Validation & Error Handling**: Client-side and server-side Jakarta Bean Validation returning structured `400` and `404` JSON responses.
- **Persistent Storage**: File-based SQLite database (`./data/tasks.db`) with schema SQL (`backend/src/main/resources/schema.sql`, `backend/db/migrations/001_create_tasks.sql`) and automatic sample seed data on first run (`DataInitializer.java`, plus `backend/db/seed.sql`).
- **Responsive UI**: Works on mobile (`375px+`) and desktop viewports with loading states, empty states, and toast notifications.

---

## Prerequisites

- **Java JDK** `21+`
- **Maven** `3.9+` (or use the included `backend/mvnw.cmd` / `backend/mvnw` wrapper)
- *(Optional)* **Docker** & **Docker Compose** for containerized execution

---

## Project Structure

```text
├── backend/
│   ├── db/
│   │   ├── migrations/
│   │   │   └── 001_create_tasks.sql        # SQL schema & indexes
│   │   └── seed.sql                        # Sample SQL seed records
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/taskmanager/
│   │   │   │   ├── config/DataInitializer.java    # Seeds sample tasks on empty DB
│   │   │   │   ├── controller/TaskController.java # REST API endpoints
│   │   │   │   ├── dto/                           # Request & response DTOs
│   │   │   │   ├── exception/                     # Global 400/404/500 JSON handler
│   │   │   │   ├── model/                         # JPA Entity & enums
│   │   │   │   ├── repository/TaskRepository.java # Spring Data JPA + Specifications
│   │   │   │   ├── service/TaskService.java        # Business logic & pagination
│   │   │   │   └── TaskManagerApplication.java
│   │   │   └── resources/
│   │   │       ├── application.properties          # Server port, SQLite, static locations
│   │   │       └── schema.sql                      # Reference DDL schema
│   │   └── test/                                   # JUnit 5 + MockMvc API tests
│   └── pom.xml
├── frontend/
│   ├── index.html                          # Main application markup & modals
│   ├── css/styles.css                      # Responsive styles
│   └── js/app.js                           # Vanilla JS state, API calls, validation
├── Dockerfile
└── docker-compose.yml
```

---

## Setup & Local Development

### Run the Application (Backend + Frontend)

Spring Boot serves both the REST API (`/api/tasks`) and the vanilla HTML/CSS/JS frontend (`/`) on port `4000`.

From `backend/`:

```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

Then open **`http://localhost:4000`** in your browser.

On first startup with an empty database, `DataInitializer` automatically seeds 5 sample tasks into `./data/tasks.db`.

### Environment Configuration

Configured in `backend/src/main/resources/application.properties` (overridable via environment variables):
- `SERVER_PORT` (default `4000`)
- `SPRING_DATASOURCE_URL` (default `jdbc:sqlite:./data/tasks.db`)

---

## Running Tests

```bash
# Backend JUnit 5 + MockMvc integration tests (uses in-memory H2)
cd backend
.\mvnw.cmd test   # or ./mvnw test on macOS/Linux
```

---

## Docker Setup

Run the full application in a single container:

```bash
docker compose up --build
```

Then open `http://localhost:4000`. Task data is persisted in the `task_data` Docker volume (`/app/data/tasks.db`).

---

## API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/tasks` | List tasks (`status`, `priority`, `search`, `sortBy`, `sortOrder`, `page`, `limit`) |
| `GET` | `/api/tasks/{id}` | Retrieve a single task by ID |
| `POST` | `/api/tasks` | Create a new task (returns `201`) |
| `PUT` | `/api/tasks/{id}` | Full update of an existing task |
| `PATCH` | `/api/tasks/{id}` | Partial update (e.g., status toggle) |
| `DELETE` | `/api/tasks/{id}` | Delete a task |
