# CLAUDE.md

## 1. Project Context

This is a 45-minute full-stack software engineering practical assessment.

The project is a pre-scaffolded monorepo containing:

- `backend/`: Spring Boot REST API.
- `frontend/`: Vue 3 Progressive Web Application.
- `docs/`: Project documentation.

The actual business requirements will be provided at the beginning of the assessment.

**Primary objective: Deliver a working, maintainable solution that satisfies the business requirements within the available time.**

Prefer simple, explainable solutions over unnecessary abstractions or overengineering.

The developer must understand and be able to explain all implemented functionality and technical decisions during the interview.

## 2. Technology Stack

### Backend
- Java 21
- Spring Boot 4
- Spring Data JPA
- H2 in-memory database
- Bean Validation
- Lombok
- Spring Boot Actuator

Base package: `com.apa.assessment`

### Frontend
- Vue 3 Composition API (`<script setup>`)
- JavaScript (no TypeScript)
- Vue Router
- Tailwind CSS v4
- Axios
- Dexie (IndexedDB)
- lucide-vue-next
- vite-plugin-pwa

Node.js 26.

This list is a summary, not the source of truth. Confirm versions and available
dependencies against `backend/pom.xml` and `frontend/package.json` before
relying on any library or annotation. Never use a dependency that is not
already declared there.

## 3. Commands

### Backend

```bash
cd backend
./mvnw spring-boot:run
./mvnw test
```

Backend runs on port 8080.

### Frontend

```bash
cd frontend
npm run dev
npm run build
npm run preview
```

Frontend development server: `http://localhost:5173`

Preview server: `http://localhost:4173`

The PWA service worker is tested using the production build and preview server, not the development server.

## 4. Critical Working Rules

1. Inspect the existing project before making changes.
2. Never regenerate or replace the existing project structure.
3. Reuse the existing boilerplate and configuration.
4. Make focused changes directly related to the assessment requirements.
5. Do not implement features that were not requested.
6. Do not introduce additional dependencies without explicit approval.
7. Do not introduce unnecessary design patterns or abstractions.
8. Keep the application runnable throughout development.
9. Do not modify unrelated files.
10. Do not run Git commands on your own initiative. Run `git add`, `git commit`
    or `git push` only when explicitly instructed in the moment, and never
    `git init`, `git reset`, `git checkout` or any history-rewriting command.
    The developer manages Git.
11. Do not execute destructive commands without explicit approval.
12. Never claim code works unless the relevant verification has been performed.

Work efficiently without sacrificing correctness.

## 5. Assessment Requirements Workflow

When the actual business requirements are provided:

### Phase 1: Understand the business problem

Read `ASSESSMENT.md` if it exists.

Identify:

- The business problem being solved.
- Main actors and their responsibilities.
- Core business entities and relationships.
- Required business workflows.
- Business rules and validation requirements.
- Required API endpoints.
- Required frontend views and interactions.
- Technical constraints and assessment expectations.

Identify ambiguities and ask only essential clarification questions.

Do not assume the assessment will involve claims, policies, customers or any previously practised domain.

### Phase 2: Propose the implementation

Before editing files, present a short plan of **10 lines maximum** covering:

1. Domain entities and their relationships.
2. API endpoints.
3. Frontend views.

List any business rule that needs confirmation. Then wait for a go-ahead,
which will usually be immediate.

Do not expand the plan beyond 10 lines, do not include code in it, and do not
restate this file's conventions back to the developer. Time spent planning is
time taken from implementation.

### Phase 3: Implement incrementally

Implement one logical feature at a time.

Use a practical order:

1. Domain entities and business rules.
2. DTOs and validation.
3. Repositories.
4. Services and transaction management.
5. Controllers and exception handling.
6. Frontend views and components.
7. API integration.
8. Essential tests.
9. Responsive styling and PWA enhancements.

Adjust the order when a complete vertical slice can be delivered sooner.

A vertical slice means implementing a complete business workflow from the frontend through the API to database persistence.

Prioritise working functionality over creating many incomplete components.

## 6. Backend Conventions

Use a simple layered architecture:

`Controller → Service → Repository → Database`

Package structure:

- `controller`
- `service`
- `repository`
- `entity`
- `dto`
- `enums`
- `exception`
- `config`

### General rules

- Controllers handle HTTP requests and responses.
- Services contain business logic and transaction boundaries.
- Repositories handle persistence using Spring Data JPA.
- Use constructor injection with `final` dependency fields. Never use field
  injection: do not put `@Autowired` on a field or on a setter. Prefer Lombok's
  `@RequiredArgsConstructor` over a hand-written constructor. A Spring bean with
  a single constructor needs no `@Autowired` annotation at all.
- Use DTOs for request and response payloads.
- Prefer Java records for simple DTOs.
- Apply Bean Validation to incoming requests.
- Never expose JPA entities directly from controllers.
- Use UUID identifiers unless requirements justify otherwise.
- Store enums using `EnumType.STRING`.
- Enforce business invariants on the backend.
- Use `@Transactional` where appropriate.
- Keep transactions short.
- Use database constraints for important uniqueness requirements.

### Lombok

Use Lombok to remove boilerplate rather than writing it by hand.

- `@RequiredArgsConstructor` on controllers and services, with `final`
  dependency fields. This is the preferred form of constructor injection.
- `@Getter` and `@Setter` on entities and other mutable classes instead of
  hand-written accessors.
- `@Builder` where an object has many optional fields.
- `@Slf4j` instead of declaring a logger field by hand.
- Do not use `@Data` or `@EqualsAndHashCode` on JPA entities. The generated
  `equals` and `hashCode` touch lazy associations and break entity identity
  across persistence states. Use `@Getter` and `@Setter` on entities.
- Java records remain preferred for simple DTOs, and records need no Lombok.

### REST conventions

- Use plural resource names, e.g. `/api/orders`.
- Use appropriate HTTP methods.
- Use `201 Created` for successful resource creation.
- Use `200 OK` for successful retrieval and updates.
- Use `204 No Content` where appropriate.
- Use `400 Bad Request` for invalid input.
- Use `404 Not Found` for missing resources.
- Use `409 Conflict` for business rule violations or concurrency conflicts.

### Exception handling

Use the existing `GlobalExceptionHandler` if one is present in the project.
If none exists, add a single `@RestControllerAdvice` rather than handling
exceptions inside controllers.

Return consistent `ApiError` responses:

```json
{
  "timestamp": "...",
  "status": 400,
  "error": "Bad Request",
  "message": "...",
  "path": "...",
  "fieldErrors": {}
}
```

Use appropriate custom exceptions such as:

- `ResourceNotFoundException`
- `BusinessRuleException`

Do not implement repetitive exception handling inside individual controllers.

### API documentation

Only if springdoc-openapi is already declared in `pom.xml`, annotate with:

- `@Tag` on controllers.
- `@Operation(summary = "...")` on endpoints.

If springdoc is not a declared dependency, do not add these annotations and do
not add the dependency. They will not compile and documentation is not a
graded requirement.

Swagger UI, when available: `/swagger-ui.html`

### Testing

- Use JUnit 5 and Mockito.
- Write focused service tests for important business rules.
- Test successful operations and important failure scenarios.
- Do not waste time testing trivial getters and setters.

## 7. Frontend Conventions

Use the existing project structure:

- `views/`: Page-level components.
- `components/`: Reusable UI components.
- `services/`: API communication.
- `database/`: Dexie database configuration.
- `router/`: Vue Router configuration.

Check which of these directories and modules actually exist before importing
from them.

### General rules

- Use Vue 3 Composition API with `<script setup>`.
- Use plain JavaScript.
- Keep components focused and readable.
- Keep API calls inside service modules.
- All HTTP requests must use `services/apiClient.js`.
- Use the configured `VITE_API_URL`.
- Do not make direct Axios calls inside Vue components.
- Handle loading, success, empty and error states.
- Display meaningful backend error messages.
- Use Tailwind utility classes.
- Design mobile-first and ensure responsiveness.
- Reuse existing application styling and layout.
- Add new pages to the router and navigation where appropriate.

### API error handling

Use the backend error response:

- `err.response.data.message`
- `err.response.data.fieldErrors`

Distinguish backend validation errors from network failures.

Do not show raw technical exceptions to users.

## 8. Offline and PWA Conventions

**Gate: implement offline write support ONLY if the assessment requirements
explicitly call for offline capability. Otherwise ignore the rest of this
section entirely and treat the app as online-only.**

The existing service worker precaches the application shell. That is
sufficient for the installability and offline-shell expectations of a PWA, and
needs no further work.

The remainder of this section is reference material for the case where offline
data capture is actually required.

### Reads

Use the existing Workbox `NetworkFirst` strategy for appropriate `GET /api/` requests.

### Writes

Use Dexie and an outbox for pending operations.

When offline or when a request fails without receiving a response:

1. Save the operation locally.
2. Assign `status: 'PENDING_SYNC'`.
3. Generate an `idempotencyKey` using `crypto.randomUUID()`.
4. Preserve the key for subsequent retries.

### Synchronisation

Use the existing `syncService` if present.

Trigger synchronisation:

- When the application starts.
- When the browser fires the `online` event.
- Every 30 seconds, if implemented.

Use an `isSyncing` lock to prevent simultaneous synchronisation.

Handle results as follows:

- Success: update local state and remove the processed outbox operation.
- 4xx: mark the operation as `FAILED` and retain it for inspection.
- No response or 5xx: stop and retry later.

Keep server-confirmed records distinguishable from locally pending records.

### Idempotency

- Send idempotency keys using the `Idempotency-Key` HTTP header.
- Generate the key once per business operation.
- Reuse the same key when retrying.
- Backend create endpoints should support idempotency where duplicate operations would cause problems.
- Use database uniqueness constraints to protect against duplicate business records where appropriate.

Do not introduce Background Sync API, CRDTs or complicated conflict resolution unless explicitly required.

### Important

`navigator.onLine` is only a connectivity hint. It does not guarantee that the backend is reachable.

Do not assume a failed request is necessarily caused by the user being offline.

## 9. Code Quality and Security

- Validate incoming data on the backend.
- Never trust frontend validation alone.
- Avoid hardcoded secrets and credentials.
- Never expose passwords, tokens or private credentials.
- Do not log confidential or unnecessary personal information.
- Keep configuration environment-aware.
- Do not introduce authentication or role-based access control unless required.
- Avoid unnecessary database queries.
- Protect important business operations against duplicate processing.
- Do not expose sensitive Actuator information publicly.

## 10. AI-Assisted Development Rules

Claude Code is an implementation assistant during the assessment.

### Before modifying files

- Inspect relevant existing files.
- Understand existing implementations.
- Identify the smallest set of files requiring changes.
- Explain the intended implementation briefly.

### During implementation

- Make focused changes.
- Reuse existing classes and configurations.
- Prefer editing existing files over creating unnecessary alternatives.
- Avoid duplicating business logic.
- Avoid unnecessary interfaces, factories, strategies and abstractions.
- Do not silently change the architecture.
- Do not install dependencies without approval.
- Do not modify unrelated files.
- Never invent an import. If a class, module or helper is referenced in this
  file but does not exist in the project, say so instead of writing code that
  assumes it.

### After implementation

Briefly report:

1. What was implemented.
2. Which files were created or modified.
3. Important technical decisions.
4. Tests or builds executed.
5. Any remaining issues or limitations.

Keep explanations concise because the assessment is time-limited.

## 11. Assessment Time Management

The assessment is limited to 45 minutes.

Prioritise:

1. Understanding the business requirements.
2. Implementing the main business workflow.
3. Making the essential API endpoints work.
4. Connecting the frontend to the backend.
5. Persisting data correctly.
6. Implementing essential validation and error handling.
7. Testing the main workflow.
8. Improving responsive styling and PWA functionality if time permits.

### Time management rules

- Do not spend time recreating existing infrastructure.
- Do not implement authentication unless requested.
- Do not implement advanced offline synchronisation unless requested.
- Do not overengineer.
- Do not sacrifice a working end-to-end feature for architectural perfection.
- Maintain a runnable application.
- Prioritise the main happy path before optional enhancements.
- If time is running out, focus on delivering a complete working workflow.

## 12. Assessment Data and Confidentiality

- Only use assessment information necessary for implementation.
- Never request or expose passwords, access tokens or private credentials.
- Never commit secrets or environment-specific credentials.
- Do not send confidential company information to external services without authorisation.
- Do not modify files outside this project.
- Do not execute destructive commands without explicit approval.
- Treat assessment materials as confidential where instructed by the interviewer.

## 13. Definition of Done

The assessment solution should:

- Satisfy the essential business requirements.
- Implement the main business workflow.
- Persist data through the backend.
- Provide a functional frontend.
- Validate incoming data.
- Handle important errors correctly.
- Build successfully.
- Have its essential workflow verified.

**Final principle: Build the simplest complete solution that correctly solves the business problem. Keep the developer in control of decisions and ensure all implemented code is understandable and explainable during the interview.**