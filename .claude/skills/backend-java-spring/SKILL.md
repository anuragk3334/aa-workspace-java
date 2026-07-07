---
name: backend-java-spring
description: Backend coding standards for Java 17 and Spring Boot 3+ / Spring Framework 6+. Use whenever writing, reviewing, or modifying backend Java code in this project (controllers, services, entities, config, tests).
---

# Backend Skills — Java 17 & Spring Boot 3+

Standards to follow when writing or modifying backend code in this project.

## Language: Java 17

- Use `var` for local type inference where it improves readability.
- Prefer `record` types for immutable DTOs/value objects instead of plain classes.
- Use `switch` expressions (arrow syntax) instead of classic `switch` statements.
- Use `Optional` for values that may be absent instead of returning `null`.
- Use text blocks (`"""`) for multi-line strings (SQL, JSON payloads, etc.).
- Do not use preview features or anything requiring a Java version newer than 17.

## Lombok

- Use `@Getter` / `@Setter` instead of hand-written accessors.
- Use `@RequiredArgsConstructor` for constructor injection on `final` fields.
- Use `@Builder` for objects with multiple optional fields.
- Use `@Slf4j` for logging instead of manually declaring a `Logger`.
- Avoid `@Data` on JPA entities (it generates `equals`/`hashCode` over all fields, which breaks lazy loading and relationship management); use `@Getter`/`@Setter` explicitly instead.

## Functional / Lambda style

- Prefer `Stream` pipelines (`map`, `filter`, `reduce`, `collect`) over manual loops when transforming collections.
- Use method references (`Class::method`) over lambdas when the lambda body is a single call.
- Use `Function`, `Supplier`, `Consumer`, `Predicate` for injectable behavior instead of interfaces with a single abstract method.
- Keep lambdas short; extract to a named method if the body exceeds a few lines.

## Spring Boot 3+ / Spring Framework 6+

- Use constructor injection (via Lombok `@RequiredArgsConstructor`), never field injection (`@Autowired` on fields).
- Controllers are thin: delegate business logic to `@Service` classes.
- Use `@RestController` + `@RequestMapping`/`@GetMapping`/`@PostMapping` for REST endpoints.
- Use `jakarta.*` packages (not `javax.*`) for Bean Validation, Servlet API, etc. — required since Spring Boot 3.
- Use `application.yml`/`application.properties` for configuration; avoid hardcoding values.
- Use `ResponseEntity<T>` when you need control over status codes/headers; return the body type directly for simple 200 responses.
- Write tests with `@SpringBootTest` / `@WebMvcTest` and `TestRestTemplate` or `MockMvc`.

## Testing

- Every new endpoint or service method should have a corresponding JUnit 5 test.
- Prefer AssertJ (`assertThat`) assertions over plain JUnit assertions.