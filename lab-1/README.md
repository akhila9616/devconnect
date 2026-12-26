# DevConnect API — Lab 01

Spring Boot REST API for the **Developer** and **Project** modules with DTO boundaries, layered service logic, and Spring Data JPA persistence.

## Group Information
- **Starter Repository:** Replace with your assigned Group A / B / C repository link before submission.
- **Base Package:** `devconnect`

## Folder Structure
```text
lab-1/
├── .env.example
├── pom.xml
├── mvnw / mvnw.cmd
├── postman/
│   └── DevConnect.postman_collection.json
└── src/
    ├── main/java/devconnect/
    │   ├── DevconnectApplication.java
    │   ├── controller/     (DeveloperController, ProjectController)
    │   ├── dto/            (Create, Replace, Patch, Response DTOs)
    │   ├── entity/         (Developer, Project)
    │   ├── exception/      (BadRequest, ResourceNotFound, Conflict)
    │   ├── repository/     (DeveloperRepository, ProjectRepository)
    │   └── service/        (DeveloperService, ProjectService)
    └── test/java/devconnect/
```

## Database Setup (PostgreSQL)
Create a PostgreSQL database named `devconnect`, then copy `.env.example` or export environment variables:
```bash
export DB_URL=jdbc:postgresql://localhost:5432/devconnect
export DB_USERNAME=postgres
export DB_PASSWORD=your_password_here
```

## Run & Test
```bash
cd lab-1
./mvnw test
./mvnw spring-boot:run
```

## API Endpoints

### Developers (`/api/developers`)
| Method | Path | Description | Status |
|---|---|---|---|
| `POST` | `/api/developers` | Create developer | `201` / `400` / `409` |
| `GET` | `/api/developers` | List all developers | `200` |
| `GET` | `/api/developers/{id}` | Get developer by ID | `200` / `404` |
| `PUT` | `/api/developers/{id}` | Full replace | `200` / `400` / `404` / `409` |
| `PATCH` | `/api/developers/{id}` | Partial update | `200` / `400` / `404` / `409` |
| `GET` | `/api/developers/search?skill=java` | Case-insensitive skill search | `200` / `400` |

### Projects (`/api/projects`)
| Method | Path | Description | Status |
|---|---|---|---|
| `POST` | `/api/projects` | Create project for owner | `201` / `400` / `404` |
| `GET` | `/api/projects` | List all projects | `200` |
| `GET` | `/api/projects/{id}` | Get project by ID | `200` / `404` |
| `PUT` | `/api/projects/{id}` | Full replace | `200` / `400` / `404` |
| `PATCH` | `/api/projects/{id}` | Partial update | `200` / `400` / `404` |
| `GET` | `/api/projects/search?skill=spring boot` | Case-insensitive skill search | `200` / `400` |
| `GET` | `/api/projects/by-owner/{ownerId}` | Projects owned by developer | `200` / `404` |

## DTO & PATCH Semantics
- Entities are never exposed at controller boundaries.
- `id` and `createdAt` are server-controlled.
- Related owner is represented by `ownerId` and `ownerName` in `ProjectResponse`.
- **PUT** replaces the full editable state.
- **PATCH** tracks field presence so **omitted fields stay unchanged**.
  - **Explicit `null` on required fields** (`name`, `email`, `title`, `ownerId`) returns `400 Bad Request`.
  - **Explicit `null` on optional fields** (`bio`, `description`, `skills`) clears them (`""` or `[]`).

## Verification Checklist
- Postman collection included at `postman/DevConnect.postman_collection.json`.
- Controller slice tests verified with `./mvnw test`.
- Live PostgreSQL persistence checklist: create, retrieve, list, PUT, PATCH, mixed-case skill search, empty search, owner lookup, duplicate email `409`, unknown ID `404`, and restart persistence.
