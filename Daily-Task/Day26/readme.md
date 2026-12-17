# Day 26 — Validation, ProblemDetail, OpenAPI & Postman

Spring Boot Student REST API in `D:\hcl-training\Daily-Task\Day26\student-api` using Java 21, Maven, Spring Data JPA, Bean Validation, `@RestControllerAdvice` (`ProblemDetail`), MySQL, and Springdoc OpenAPI.

## Files Created

- `pom.xml` — Minimal dependencies: `web`, `data-jpa`, `validation`, `mysql-connector-j`, `springdoc-openapi-starter-webmvc-ui`, `spring-boot-starter-test`, `h2` (test scope)
- `src/main/java/com/hcl/studentapi/StudentApiApplication.java` — Main Spring Boot class + `@OpenAPIDefinition`
- `src/main/java/com/hcl/studentapi/entity/Student.java` — `students` JPA entity (`id`, `name`, `email` unique, `department`, `age`)
- `src/main/java/com/hcl/studentapi/validation/ValidDepartment.java` & `ValidDepartmentValidator.java` — Custom constraint limiting `department` to `CSE, IT, ECE, EEE, MECH, CIVIL`
- `src/main/java/com/hcl/studentapi/dto/StudentRequest.java` & `StudentResponse.java` — Validation + Swagger `@Schema` DTOs
- `src/main/java/com/hcl/studentapi/repository/StudentRepository.java` — `JpaRepository<Student, Long>`
- `src/main/java/com/hcl/studentapi/exception/DuplicateEmailException.java`, `StudentNotFoundException.java`, `GlobalExceptionHandler.java` — Centralized `@RestControllerAdvice` returning RFC 9457 `ProblemDetail` (`400`, `404`, `409`)
- `src/main/java/com/hcl/studentapi/service/StudentService.java` — Constructor-injected CRUD + duplicate email business logic
- `src/main/java/com/hcl/studentapi/controller/StudentController.java` — REST endpoints under `/api/students` with `@Valid`, `@Validated`, and OpenAPI annotations
- `src/main/resources/application.properties` — MySQL configuration (`student_day26_db`)
- `openapi/student-api-openapi.json` — Exported OpenAPI 3.1 JSON specification
- `postman/Day26-Student-API.postman_collection.json` — Ready-to-import Postman collection

## OpenAPI Spec vs Implementation Mismatches Fixed

1. **Server Port Mismatch:** Generated spec defaulted `servers[0].url` to `http://localhost` (missing `:8080`). Fixed by configuring `@Server(url = "http://localhost:8080")` in `StudentApiApplication.java`.
2. **Missing Required Fields & Email Format in `StudentRequest`:** Generated spec only listed `["age"]` in `required`, omitted `"format": "email"`, and showed `"minLength": 0` for `email`. Fixed by adding `requiredMode = Schema.RequiredMode.REQUIRED`, `format = "email"`, and `minLength = 5` in `StudentRequest.java`.
3. **Missing Path Parameter Constraint (`minimum: 1`):** `@Positive` on `@PathVariable Long id` returns `400`, but the generated spec omitted `minimum: 1` on `{id}`. Fixed via `@Parameter(..., schema = @Schema(type = "integer", format = "int64", minimum = "1"))` on `GET`, `PUT`, and `DELETE` in `StudentController.java`.

## Run Application & Tests

```powershell
cd D:\hcl-training\Daily-Task\Day26\student-api
$env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```

Run automated tests (uses isolated H2 in MySQL mode and exports `openapi/student-api-openapi.json`):

```powershell
cd D:\hcl-training\Daily-Task\Day26\student-api
mvn clean test
```

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
