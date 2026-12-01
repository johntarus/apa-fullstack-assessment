# APA Full Stack Assessment

<!-- One line: what the system does (fill in once the task is given). -->

| Layer    | Tech                                                              |
|----------|-------------------------------------------------------------------|
| Backend  | Java 21, Spring Boot 4, Spring Data JPA, H2, Bean Validation      |
| Frontend | Vue 3, Vue Router, Tailwind CSS, Vite, vite-plugin-pwa, Dexie     |
| AI       | Claude Code, guided by [CLAUDE.md](CLAUDE.md); notes in [docs/AI_USAGE.md](docs/AI_USAGE.md) |

## Run locally

**Backend** (http://localhost:8080)
```bash
cd backend
./mvnw spring-boot:run
```
Swagger UI: http://localhost:8080/swagger-ui.html (OpenAPI spec: `/v3/api-docs`)
Actuator: http://localhost:8080/actuator/health
H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:appdb`, user `sa`, no password)

**Frontend** (Node 26, see `.nvmrc`)
```bash
cd frontend
cp .env.example .env
npm install
npm run dev                          # http://localhost:5173
npm run build && npm run preview     # PWA / offline mode: http://localhost:4173
```

## API

| Method | Endpoint      | Description  |
|--------|---------------|--------------|
| GET    | `/api/health` | Health check |
<!-- Add endpoints here -->

Errors use one consistent shape:
```json
{ "timestamp": "...", "status": 400, "error": "Bad Request", "message": "Validation failed", "path": "/api/...", "fieldErrors": { "field": "message" } }
```

## Design decisions

### Backend
- Layered structure: `controller` -> `service` -> `repository`, with DTOs at the API boundary.
- Business rules live in the domain/service layer; `GlobalExceptionHandler` maps them to HTTP status codes (400 / 404 / 409 / 500).

### PWA and offline
- **App shell** is precached by the service worker, so the app loads offline.
- **Reads**: `GET /api/*` use a NetworkFirst cache (5s timeout, 1 day max), so the last loaded data shows offline.
- **Writes**: when offline, or when a request gets no response, the change is queued in an IndexedDB **outbox** (Dexie) and synced on reconnect, on app start and every 30s.
- **Idempotency key**: each queued write gets a client-generated UUID sent as `Idempotency-Key`, so retries never create duplicates.

## What I'd do next
<!-- e.g. auth (JWT), Background Sync API, conflict handling, pagination, e2e tests -->
