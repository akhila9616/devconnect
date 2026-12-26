# Film Festival Submission Portal — Lab 02

Spring Boot REST API for the **FilmmakerProfile** and **FilmEntry** modules using DTO boundaries, layered services, Spring Data JPA, and PostgreSQL.

## Scope
Strictly backend per the Lab 02 specification (no frontend, authentication, pagination, or global error handler).

## Project Structure
```text
lab-2/
├── .env.example
├── .gitignore
├── pom.xml
├── mvnw / mvnw.cmd
├── postman/
│   └── FilmFestivalSubmissionPortal.postman_collection.json
└── src/
    ├── main/
    │   ├── java/edu/sst/filmfestivalsubmissionportal/
    │   │   ├── FilmFestivalSubmissionPortalApplication.java
    │   │   ├── controller/
    │   │   │   ├── FilmmakerProfileController.java
    │   │   │   └── FilmEntryController.java
    │   │   ├── dto/
    │   │   │   ├── FilmmakerProfileCreateRequest.java
    │   │   │   ├── FilmmakerProfileReplaceRequest.java
    │   │   │   ├── FilmmakerProfilePatchRequest.java
    │   │   │   ├── FilmmakerProfileResponse.java
    │   │   │   ├── FilmEntryCreateRequest.java
    │   │   │   ├── FilmEntryReplaceRequest.java
    │   │   │   ├── FilmEntryPatchRequest.java
    │   │   │   └── FilmEntryResponse.java
    │   │   ├── entity/
    │   │   │   ├── FilmmakerProfile.java
    │   │   │   └── FilmEntry.java
    │   │   ├── exception/
    │   │   │   ├── BadRequestException.java
    │   │   │   ├── DuplicateEmailException.java
    │   │   │   └── ResourceNotFoundException.java
    │   │   ├── repository/
    │   │   │   ├── FilmmakerProfileRepository.java
    │   │   │   └── FilmEntryRepository.java
    │   │   └── service/
    │   │       ├── FilmmakerProfileService.java
    │   │       └── FilmEntryService.java
    │   └── resources/
    │       └── application.properties
    └── test/java/edu/sst/filmfestivalsubmissionportal/
```

## Database & Setup (PostgreSQL)
Configure PostgreSQL using environment variables (never commit real passwords):

```bash
createdb film_festival_portal

export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home
export DB_URL=jdbc:postgresql://localhost:5432/film_festival_portal
export DB_USERNAME=<your_postgres_user>
export DB_PASSWORD=""
# Optional if port 8080 is in use:
# export SERVER_PORT=8081
```

## Run & Test
```bash
cd lab-2
./mvnw test
./mvnw spring-boot:run
```

## API Endpoints

### FilmmakerProfileController (`/api/profiles`)
| HTTP | Endpoint | Java Method | Status Codes |
|---|---|---|---|
| `POST` | `/api/profiles` | `create` | `201`, `400`, `409` |
| `GET` | `/api/profiles` | `findAll` | `200` |
| `GET` | `/api/profiles/{id}` | `findById` | `200`, `404` |
| `PUT` | `/api/profiles/{id}` | `replace` | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/profiles/{id}` | `patch` | `200`, `400`, `404`, `409` |
| `GET` | `/api/profiles/search?tag=documentary` | `searchByTag` | `200`, `400` |

### FilmEntryController (`/api/listings`)
| HTTP | Endpoint | Java Method | Status Codes |
|---|---|---|---|
| `POST` | `/api/listings` | `create` | `201`, `400`, `404` |
| `GET` | `/api/listings` | `findAll` | `200` |
| `GET` | `/api/listings/{id}` | `findById` | `200`, `404` |
| `PUT` | `/api/listings/{id}` | `replace` | `200`, `400`, `404` |
| `PATCH` | `/api/listings/{id}` | `patch` | `200`, `400`, `404` |
| `GET` | `/api/listings/search?tag=short-film` | `searchByTag` | `200`, `400` |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | `200`, `404` |

## Repositories
- `FilmmakerProfileRepository` extends `JpaRepository<FilmmakerProfile, Long>`
  - `findByEmailIgnoreCase(String email)`
  - `findDistinctByTag(@Param("tag") String tag)` — case-insensitive complete-tag JPQL query returning `DISTINCT` records
- `FilmEntryRepository` extends `JpaRepository<FilmEntry, Long>`
  - `findDistinctByTag(@Param("tag") String tag)` — case-insensitive complete-tag JPQL query returning `DISTINCT` records
  - `findByOwner_Id(Long ownerId)` — owner lookup (service verifies profile exists first)

## DTO Design & PATCH Explicit `null` Policy
- Entities never leave the service/persistence layer; controllers accept `*CreateRequest` / `*ReplaceRequest` / `*PatchRequest` and return `*Response`.
- Generated IDs are server-controlled and preserved on `PUT` / `PATCH`.
- `FilmEntryResponse` exposes bounded owner fields (`ownerId`, `ownerName`) to avoid nested entity graphs.
- **PUT** replaces the full editable state.
- **PATCH** tracks field presence via setter flags:
  - **Omitted fields** remain unchanged.
  - **Explicit `null` on required fields** (`name`, `email`, `title`, `ownerId`) returns `400 Bad Request`.
  - **Explicit `null` on optional fields** (`bio`, `synopsis`, `tags`) clears them (`""` or `[]`).

## Sample Walkthrough (Mira Sen & Night Market)

**1. Create Mira Sen (`POST /api/profiles`)**
```json
{
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "tags": ["documentary"]
}
```
Response `201 Created`:
```json
{
  "id": 1,
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "tags": ["documentary"]
}
```

**2. Create Night Market (`POST /api/listings`)**
```json
{
  "title": "Night Market",
  "synopsis": "Short documentary about an evening market",
  "tags": ["short-film"],
  "ownerId": 1
}
```
Response `201 Created`:
```json
{
  "id": 1,
  "title": "Night Market",
  "synopsis": "Short documentary about an evening market",
  "tags": ["short-film"],
  "ownerId": 1,
  "ownerName": "Mira Sen"
}
```

**3. Lookup**
- `GET /api/profiles/search?tag=DoCuMeNtArY` → returns `[Mira Sen]`
- `GET /api/listings/search?tag=Short-Film` → returns `[Night Market]`
- `GET /api/listings/by-owner/1` → returns `[Night Market]`

**4. Partial Update (`PATCH /api/profiles/1`)**
```json
{
  "bio": "Updated bio only"
}
```
Preserves `name`, `email`, and `tags`.

## Verification
- Automated tests: `./mvnw test` (service unit tests + MockMvc controller tests).
- Postman collection: `postman/FilmFestivalSubmissionPortal.postman_collection.json` covering CRUD, PUT, PATCH, explicit `null`, mixed-case tag search, empty search `[]`, owner lookup, duplicate email `409`, invalid input `400`, and missing record/owner `404`.
- Confirm restart persistence against PostgreSQL after creating Mira Sen and Night Market.
