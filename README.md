# APA Full Stack Assessment

A URL shortener: paste a long URL, get a short link back, and click it to be redirected to the original URL.

| Layer    | Tech                                                              |
|----------|-------------------------------------------------------------------|
| Backend  | Java 21, Spring Boot 4, Spring Data JPA, H2, Bean Validation, Lombok |
| Frontend | Vue 3, Vue Router, Tailwind CSS, Vite, vite-plugin-pwa            |
| AI       | Claude Code, guided by [CLAUDE.md](CLAUDE.md); notes in [docs/AI_USAGE.md](docs/AI_USAGE.md) |

## Run locally

**Backend** (http://localhost:8080)
```bash
cd backend
./mvnw spring-boot:run
./mvnw test                          # service + validation tests
```
Swagger UI: http://localhost:8080/swagger-ui.html (OpenAPI spec: `/v3/api-docs`)
Actuator: http://localhost:8080/actuator/health
H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:assessment_db`, user `sa`, no password)

The database is in-memory, so all links are lost when the backend restarts.

**Frontend** (Node 26, see `.nvmrc`)
```bash
cd frontend
cp .env.example .env
npm install
npm run dev                          # http://localhost:5173
npm run build && npm run preview     # production build / PWA: http://localhost:4173
```

## Using the app

1. Open http://localhost:5173 and paste a URL starting with `http://` or `https://`.
2. Click **Shorten**. The short link (e.g. `http://localhost:8080/r/aB3xY9`) appears with a **Copy** button.
3. Click any short link to be redirected to the original URL.
4. Use **Look up a short link** to find a link by its code or full short URL.

## API

| Method | Endpoint            | Description                                                        | Responses     |
|--------|---------------------|--------------------------------------------------------------------|---------------|
| POST   | `/api/urls`         | Shorten a URL. Body: `{ "originalUrl": "https://..." }`             | 201, 200, 400 |
| GET    | `/api/urls`         | List all short links, newest first                                 | 200           |
| GET    | `/api/urls/{code}`  | Get one short link by its code                                     | 200, 404      |
| GET    | `/r/{code}`         | The short link itself: redirects to the original URL              | 302, 404      |
| GET    | `/api/health`       | Health check                                                       | 200           |

`POST /api/urls` returns **201** when a new link is created and **200** when the URL was already shortened (the existing link is returned).

Example response:
```json
{
  "id": "5aa9c9aa-9563-4f17-9be0-7b3cedad0589",
  "originalUrl": "https://example.com/some/long/path?x=1",
  "shortCode": "CIzuni",
  "shortUrl": "http://localhost:8080/r/CIzuni",
  "createdAt": "2026-12-01T09:36:14.675838Z"
}
```

Errors use one consistent shape:
```json
{ "timestamp": "...", "status": 400, "error": "Bad Request", "message": "Validation failed", "path": "/api/urls", "fieldErrors": { "originalUrl": "URL must start with http:// or https:// and contain no spaces" } }
```

## Business rules

- **Valid URLs only:** required, at most 2048 characters, must start with `http://` or `https://`, and contain no spaces. Surrounding spaces are trimmed.
- **Short codes:** 6 random characters (A–Z, a–z, 0–9) from `SecureRandom`, about 56 billion combinations.
- **One link per URL:** submitting the same URL again returns the existing link instead of creating a duplicate.
- **Unknown codes:** return 404, both for the lookup endpoint and for the redirect.

## Design decisions

### Backend
- Layered structure: `controller` -> `service` -> `repository`, with record DTOs at the API boundary; entities are never returned directly.
- **Idempotency through the database, not a client key.** Shortening is naturally idempotent: the URL itself is the key. Unique constraints on `original_url` and `short_code` guarantee no duplicates, even for simultaneous requests.
- **Race handling:** the service checks for an existing URL, then inserts with `saveAndFlush`. If the insert hits a unique constraint, it re-reads the URL: if another request stored it, that link is returned; otherwise it was a code collision and a new code is tried (up to 5 attempts).
- `create` is intentionally not wrapped in one `@Transactional`: each repository call has its own short transaction, so a failed insert does not poison the follow-up read.
- **Redirect at `/r/{code}`**, outside `/api`, so links stay short. It uses **302** (not 301) so browsers don't cache the redirect permanently.
- The short link base URL is configurable via `app.short-url.base-url` in `application.properties`.
- `GlobalExceptionHandler` maps errors to 400 / 404 / 500 with the consistent error body above.

### Frontend
- One view (`ShortenerView.vue`) with the shorten form, lookup by code, and the list of links.
- All HTTP calls go through `services/shortUrlService.js`, which uses the shared `apiClient`.
- Handles loading, empty, success and error states; backend validation messages are shown under the field, and network failures show a "Cannot reach the server" message.

### PWA and offline
- The app shell is precached by the service worker, so the app loads offline, and `GET /api/*` reads use a NetworkFirst cache.
- Creating links requires the backend; offline creation was not part of the requirements, so no outbox is used.

## Tests

- `ShortUrlServiceTest` (Mockito): new link, existing URL, concurrent duplicate, code collision retry, retry limit, lookup by code, redirect lookup, not found.
- `CreateShortUrlRequestValidationTest`: valid and invalid URLs against the validation rules.

