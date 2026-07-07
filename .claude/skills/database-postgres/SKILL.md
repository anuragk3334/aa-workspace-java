---
name: database-postgres
description: Database standards for PostgreSQL in this project. Use whenever writing or modifying JPA entities, repositories, migrations, native/JPQL queries, or any schema/DB-access code.
---

# Database Skills — PostgreSQL

Standards to follow when working with the database layer in this project.

## Schema & Migrations

- Manage all schema changes with versioned migrations (Flyway `src/main/resources/db/migration/V{n}__description.sql`, or Liquibase if the project already uses it) — never rely on `spring.jpa.hibernate.ddl-auto=update` outside local dev.
- One migration per logical change; never edit a migration that has already shipped — add a new one.
- Use `snake_case` for table and column names (Postgres convention); let Hibernate's physical naming strategy handle the Java camelCase → snake_case mapping.
- Every table gets a primary key; prefer a surrogate key (`BIGSERIAL`/`GENERATED ALWAYS AS IDENTITY`, or `UUID` if IDs must be unguessable/merge-safe across systems).
- Add `NOT NULL` and foreign key constraints at the DB level — don't rely on application code alone to enforce them.
- Add indexes for columns used in `WHERE`, `JOIN`, and `ORDER BY` clauses; add them in the same migration as the query that needs them.

## JPA Entities

- Map entities with `@Entity`/`@Table`, explicit `@Column` names when they diverge from the default mapping, and Lombok `@Getter`/`@Setter` (avoid `@Data` on entities — see backend skill).
- Use `FetchType.LAZY` for `@OneToMany` and `@ManyToMany` associations; only use `EAGER` when there's a specific, documented reason.
- Use `@Version` for optimistic locking on entities updated concurrently.
- Prefer `record`-based projections or DTOs for read paths instead of returning full entities through the API.
- Use `jsonb` (via `@JdbcTypeCode(SqlTypes.JSON)` or a converter) for genuinely schemaless data only — not as a shortcut around modeling relational data.

## Queries

- Prefer Spring Data derived queries and `@Query` (JPQL) for standard cases; drop to native SQL (`@Query(nativeQuery = true)`) only for Postgres-specific features (`jsonb` operators, `ILIKE`, window functions, `ON CONFLICT`).
- Always paginate list endpoints (`Pageable`/`Page<T>`) — never return unbounded result sets.
- Avoid N+1 queries: use `JOIN FETCH` in JPQL or `@EntityGraph` when traversing associations.
- Use `ON CONFLICT DO UPDATE`/`DO NOTHING` (upsert) instead of read-then-write when the intent is idempotent inserts.

## Transactions

- Annotate service methods that write to the database with `@Transactional`; keep transactions short and never hold one open across an external HTTP/network call.
- Use `@Transactional(readOnly = true)` for read-only service methods to enable read-path optimizations.

## Connection Pooling & Config

- Use HikariCP (Spring Boot's default) — size the pool (`spring.datasource.hikari.maximum-pool-size`) based on expected concurrency, not an arbitrary large number.
- Keep credentials and connection URLs out of source; use environment variables or a secrets manager, referenced from `application.yml`.
- Use the `org.postgresql:postgresql` driver and match its version to the target Postgres server version.

## Testing

- Test the database layer against a real Postgres instance (Testcontainers) rather than an in-memory substitute like H2 — Postgres-specific SQL (`jsonb`, `ILIKE`, window functions) won't behave the same elsewhere.
- Each migration should have at least one repository/integration test exercising the schema it introduces.