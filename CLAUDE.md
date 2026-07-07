# CLAUDE.md

Guidance for Claude Code when working in this repository.

## Project

Spring Boot demo service exposing a `GET /hello` endpoint that returns "Hello World".

## High-Level Requirements

- **Java version**: Java 17 is required. Do not use language features or APIs beyond Java 17.
- **Lombok**: Use Lombok annotations (`@Getter`, `@Setter`, `@RequiredArgsConstructor`, `@Data`, etc.) instead of hand-written getters/setters/constructors on model and DTO classes.
- **Lambda programming**: Prefer lambdas, method references, and functional interfaces (`Function`, `Supplier`, `Consumer`, streams) over anonymous classes or imperative loops when generating code.
- **Framework**: Spring Boot 3.x / Spring Framework 6.x, built with Maven.

## Build & Run

- Build: `mvn clean install`
- Run: `mvn spring-boot:run`
- Test: `mvn test`
- Endpoint: `GET http://localhost:8080/hello` → `Hello World`

## Conventions

- Package root: `com.example.demo`
- Controllers live under `com.example.demo.controller`
- Backend coding standards (Java 17 / Spring Boot 3+): `.claude/skills/backend-java-spring/SKILL.md`
- Frontend coding standards (React & Angular): `.claude/skills/frontend-react-angular/SKILL.md`
- Database standards (PostgreSQL): `.claude/skills/database-postgres/SKILL.md`
