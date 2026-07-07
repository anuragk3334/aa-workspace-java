---
name: build-school-app
description: Build and continue development of the School Attendance Management platform (React UI, Java Spring Boot backend, PostgreSQL database). Reads requirements from tasks.md.

---

# School Attendance Management Platform — Build Playbook

## Requirements source
1. Read `tasks.md` in the project root completely before doing anything.
2. It contains the feature list, data model hints, and a progress tracker.
3. Work ONLY on features marked as pending `[ ]`. Do not redo completed `[x]` items.
4. After completing a feature, update its checkbox in `tasks.md` to `[x]` and add a one-line note of what was built.

## Tech stack (do not deviate without asking)
- **Backend:** Java 17, Spring Boot 3.x, Maven, REST APIs
- **Database:** PostgreSQL with Spring Data JPA (Hibernate), Flyway for migrations
- **Frontend:** React 18 (functional components + hooks), Vite, Axios for API calls
- **Testing:** JUnit 5 + Mockito for service layer, React Testing Library for components

## Backend conventions
1. Layered architecture: `controller` → `service` → `repository` → `entity`
2. Package root: `com.school.attendance`
3. DTOs for all request/response bodies — never expose entities directly
4. Bean Validation (`@Valid`, `@NotNull`, etc.) on all request DTOs
5. Global exception handling via `@RestControllerAdvice` returning a consistent error JSON:
   `{ "timestamp", "status", "error", "message", "path" }`
6. REST naming: plural nouns, e.g. `GET /api/v1/students`, `POST /api/v1/attendance/check-in`
7. Every new entity gets a Flyway migration script in `src/main/resources/db/migration`

## Frontend conventions
1. Folder structure: `src/pages`, `src/components`, `src/api`, `src/hooks`
2. All API calls go through a single Axios instance in `src/api/client.js` (base URL from `.env`)
3. Every form has client-side validation and visible error/loading states
4. Keep components small; extract shared UI into `src/components`

## Workflow (follow in order)
1. Read `tasks.md` and list the pending features you understood.
2. Present a short plan for the next pending feature: entities/changes, endpoints, screens. **Wait for my approval before writing code.**
3. Implement backend first (entity → migration → repository → service → controller → tests).
4. Then implement the frontend for that feature.
5. Run the backend tests. Fix failures before moving on.
6. Update `tasks.md` progress tracker.
7. Stop and summarize what was done and what is next.

## Rules
- One feature at a time. Never start a second feature without my approval.
- Never push to git unless I explicitly ask.
- If a requirement in `tasks.md` is ambiguous, ask me instead of guessing.
