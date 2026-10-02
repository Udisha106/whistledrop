# WhistleDrop

Anonymous reporting backend. Reporters submit without an account and track progress with a case code. Moderators review reports but can never identify who sent them.

**Stack:** Java 21, Spring Boot 4, Spring Security (JWT), Spring Data JPA, PostgreSQL 16, Flyway, springdoc (Swagger), Docker.

## Setup

Prerequisites: Docker Desktop (for the quick start), plus JDK 21 if you want to run without Docker.

### Quickest way (runs database and app together)

```bash
git clone https://github.com/Udisha106/whistledrop.git
cd whistledrop
docker compose up -d --build
```

Then open http://localhost:8080/swagger-ui.html. Default admin for local use: `admin@whistledrop.local` / `ChangeMe-Dev-123` (override with the environment variables below).

Stop everything with `docker compose down`.

### Running from source

```bash
docker compose up -d db       # starts only PostgreSQL on port 5432
```

Set these environment variables, then run the app:

| Variable | Purpose | Default |
|---|---|---|
| `SEED_MODERATOR_EMAIL` | Bootstrap admin email | none (no admin created) |
| `SEED_MODERATOR_PASSWORD` | Bootstrap admin password | none |
| `JWT_SECRET` | JWT signing secret, 32+ characters | dev placeholder (change in production) |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Database connection | local Docker values |

```bash
# macOS/Linux
SEED_MODERATOR_EMAIL=admin@whistledrop.local SEED_MODERATOR_PASSWORD=ChangeMe-Dev-123 ./mvnw spring-boot:run
# Windows PowerShell
$env:SEED_MODERATOR_EMAIL="admin@whistledrop.local"; $env:SEED_MODERATOR_PASSWORD="ChangeMe-Dev-123"; .\mvnw.cmd spring-boot:run
```

Swagger UI: http://localhost:8080/swagger-ui.html

Tests: `./mvnw test` (the database must be running).

## API endpoints

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/api/reports` | Public | Submit a report, returns the case code once |
| POST | `/api/reports/track` | Public | Check status and updates with a case code |
| POST | `/api/auth/login` | Public | Moderator login, returns JWT |
| GET | `/api/moderator/reports` | Moderator | List; filters `category`, `status`, `search`, `page`, `size` |
| GET | `/api/moderator/reports/{id}` | Moderator | View one report |
| PATCH | `/api/moderator/reports/{id}/status` | Moderator | Change status with a short message |
| POST | `/api/moderator/reports/{id}/updates` | Moderator | Add a status update |
| POST | `/api/admin/moderators` | Admin | Create a moderator account |

Workflow: `SUBMITTED -> UNDER_REVIEW -> RESOLVED | DISMISSED`. RESOLVED and DISMISSED are final: no further status changes or updates.

Status codes: 201 created, 200 ok, 400 validation, 401 unauthenticated, 403 wrong role, 404 unknown case code or id, 409 invalid transition or duplicate, 429 rate limited.

## Example requests

Submit:
```bash
curl -X POST http://localhost:8080/api/reports -H "Content-Type: application/json" \
  -d '{"category":"SECURITY","description":"Unbadged visitors enter the server room daily.","evidenceUrl":"https://example.com/photo"}'
```
```json
{"caseCode":"WD-XXXX-XXXX-XXXX-XXXX","status":"SUBMITTED","message":"Save this case code now. It cannot be recovered or shown again."}
```

Track:
```bash
curl -X POST http://localhost:8080/api/reports/track -H "Content-Type: application/json" \
  -d '{"caseCode":"WD-XXXX-XXXX-XXXX-XXXX"}'
```
```json
{"category":"SECURITY","status":"UNDER_REVIEW","submittedAt":"2026-10-03T00:00:00Z","lastUpdatedAt":"2026-10-03T00:00:00Z",
 "updates":[{"status":"UNDER_REVIEW","message":"We have started reviewing your report.","createdAt":"2026-10-03T00:00:00Z"}]}
```

Moderator login:
```bash
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"admin@whistledrop.local","password":"ChangeMe-Dev-123"}'
```
```json
{"token":"eyJ...","tokenType":"Bearer","expiresInMinutes":60}
```

Change status (moderator):
```bash
curl -X PATCH http://localhost:8080/api/moderator/reports/{id}/status \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"status":"UNDER_REVIEW","message":"We have started reviewing your report."}'
```

Invalid transition returns `409`:
```json
{"status":409,"error":"Conflict","message":"Cannot change status from UNDER_REVIEW to SUBMITTED","fieldErrors":null,"timestamp":"..."}
```

Wrong case code returns `404`:
```json
{"status":404,"error":"Not Found","message":"No report found for the given case code","fieldErrors":null,"timestamp":"..."}
```

## How anonymity is maintained

- **No reporter data exists.** There is no reporter table, and the reports table has no IP, user agent, or contact columns.
- **Case codes are secrets.** 80 bits from `SecureRandom`. Only the SHA-256 hash is stored, so a database leak does not reveal usable codes. The plain code is shown once.
- **Moderators cannot link reports to people.** Moderator responses never include the case code or its hash.
- **Code travels in the request body**, not the URL, so it stays out of access logs and browser history.
- **Coarse timestamps.** Report and update times are truncated to the hour, so moderators cannot match a report to a person by when it was submitted.
- **Identical errors.** Malformed and unknown codes both return the same 404. Wrong email and wrong password both return the same 401, with timing equalised.
- **No request logging** of bodies or client addresses. Rate limiting keeps the address only in memory, briefly, as a counter key.
- **Rate limits** (per minute per client): 10 lookups, 5 logins, 10 submissions. Over the limit returns 429.
- **Security details:** stateless JWT auth, bcrypt password hashes, role checks (MODERATOR, ADMIN), generic error bodies with no stack traces.

## Assumptions and design decisions

- Moderators see all reports; there is no assignment. An admin creates moderator accounts, and there is no public signup.
- The first admin is seeded from environment variables.
- Behind a reverse proxy, the client address may be the proxy's. Configure forwarded headers for per-client limits in production.
- Rate limiting is in memory, so it resets on restart and is per instance.
- Timestamps are rounded down to the hour to reduce timing correlation between a reporter and a report. As a result, reports from the same hour have equal timestamps and their order within that hour is not guaranteed.
- The JVM runs in UTC to avoid a legacy timezone name (`Asia/Calcutta`) that PostgreSQL rejects.
- Description is searchable by moderators with a simple case-insensitive match.
- The default credentials and secrets in `docker-compose.yml` are for local development only. Set real values through environment variables for any shared deployment.