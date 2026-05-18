# Persona Manager API

Spring Boot 3.3 / Java 17 backend for the Persona Manager UI. Implements the
maker/checker workflow with a strict role hierarchy (`READER < MAKER < CHECKER`),
4-eyes enforcement, and an auto-approve path for `READER`.

## Prerequisites

- JDK 17
- Maven 3.9+
- Oracle Database 19c / 21c XE (or use the embedded `dev-h2` profile for a
  quick local run without Oracle)

## Project layout

```
src/main/java/com/acme/personamanager/
  domain/        JPA entities + enums
  repo/          Spring Data repositories
  service/       Persona / Instruction / Enrollment services + CurrentUser
  web/           REST controllers
  web/dto/       Request + response records
  web/error/     Exceptions + global handler
  config/        CORS config
  seed/          Demo data seeder
src/main/resources/
  application.yml
  db/migration/V1__schema.sql
```

## Authentication

The API expects an `X-User-Id` header. The `CurrentUser` request-scoped bean
resolves that header against the `USERS` table; missing/unknown IDs return 403.

Demo seed users (created on first run):

| ID  | Name           | Role     |
|-----|----------------|----------|
| u1  | Ada Admin      | admin    |
| u2  | Chris Checker  | checker  |
| u3  | Eshan Maker    | maker    |
| u4  | Rita Reader    | reader   |

Example:

```bash
curl -H "X-User-Id: u1" http://localhost:8080/api/personas
```

## Oracle setup

Connect as a privileged user in SQL Developer and create the schema:

```sql
CREATE USER persona IDENTIFIED BY persona;
GRANT CONNECT, RESOURCE TO persona;
GRANT UNLIMITED TABLESPACE TO persona;
```

Default connection string (override via env vars):

```
jdbc:oracle:thin:@//localhost:1521/XEPDB1
```

Environment variables:

| Variable          | Default                                          |
|-------------------|--------------------------------------------------|
| `DB_URL`          | `jdbc:oracle:thin:@//localhost:1521/XEPDB1`      |
| `DB_USERNAME`     | `persona`                                        |
| `DB_PASSWORD`     | `persona`                                        |
| `CORS_ORIGINS`    | `http://localhost:4200`                          |

Flyway runs `V1__schema.sql` automatically on startup. Hibernate is configured
with `ddl-auto=validate` so the JPA mapping is checked against the DDL.

## Running

```bash
# Oracle (default profile)
mvn spring-boot:run

# Or H2 in-memory for a quick smoke test
mvn spring-boot:run -Dspring-boot.run.profiles=dev-h2
```

The server starts on `http://localhost:8080`.

## REST endpoints

### Users
- `GET    /api/users/me` — current user from `X-User-Id`
- `GET    /api/users` — list all
- `GET    /api/users/{id}`

### Personas
- `GET    /api/personas` — personas the current user can see
- `GET    /api/personas/all` — full catalog
- `GET    /api/personas/{id}`
- `POST   /api/personas` *(admin)*
- `PUT    /api/personas/{id}` *(admin)*
- `DELETE /api/personas/{id}` *(admin; cascades instructions/enrollments/audit)*

### Instructions (maker-checker)
- `GET    /api/personas/{personaId}/instructions`
- `POST   /api/personas/{personaId}/instructions` — propose CREATE
- `PUT    /api/instructions/{instructionId}` — propose UPDATE
- `DELETE /api/instructions/{instructionId}` — propose DELETE
- `GET    /api/personas/{personaId}/changes?status=PENDING|APPROVED|REJECTED`
- `GET    /api/personas/{personaId}/changes/pending-count`

### Approvals (4-eyes enforced; list excludes own items)
- `GET    /api/approvals/changes`
- `POST   /api/approvals/changes/{auditId}/approve`
- `POST   /api/approvals/changes/{auditId}/reject`
- `GET    /api/approvals/access`
- `POST   /api/approvals/access/{requestId}/approve`
- `POST   /api/approvals/access/{requestId}/reject`

### Enrollments
- `GET    /api/personas/{personaId}/members`
- `GET    /api/personas/{personaId}/access/me`
- `POST   /api/personas/{personaId}/access/request` — READER auto-approves
- `DELETE /api/enrollments/{enrollmentId}` *(admin)*
- `PUT    /api/personas/{personaId}/members/{userId}?role=...` *(admin)*

## Defense-in-depth notes

The 4-eyes rule is enforced at three layers:

1. **Backend list filter** — approval queries use
   `findByStatusAndProposedByNotOrderByProposedAtDesc` /
   `findByStatusAndUserIdNotOrderByCreatedAtDesc` so a user never sees their own
   items in their approval inbox.
2. **Endpoint guard** — `approveChange` / `approveRequest` / `rejectChange` /
   `rejectRequest` re-check `proposedBy != currentUser.id()` and throw 403.
3. **UI guard** — the Angular UI mirrors the same filter.

Role checks use `PersonaRole.isAtLeast(...)` so any future role added between
the existing tiers slots in cleanly.

## Building

```bash
mvn clean package
java -jar target/persona-manager-api-0.1.0.jar
```
