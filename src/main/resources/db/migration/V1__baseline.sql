-- V1 baseline migration for the School Attendance Management Platform.
--
-- Intentionally schema-light: entity tables are introduced by later features,
-- each in its own versioned migration (e.g. students in F2, class_sections in F3,
-- attendance_records in F4). This baseline exists so Flyway has a clean starting
-- point and every environment shares the same migration history.

-- Case-insensitive text search (used later for student name/roll lookups).
CREATE EXTENSION IF NOT EXISTS citext;
