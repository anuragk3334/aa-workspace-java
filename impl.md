# Implementation Plan — School Attendance Management Platform

> Source of truth for features: `tasks.md`. This file is the implementation plan
> for delivering those features. **One feature at a time**; each needs approval
> before code is written.

## Global decisions (apply to all features)

| Area | Decision |
|------|----------|
| Backend package root | `com.example.demo` (per your instruction; overrides the `com.school.attendance` default in the playbook) |
| Java / framework | Java 17, Spring Boot 3.3.2, Maven |
| DB | PostgreSQL 16 (docker-compose), Spring Data JPA + Hibernate, Flyway migrations |
| Frontend | React 18 + Vite + **TypeScript**, Axios, functional components + hooks (TS per the frontend standard, overriding the playbook's literal `client.js`) |
| Layering | `controller → service → repository → entity`; DTOs (Java `record`s) for all request/response bodies — entities never exposed |
| Validation | Bean Validation (`@Valid`, `@NotNull`, …) on request DTOs |
| Errors | `@RestControllerAdvice` → `{ timestamp, status, error, message, path }` |
| REST naming | plural nouns under `/api/v1/...` |
| Migrations | one Flyway script per new entity in `src/main/resources/db/migration` |
| Tests | JUnit 5 + Mockito (service), MockMvc (`@WebMvcTest`) for controllers, React Testing Library (frontend) |

---

## F1 — Project scaffolding  ✅ *(done — 2026-07-07)*

**Goal:** Turn the Hello-World demo into the attendance platform skeleton with a
working backend↔frontend↔DB connection and the shared cross-cutting pieces.

### Backend changes
- Remove demo artifacts: `HelloController`, `HelloControllerTest`, `V1__create_greeting_table.sql`.
- **Health endpoint:** `GET /api/v1/health` → `{ status: "UP", timestamp }` (`HealthController`).
- **Global error handling:** `ApiError` record + `ResourceNotFoundException` + `GlobalExceptionHandler`
  (`@RestControllerAdvice`) producing the standard error JSON. Handles 404 (not found),
  400 (validation), 500 (fallback). Establishes the pattern reused by F2–F9.
- **Flyway baseline:** `V1__baseline.sql` — clean starting point (enables `citext` extension for
  later name/roll search). Entity tables arrive in their own later migrations.
- **Config:** DB name default `library` → `school_attendance`; app name `demo` → `school-attendance`.
  `docker-compose.yml` defaults aligned (`admin` / `password` / `school_attendance`).

### Frontend changes (new `frontend/` folder)
- Vite + React 18 scaffold with folders `src/pages`, `src/components`, `src/api`, `src/hooks`.
- Single Axios instance `src/api/client.js`, base URL from `.env` (`VITE_API_BASE_URL`).
- Landing page that calls `/api/v1/health` and shows connected / error / loading states.

### Tests
- `HealthControllerTest` via `@WebMvcTest` (runs without a live Postgres).

### Verification
- `mvn test` green.
- With Postgres up (`docker compose up -d`) the app boots and `/api/v1/health` responds;
  frontend dev server (`npm run dev`) shows "backend connected".

---

## F2 — Student management  ✅ *(done — 2026-07-07)*

**Goal:** CRUD for students plus an admin page to list/search/add/edit/deactivate them.

### Scope decision (please confirm)
`tasks.md` lists `classSection` on the Student model, but **assigning students to a class
section is explicitly F3**. So **F2 introduces the `Student` entity *without* the class-section
link**; F3 adds the `ClassSection` table and the FK column via its own migration. This keeps F2
self-contained and avoids half-building F3. *(Alternative: add a nullable free-text class field
now — not recommended, becomes throwaway once F3 lands.)*

### Backend
- **Entity `Student`** (`students`, migration `V2__create_students.sql`):
  `id` (identity PK), `first_name` (not null), `last_name` (not null),
  `roll_number` (**unique**, not null), `active` (not null, default `true`),
  `created_at` / `updated_at` (timestamptz, JPA auditing).
- **DTOs (records):**
  - `StudentRequest` — `firstName` `@NotBlank`, `lastName` `@NotBlank`, `rollNumber` `@NotBlank`.
  - `StudentResponse` — `id, firstName, lastName, rollNumber, active`.
  - Mapping via a small static mapper (entity ↔ DTO); entities never leave the service layer.
- **Repository `StudentRepository`** (`JpaRepository<Student, Long>`): `existsByRollNumber`,
  and a case-insensitive search across first/last name + roll number
  (`findByActive…ContainingIgnoreCase` / `@Query`).
- **Service `StudentService`:** create (reject duplicate `rollNumber`), update (404 if missing),
  `getById` (404), list/search, `deactivate` (soft delete → `active = false`), `activate`.
- **New exception:** `DuplicateResourceException` → **409 Conflict** (added to `GlobalExceptionHandler`).
- **Controller `/api/v1/students`:**
  | Method & path | Purpose |
  |---|---|
  | `POST /api/v1/students` | create (201 + Location) |
  | `GET /api/v1/students?search=&active=` | list / search (name or roll), optional active filter |
  | `GET /api/v1/students/{id}` | fetch one |
  | `PUT /api/v1/students/{id}` | update |
  | `POST /api/v1/students/{id}/deactivate` | soft-delete (set inactive) |
  | `POST /api/v1/students/{id}/activate` | re-activate |
- **Tests:** `StudentService` unit tests with **Mockito** (create/duplicate/update/not-found/
  deactivate/search); `StudentController` `@WebMvcTest` + MockMvc (happy paths, validation 400,
  duplicate 409, not-found 404).

### Frontend
- `src/api/students.ts` — typed CRUD calls over the shared `apiClient`.
- `src/hooks/useStudents.ts` — list/search/loading/error state + mutations.
- `src/pages/StudentsPage.tsx` — searchable table, Add/Edit form, Activate/Deactivate actions,
  visible loading + error states.
- `src/components/StudentForm.tsx` — reusable add/edit form with **client-side validation**
  (required fields, roll number) and inline errors.
- **Tests (RTL):** renders list, filters via search box, validates the form, submits create.

### Verification
- `mvn test` green; `npm test` green.

---

## F3 — Class section management  ✅ *(done — 2026-07-07)*

**Goal:** CRUD for class sections + assign students to a section (adds the FK deferred from F2).

### Scope decisions (please confirm)
- **One section per student (single FK).** `tasks.md` models `Student.classSection` as a single
  value and the rule "a student belongs to exactly one class section per academic year." I'll model
  this as a **nullable `class_section_id` FK on `students`** (a student is in at most one section).
  Multi-year assignment *history* (a join table keyed by academic year) is **out of scope** unless
  you want it — the single FK satisfies the stated rule for the current app.
- **Enrich `StudentResponse`.** Add nullable `classSectionId` + `classSectionName` so the students
  list can show placement. (Minor change to the F2 mapper + its tests; `StudentForm` unchanged —
  assignment is a separate action.)

### Backend
- **Entity `ClassSection`** (`class_sections`, migration `V3__create_class_sections.sql`):
  `id`, `name` (e.g. "Grade 6 - A"), `academic_year` (e.g. "2025-2026"), audit timestamps,
  **unique `(name, academic_year)`**.
- **Migration `V4__add_class_section_to_students.sql`:** add nullable `class_section_id BIGINT`
  FK → `class_sections(id)` on `students`, plus an index.
- **Relationship:** `Student` gets `@ManyToOne ClassSection`; section student-count via a repository
  `countByClassSectionId` (no mapped collection, to avoid lazy-loading pitfalls).
- **DTOs (records):**
  - `ClassSectionRequest` — `name` `@NotBlank`, `academicYear` `@NotBlank`.
  - `ClassSectionResponse` — `id, name, academicYear, studentCount`.
  - `AssignStudentRequest` — `studentId` `@NotNull`.
- **Service `ClassSectionService`:** CRUD (reject duplicate name+year → 409; 404 on missing),
  `assignStudent` (moves student if already placed), `removeStudent`, `listStudents(sectionId)`.
- **Controller `/api/v1/class-sections`:**
  | Method & path | Purpose |
  |---|---|
  | `POST /api/v1/class-sections` | create |
  | `GET /api/v1/class-sections?academicYear=` | list (optional year filter) |
  | `GET /api/v1/class-sections/{id}` | fetch one |
  | `PUT /api/v1/class-sections/{id}` | update |
  | `DELETE /api/v1/class-sections/{id}` | delete (409 if students still assigned) |
  | `GET /api/v1/class-sections/{id}/students` | students in the section |
  | `POST /api/v1/class-sections/{id}/students` | assign a student (body `{studentId}`) |
  | `DELETE /api/v1/class-sections/{id}/students/{studentId}` | unassign a student |
- **Tests:** `ClassSectionService` (Mockito) + `ClassSectionController` (`@WebMvcTest`);
  update the F2 `StudentResponse`-constructor usages in existing tests.

### Frontend
- `src/api/classSections.ts` — CRUD + assign/remove/list-students calls.
- `src/hooks/useClassSections.ts` — list/loading/error + mutations.
- `src/pages/ClassSectionsPage.tsx` — table (name, year, student count), Add/Edit form, Delete,
  and a **Manage students** panel to assign/remove students for the selected section.
- `src/components/ClassSectionForm.tsx` — validated add/edit form.
- Nav gains a "Class Sections" entry; students table shows the assigned section name.
- **Tests (RTL):** list render, form validation, create, assign-student flow.

### Verification
- `mvn test` green; `npm test` green.

---

## F4 — Daily attendance marking  *(next; plan pending approval)*

**Goal:** A teacher picks a class section + date, sees the roster, marks each student
PRESENT / ABSENT / LATE / EXCUSED, and submits the whole sheet in one bulk call. Marking is
allowed only for **today**.

### Scope decisions (please confirm)
- **`markedByTeacherId` deferred to F9.** There is no `Teacher` entity or authentication until F9,
  so I'll add a **nullable `marked_by_teacher_id`** column now and populate it once auth lands.
  (The marking UI just selects a section — no "logged-in teacher" yet.)
- **F4 vs. F5 split.** F4 delivers first-time bulk marking + the "today only" rule + a GET to load
  a date's sheet. The **unique `(student_id, attendance_date)`** constraint ships in F4's migration
  for data integrity; **F5** then makes a resubmission *update* the existing record (upsert). So in
  F4, re-marking an already-marked student returns **409** — F5 turns that into an idempotent update.
  *(Alternative: fold upsert into F4 and make F5 just the constraint/tests — say the word if you
  prefer that; I recommend keeping the split as `tasks.md` frames it.)*

### Backend
- **Enum `AttendanceStatus`** — `PRESENT, ABSENT, LATE, EXCUSED`.
- **Entity `AttendanceRecord`** (`attendance_records`, migration `V5__create_attendance_records.sql`):
  `id`, `student_id` FK (not null), `attendance_date` DATE (not null),
  `status` VARCHAR (not null), `marked_by_teacher_id` BIGINT (nullable, F9),
  `marked_at` TIMESTAMPTZ (not null), **unique `(student_id, attendance_date)`**, index on
  `(attendance_date)`.
- **DTOs (records):**
  - `AttendanceMarkRequest` — `classSectionId` `@NotNull`, `date` `@NotNull`,
    `entries` `@NotEmpty @Valid List<Entry>`; `Entry(studentId @NotNull, status @NotNull)`.
  - `AttendanceSheetResponse` — `classSectionId`, `date`, and per-student rows
    `{ studentId, firstName, lastName, rollNumber, status | null }` (null = not yet marked).
  - `AttendanceRecordResponse` — `{ id, studentId, date, status, markedAt }`.
- **Repository `AttendanceRecordRepository`:** `findByStudent_ClassSectionIdAndAttendanceDate`,
  `findByStudentIdInAndAttendanceDate`, `existsByStudentIdAndAttendanceDate`.
- **Service `AttendanceService`:**
  - `getSheet(sectionId, date)` — section roster left-joined with any existing records for the date.
  - `mark(request)` — validate `date == today` (else **422**), validate every `studentId` belongs to
    the section (else **422**), then create records (F4 create-only; dup → 409).
- **New exception `BusinessRuleException` → 422** (Unprocessable Entity) for the "today only" /
  "student not in section" rule violations; added to `GlobalExceptionHandler`.
- **Controller `/api/v1/attendance`:**
  | Method & path | Purpose |
  |---|---|
  | `GET /api/v1/attendance?classSectionId=&date=` | load the marking sheet for a section+date |
  | `POST /api/v1/attendance` | bulk-mark the sheet (today only) |
- **Tests:** `AttendanceService` (Mockito — sheet build, mark-today success, reject non-today,
  reject student-not-in-section, duplicate) + `AttendanceController` (`@WebMvcTest`).

### Frontend
- `src/api/attendance.ts` — `getSheet`, `markAttendance`.
- `src/hooks/useAttendanceSheet.ts` — load sheet on section/date change; submit state.
- `src/pages/AttendancePage.tsx` — section dropdown + date picker (defaults to today), roster with a
  status selector per student, bulk Submit; submit disabled with a notice when date ≠ today;
  loading / error / success states.
- `src/components/AttendanceStatusSelect.tsx` — the per-student status control.
- Nav gains an "Attendance" entry.
- **Tests (RTL):** renders roster, changes a status, submits the bulk payload, blocks past dates.

### Verification
- `mvn test` green; `npm test` green.

---

## Roadmap for later features (planned in detail when each becomes next)

- **F5 — Duplicate protection:** upsert semantics in `AttendanceService` (resubmit updates the
  existing record instead of erroring), building on the F4 unique constraint.
- **F6 — Teacher dashboard:** aggregate endpoints (today status, present/absent counts, 7-day %); dashboard page + chart.
- **F7 — Monthly report:** per-section/month student×day grid + attendance %; CSV export endpoint; report page.
- **F8 — Low-attendance alerts:** students < 75% for the month, highlighted in the report.
- **F9 — Auth:** Spring Security + JWT; ADMIN/TEACHER roles; teachers scoped to their sections.

## Business rules to enforce (from `tasks.md`)
- Attendance markable only for the current date (backdating is ADMIN-only, deferred to F9).
- A student belongs to exactly one class section per academic year.
- Attendance % = (PRESENT + LATE) ÷ working days in the month.

---

## Open questions
- **F4 scope:** confirm (a) `markedByTeacherId` deferred to F9 (nullable column now) and
  (b) the F4/F5 split (F4 create-only + unique constraint; F5 adds upsert).
  (Resolved earlier: package root `com.example.demo`, TypeScript frontend, single nullable
  class-section FK, enriched `StudentResponse`.)
