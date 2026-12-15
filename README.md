# DevConnect – Group B

Spring Boot REST API for the **Developer** and **Project** modules.
Layered structure (kept from the Group B starter): `controller` → `service` (interface + `Impl`) → `mapper` → `repository` → `model`, with request/response DTOs in `dto`.

## Setup

**Requirements:** Java 17+, PostgreSQL (running on `localhost:5432`).

1. Create the database user and database (in `psql` as the `postgres` superuser):
   ```sql
   CREATE USER devconnect_b WITH PASSWORD 'choose-a-password';
   CREATE DATABASE "devconnectB" OWNER devconnect_b;
   ```
2. Credentials are **not** stored in the repository. `application.properties` reads them from environment variables:
   ```bash
   export DB_USERNAME=devconnect_b
   export DB_PASSWORD='choose-a-password'
   ```
3. Run the application (tables are created automatically, `ddl-auto=update`):
   ```bash
   ./mvnw spring-boot:run
   ```
   Check: `GET http://localhost:8080/health` → `Devconnect backend is LIVE and HEALTHY!!!`

`./mvnw test` also needs the two environment variables, because `contextLoads` starts the full application.

## Endpoints

Base URL: `http://localhost:8080/api/v1`

| Method | Route | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/developers` | `CreateDeveloperRequestDTO` | 201 + `Location` | 400, 409 |
| GET | `/developers` | – | 200 list / 204 empty | |
| GET | `/developers/{id}` | – | 200 | 404 |
| PUT | `/developers/{id}` | `UpdateDeveloperRequestDTO` | 200 | 400, 404, 409 |
| PATCH | `/developers/{id}` | `PatchDeveloperRequestDTO` | 200 | 400, 404, 409 |
| GET | `/developers/search?skill={name}` | – | 200 list / 204 none | 400 |
| GET | `/developers/{id}/projects` | – | 200 list / 204 none | 404 |
| POST | `/projects` | `CreateProjectRequestDTO` | 201 + `Location` | 400, 404 (owner), 409 |
| GET | `/projects` | – | 200 list / 204 empty | |
| GET | `/projects/{id}` | – | 200 | 404 |
| PUT | `/projects/{id}` | `UpdateProjectRequestDTO` | 200 | 400, 404, 409 |
| PATCH | `/projects/{id}` | `PatchProjectRequestDTO` | 200 | 400, 404, 409 |
| GET | `/projects/search?skill={name}` | – | 200 list / 204 none | 400 |

- **Skill search** is case-insensitive and exact on the skill name. Developer search matches the developer's skills; project search matches projects whose **owner or any member** has the skill (projects have no skills of their own in the entity model).
- **Projects by developer** returns the projects the developer **owns** (`Project.owner`).
- **Conflicts (409):** email (case-insensitive) or phone number already used by another developer; a developer already owning a project with the same title (case-insensitive).
- Errors return `{ timestamp, status, error, message, fieldErrors }`.

## Request and response fields

`id`, `createdAt` and `updatedAt` are **server-controlled**: they are only in responses. Unknown fields in a request body are ignored, so a client cannot set them.

### Developer

| Field | Type | Create (POST) | Full update (PUT) | Partial update (PATCH) | In response |
|---|---|---|---|---|---|
| `id` | number | – | – (path) | – (path) | ✓ |
| `name` | string | required, 2–100 chars | required | optional | ✓ |
| `email` | string | required, valid email, unique | required, unique | optional, unique | ✓ |
| `phoneNumber` | string | required, 10–15 digits (optional leading `+`), unique | required, unique | optional, unique | ✓ |
| `bio` | string | required, ≤ 2000 chars | required | optional | ✓ |
| `yearsOfExperience` | number | required, 0–60 | required | optional | ✓ |
| `city` | string | optional | optional – omitted ⇒ cleared | optional – `""` ⇒ cleared | ✓ |
| `gitHubUrl` | string (GitHub username) | optional | optional – omitted ⇒ cleared | optional – `""` ⇒ cleared | ✓ |
| `linkedInUrl` | string | optional, ≤ 255 chars | optional – omitted ⇒ cleared | optional – `""` ⇒ cleared | ✓ |
| `skills` | string[] (skill names) | optional | optional – omitted ⇒ none | optional – replaces list, `[]` ⇒ none | ✓ (sorted names) |
| `createdAt`, `updatedAt` | timestamp | – | – | – | ✓ |

Unknown skill names are created automatically (category `General`); existing skills are matched case-insensitively.

### Project

| Field | Type | Create (POST) | Full update (PUT) | Partial update (PATCH) | In response |
|---|---|---|---|---|---|
| `id` | number | – | – (path) | – (path) | ✓ |
| `title` | string | required, 3–150 chars | required | optional | ✓ |
| `description` | string | required, ≤ 2000 chars | required | optional | ✓ |
| `status` | `OPEN` \| `IN_PROGRESS` \| `COMPLETED` \| `CANCELLED` | optional, default `OPEN` | **required** | optional | ✓ |
| `ownerId` | number | required, developer must exist | required, must exist | optional, must exist (transfers ownership) | ✓ |
| `ownerName` | string | – | – | – | ✓ |
| `memberCount` | number | – | – | – | ✓ |
| `createdAt`, `updatedAt` | timestamp | – | – | – | ✓ |

The owner is returned as `ownerId` + `ownerName`, never as a nested developer object, so responses contain no recursive relationships.

### PUT vs PATCH

- **PUT** replaces the whole resource: all required fields must be sent; optional fields that are omitted, `null` or `""` are cleared.
- **PATCH** changes only the fields that are sent. **Omitted fields stay unchanged.**
- **Explicit `null` in PATCH is treated the same as omitting the field (no change)**, so a required field can never be nulled out. To clear an optional developer field send `""`; to remove all skills send `[]`.
- Create, PUT and PATCH use separate DTOs because their contracts differ (required vs optional fields, `status` default on project create, null/empty semantics on PATCH).

## Checks performed

All checks were run with an API client against a local PostgreSQL database.

### Request checklist

Run in order; `{A}`, `{B}`, `{C}` are the developer ids and `{P}` the project id returned by the create requests.

| # | Request | Body (summary) | Expected |
|---|---|---|---|
| 1 | `POST /developers` | Alice: name, email, phone, bio, city `Pune`, yearsOfExperience 4, skills `["Java","Spring"]` | 201, `Location` header → `{A}` |
| 2 | `POST /developers` | Bob: skills `["React"]` | 201 → `{B}` |
| 3 | `GET /developers/{A}` | – | 200, same fields as created |
| 4 | `GET /developers` | – | 200, list contains `{A}` |
| 5 | `PUT /developers/{A}` | all required fields, new name, skills `["Go","Java"]`, no city/gitHubUrl | 200, fields replaced, `city` and `gitHubUrl` cleared, id unchanged |
| 6 | `PATCH /developers/{A}` | `{"city":"Mumbai"}` | 200, city changed; name, bio, skills unchanged |
| 7 | `PATCH /developers/{A}` | `{"name":null,"city":null}` | 200, nothing changed |
| 8 | `GET /developers/search?skill=go` | – | 200, contains `{A}`, no duplicates |
| 9 | `GET /developers/search?skill=NoSuchSkill` | – | 204 |
| 10 | `POST /projects` | title, description, `ownerId: {A}` | 201, status `OPEN`, `ownerId`/`ownerName` of A → `{P}` |
| 11 | `POST /projects` | `ownerId: {B}`, status `IN_PROGRESS` | 201 |
| 12 | `GET /projects/{P}` | – | 200 |
| 13 | `GET /projects` | – | 200, list contains `{P}` |
| 14 | `PUT /projects/{P}` | new title, description, status `IN_PROGRESS`, `ownerId: {A}` | 200, fields replaced, id unchanged |
| 15 | `PATCH /projects/{P}` | `{"status":"COMPLETED"}` | 200, status changed; title, description unchanged |
| 16 | `GET /projects/search?skill=GO` | – | 200, contains `{P}`, no duplicates |
| 17 | `GET /projects/search?skill=NoSuchSkill` | – | 204 |
| 18 | `GET /developers/{A}/projects` | – | 200, exactly `[{P}]` |
| 19 | `POST /developers` then `GET /developers/{C}/projects` | Carol, no projects | 201, then 204 |
| 20 | `GET /developers/999999999`, `GET /projects/999999999`, `GET /developers/999999999/projects`, `PATCH /developers/999999999` | – | 404 |
| 21 | `POST /developers` | Alice's email in upper case | 409 |
| 22 | `POST /developers` | Alice's phone number | 409 |
| 23 | `PUT /developers/{A}` | Bob's email | 409 |
| 24 | `POST /projects` | same title as `{P}` (different case), `ownerId: {A}` | 409 |
| 25 | `POST /projects` | `ownerId: 999999999` | 404 |
| 26 | `POST /developers` | blank name, invalid email, short phone, negative experience | 400 with `fieldErrors` |
| 27 | Restart the application, repeat 3 and 12 | – | 200, data unchanged (persisted in PostgreSQL) |

### Summary

| Area | Checks | Result |
|---|---|---|
| Developer | create (201 + `Location`), get by id, list, PUT (fields replaced, omitted optional fields cleared, id kept), PATCH (only sent field changes, untouched fields unchanged, explicit `null` ignored) | ✅ |
| Project | create (status defaults to `OPEN`), get by id, list, PUT, PATCH (status only, other fields unchanged) | ✅ |
| Search | matching skill (case-insensitive, no duplicates) and non-matching skill (204) for developers and projects | ✅ |
| Projects by developer | developer with a project (200), developer with no projects (204), unknown developer (404) | ✅ |
| Unknown IDs | developer, project, projects-of-developer, PATCH unknown developer → 404; project with unknown owner → 404 | ✅ |
| Conflicts | duplicate email (also different case), duplicate phone, PUT with another developer's email, duplicate project title for the same owner → 409 | ✅ |
| Validation | invalid body → 400 with per-field messages | ✅ |
| Response JSON | every response has exactly the DTO fields listed above; no nested objects or recursive relationships | ✅ |
| Persistence | records created before several application restarts were still returned unchanged afterwards | ✅ |

## Notes and incomplete work

- **Project members:** the `ProjectMember` entity and relationship exist (from the starter), but there are no endpoints to add or remove members, as they were not part of the required operations. `memberCount` is therefore `0` for projects created through the API, and project skill search currently matches through the owner's skills.
- **Projects by developer** returns owned projects only, not projects where the developer is a member (follows from the point above).
- Bean Validation and global exception handling were not required for this lab; they were added so the API returns consistent 400/404/409 responses.
- Authentication and pagination are not implemented (out of scope for this lab).
