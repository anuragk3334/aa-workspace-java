# School Attendance Management Platform — Requirements & Progress

## Overview
A web platform for schools to record daily student attendance, give teachers a
dashboard of their classes, and generate monthly reports. Roles: ADMIN, TEACHER.

## Data model (starting point — refine during planning)
- **Student**: id, firstName, lastName, rollNumber, classSection, active
- **Teacher**: id, firstName, lastName, email, assignedClassSections
- **ClassSection**: id, name (e.g. "Grade 6 - A"), academicYear
- **AttendanceRecord**: id, studentId, date, status (PRESENT / ABSENT / LATE / EXCUSED), markedByTeacherId, markedAt

## Features

### Phase 1 — Core setup
- [x] F1: Project scaffolding — Spring Boot app + React app + PostgreSQL connection + Flyway baseline migration. Health endpoint `GET /api/v1/health`, global `@RestControllerAdvice` error handling, Flyway `V1__baseline`; Vite+React18+TS frontend with Axios client and health landing page.
- [x] F2: Student management — CRUD APIs and admin UI page (list with search by name/roll number, add, edit, deactivate). `Student` entity + `V2` migration; `/api/v1/students` CRUD + search + deactivate/activate; 409 on duplicate roll number; React StudentsPage with search, add/edit form, activate/deactivate. (Class-section link deferred to F3.)
- [x] F3: Class section management — CRUD APIs and admin UI page; assign students to a class section. `ClassSection` entity + `V3`/`V4` migrations (added nullable `class_section_id` FK to students); `/api/v1/class-sections` CRUD (409 on duplicate name+year, 409 delete-in-use) + assign/remove/list students; React ClassSectionsPage with Add/Edit form and Manage-students panel; students list shows section.

### Phase 2 — Attendance
- [ ] F4: Daily attendance marking — teacher selects class section + date, sees student list, marks PRESENT/ABSENT/LATE/EXCUSED for each, submits in one call (bulk API). Editing allowed only for today's date.
- [ ] F5: Duplicate protection — marking attendance twice for the same student+date updates the existing record instead of creating a new one

### Phase 3 — Dashboard & reports
- [ ] F6: Teacher dashboard — for each assigned class section: today's attendance status (marked / not marked), present/absent counts, and last 7 days attendance % chart
- [ ] F7: Monthly report — per class section and month: table of students vs days with status, attendance % per student; export as CSV
- [ ] F8: Low-attendance alerts — list students below 75% attendance for the selected month, highlighted in the report

### Phase 4 — Access control (later)
- [ ] F9: Login with Spring Security (JWT) — ADMIN and TEACHER roles; teachers see only their class sections

## Business rules
- Attendance can be marked only for the current date (backdated entries require ADMIN role — part of F9, ignore until then).
- A student belongs to exactly one class section per academic year.
- Attendance % = PRESENT + LATE days ÷ working days in the month.

## Progress notes
(Claude: append one line here after each completed feature, e.g.
"2026-07-07 — F1 done: scaffolding, Flyway V1 baseline, health endpoint.")
2026-07-07 — F1 done: removed Hello demo; health endpoint + global error handling + Flyway V1 baseline; Vite/React18/TS frontend scaffold (Axios client, health page). Backend test 1/1 green, frontend tests 2/2 green.
2026-07-07 — F2 done: Student entity + V2 migration; /api/v1/students CRUD+search+deactivate/activate (409 on dup roll); added spring-boot-starter-validation; JPA auditing enabled; React StudentsPage/StudentForm/useStudents. Backend 14/14 green, frontend 5/5 green.
2026-07-07 — F3 done: ClassSection entity + V3/V4 migrations (student class_section_id FK); /api/v1/class-sections CRUD + assign/remove/list students (ConflictException→409 for dup and delete-in-use); StudentResponse enriched with section; React ClassSectionsPage + ManageStudentsPanel. Backend 31/31 green, frontend 8/8 green.

