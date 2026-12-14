# DevConnect — Spring Boot REST API (Lab 01)

A Spring Boot + PostgreSQL backend for **DevConnect**, providing RESTful CRUD, skill-based search, and developer-project relationship endpoints for **Developers** and **Projects**.

## Group Details
- **Course:** Spring Boot Course — DevConnect Lab 01
- **Group:** Group C *(update with your team members' names/roll numbers)*

---

## Tech Stack
- **Java:** 17
- **Spring Boot:** 4.1.2 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **Database:** PostgreSQL (`org.postgresql:postgresql`)
- **Build Tool:** Maven (`./mvnw`)

---

## Database & Application Setup

1. **Create PostgreSQL database and user** (matching `src/main/resources/application.properties`):
   ```sql
   CREATE USER devconnect_c WITH PASSWORD 'krsn@';
   CREATE DATABASE devconnectc OWNER devconnect_c;
   GRANT ALL PRIVILEGES ON DATABASE devconnectc TO devconnect_c;
   ```
   *(On PostgreSQL 15+, if needed: `GRANT ALL ON SCHEMA public TO devconnect_c;`)*

2. **Configure environment variables** (do not commit `.env`):
   ```bash
   cp .env.example .env
   ```
   Update `.env` with your local PostgreSQL credentials:
   ```properties
   DB_URL=jdbc:postgresql://localhost:5432/devconnectc
   DB_USERNAME=devconnect_c
   DB_PASSWORD=your_db_password
   ```
   `src/main/resources/application.properties` reads `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` via `spring.config.import=optional:file:.env[.properties]`.

3. **Run the application**:
   ```bash
   ./mvnw spring-boot:run
   ```

---

## API Endpoints

### Health
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/health` | Returns service health message |
| `GET` | `/api/v1/status` | Returns service name, status, version, and timestamp |

### Developers (`/api/v1/developers`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create a new developer | `201`, `400`, `409` |
| `GET` | `/api/v1/developers` | List all developers | `200` |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | `200`, `404` |
| `GET` | `/api/v1/developers/search?skill={skill}&name={name}&count={count}` | Search developers by skill (case-insensitive), optional name filter, optional limit | `200`, `400` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement of a developer profile | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of a developer profile | `200`, `400`, `404`, `409` |

### Projects (`/api/v1/projects`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create a new project | `201`, `400`, `404`, `409` |
| `GET` | `/api/v1/projects` | List all projects | `200` |
| `GET` | `/api/v1/projects/{projectId}` | Get project by ID | `200`, `404` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Search projects by skill (case-insensitive) | `200`, `400` |
| `GET` | `/api/v1/projects/developer/{developerId}` | Get projects owned by or joined by a developer | `200`, `404` |
| `PUT` | `/api/v1/projects/{projectId}` | Full replacement of a project | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{projectId}` | Partial update of a project | `200`, `400`, `404`, `409` |

---

## DTO Contracts & Field Descriptions

Entities (`Developer`, `Project`, `ProjectMember`, `Skill`) are never exposed directly at controller boundaries. Generated IDs and creation/update timestamps are server-controlled.

### Developer DTOs (`dto/developer/`)
- **`DeveloperCreateRequest`** / **`DeveloperReplaceRequest`**:
  - `name` (`String`, required)
  - `phoneNumber` (`String`, required, unique)
  - `email` (`String`, required, valid email, unique)
  - `city` (`String`, required)
  - `bio` (`String`, optional, max 1000 chars)
  - `skills` (`List<String>`, optional — resolved/created in `skills` table)
  - `linkedInUrl` (`String`, optional, unique when non-null)
  - `githubUrl` (`String`, optional, unique when non-null)
  - `yearsOfExperience` (`Double`, optional, `>= 0`)
- **`DeveloperPatchRequest`**:
  - Omitted fields remain unchanged.
  - Explicit `null` on optional fields (`bio`, `linkedInUrl`, `githubUrl`, `yearsOfExperience`) clears them to `null`.
  - Explicit `null` on `skills` clears skills to `[]`.
  - Explicit `null` or blank on required fields (`name`, `phoneNumber`, `email`, `city`) returns `400 Bad Request`.
- **`DeveloperResponse`**:
  - `id`, `name`, `phoneNumber`, `email`, `bio`, `city`, `skills`, `linkedInUrl`, `githubUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`, `ownedProjectIds`, `joinedProjectIds`.

### Project DTOs (`dto/project/`)
- **`ProjectCreateRequest`** / **`ProjectReplaceRequest`**:
  - `projectTitle` (`String`, required)
  - `projectDescription` (`String`, optional, max 1000 chars)
  - `skills` (`List<String>`, optional)
  - `projectOwnerId` (`Long`, required — must reference an existing `Developer`)
  - `gitHubUrl` (`String`, optional, unique when non-null)
  - `members` (`List<ProjectMemberRequest>`, optional — `{ "developerId": Long, "role": "ADMIN" | "MENTOR" | "MEMBER" }`; defaults to `MEMBER`)
- **`ProjectPatchRequest`**:
  - Omitted fields remain unchanged.
  - Explicit `null` on `projectDescription` or `gitHubUrl` clears them to `null`.
  - Explicit `null` on `skills` or `members` clears the collection to `[]`.
  - Explicit `null`/blank on `projectTitle` or `null` on `projectOwnerId` returns `400 Bad Request`.
- **`ProjectResponse`**:
  - `projectId`, `projectTitle`, `projectDescription`, `skills`, `owner` (`DeveloperSummaryResponse`: `id`, `name`, `email`, `city`), `projectCreatedAt`, `gitHubUrl`, `members` (`ProjectMemberResponse`: `developerId`, `developerName`, `role`, `joinedAt`).

---

## Verification & Checks Performed
- **Compilation & JPA/JPQL Validation:** Verified all Java sources compile cleanly (`javac -parameters`) and Hibernate 7 validates all entity mappings and `@Query` JPQL statements against `PostgreSQLDialect`.
- **Live End-to-End API Tests (`http://localhost:8080` + PostgreSQL):**
  - Created developers (`201`), verified duplicate email conflict (`409`), listed all (`200`), fetched by ID (`200`), verified unknown ID (`404`).
  - Searched developers by matching (`200`) and non-matching (`200 []`) skills.
  - Performed `PATCH` (verified omitted fields stayed unchanged and explicit `null` cleared `bio`) and `PUT` (verified full replacement).
  - Created project with owner and member (`201`), verified missing owner (`404`) and duplicate `gitHubUrl` (`409`), listed all (`200`), fetched by ID (`200`), verified unknown ID (`404`).
  - Searched projects by skill (`200` / `[]`) and by developer ID (`200` / `404`).
  - Performed `PATCH` and `PUT` on project, verifying member role updates and full replacement.
- **Postman Collection:** Included at `postman/DevConnect.postman_collection.json`.
