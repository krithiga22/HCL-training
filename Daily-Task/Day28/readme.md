# Day 28 – AI Integration: Controllers, DTOs and Repositories

## 1. Learning Objectives

- Use GitHub Copilot to generate Spring Boot boilerplate code quickly.
- Generate REST controllers, services, repositories, and DTOs using AI.
- Review AI-generated code before accepting it.
- Identify REST API design violations.
- Identify missing validation and incorrect error handling.
- Understand proper layering and dependency injection.
- Fix defects in AI-generated Spring Boot code.

---

## 2. Working with Copilot on Spring Boot Code

GitHub Copilot can help generate repetitive Spring Boot code, such as:

- REST Controllers
- Service classes
- Repository interfaces
- JPA entities
- Request and response DTOs
- Validation logic
- Exception handlers
- Pagination and sorting

However, AI-generated code should always be reviewed before using it.

### Example Copilot Prompt

```text
Generate a Spring Boot 3 REST controller, service
and JPA repository for Course (id, title, price,
instructor).

Requirements:
- Use records for DTOs.
- Use constructor injection.
- Use @Valid for request validation.
- Return proper HTTP status codes.
- Follow Controller → Service → Repository architecture.
```

### Other Useful Prompts

**Review REST API design:**

```text
List all REST design problems in this controller.
Explain why each is a problem and suggest corrections.
```

**Add pagination and exception handling:**

```text
Add pagination to the list endpoint and implement
a global exception handler using ProblemDetail.
```

---

## 3. Review AI-Generated Code Before Accepting It

AI-generated code may compile successfully but still contain design and implementation problems.

The following areas should be reviewed.

### A. REST API Design Violations

| Violation | Problem | Correct Approach |
|---|---|---|
| Verbs in URLs | URLs represent resources, not actions. | Use `/api/courses`. |
| GET modifies data | GET should retrieve data only. | Use POST, PUT, PATCH, or DELETE. |
| POST returns 200 | Does not clearly indicate resource creation. | Return HTTP 201 Created. |
| DELETE returns unnecessary body | DELETE commonly does not need a response body. | Return HTTP 204 No Content. |
| Inconsistent naming | Makes APIs difficult to understand. | Use consistent plural resource names. |

Example:

Incorrect:

```java
@GetMapping("/getCourses")
public List<Course> getCourses() {
    return service.getAllCourses();
}
```

Correct:

```java
@GetMapping("/api/courses")
public List<CourseResponse> getCourses() {
    return service.getAllCourses();
}
```

### B. DTO Violations

DTO means Data Transfer Object.

DTOs transfer data between the client and the application without exposing the database entity directly.

Common violations:

- Returning JPA entities directly from controllers.
- Exposing sensitive or internal entity fields.
- Using the same DTO for both requests and responses.

Correct approach:

Use separate request and response DTOs.

Example using Java records:

```java
public record CourseRequest(
    String title,
    double price,
    String instructor
) {}
```

```java
public record CourseResponse(
    Long id,
    String title,
    double price,
    String instructor
) {}
```

Benefits:
- Controls which fields clients can send.
- Controls which fields clients can receive.
- Prevents direct exposure of database entities.
- Makes API contracts easier to maintain.

### C. Validation Violations

Incoming API data should be validated before processing.

Common validation annotations:

| Annotation | Purpose |
|---|---|
| `@NotBlank` | Value must not be null or blank. |
| `@NotNull` | Value must not be null. |
| `@Size` | Restricts string or collection size. |
| `@Positive` | Value must be greater than zero. |
| `@Min` | Defines minimum numeric value. |
| `@Max` | Defines maximum numeric value. |
| `@Email` | Validates email format. |

Example:

```java
public record CourseRequest(
    @NotBlank
    @Size(max = 100)
    String title,

    @Positive
    double price,

    @NotBlank
    String instructor
) {}
```

Use `@Valid` in the controller:

```java
@PostMapping("/api/courses")
public ResponseEntity<CourseResponse> create(
        @Valid @RequestBody CourseRequest request) {

    CourseResponse response = service.create(request);

    return ResponseEntity.status(HttpStatus.CREATED)
                         .body(response);
}
```

Without `@Valid`, Bean Validation constraints on the request object are not automatically triggered by Spring MVC.

### D. Error Handling Violations

Common problems:

- Returning HTTP 500 for a resource that does not exist.
- Empty catch blocks.
- Returning stack traces to clients.
- Missing handling for invalid IDs.
- Inconsistent error response structures.

Correct HTTP status codes:

| Status | Meaning |
|---|---|
| 200 OK | Request successful. |
| 201 Created | Resource created. |
| 204 No Content | Request successful with no response body. |
| 400 Bad Request | Invalid request or validation failure. |
| 404 Not Found | Requested resource does not exist. |
| 409 Conflict | Request conflicts with existing data. |
| 500 Internal Server Error | Unexpected server-side error. |

Use `@RestControllerAdvice` for global exception handling.

Spring's `ProblemDetail` provides a standard structure for API error responses.

Example:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CourseNotFoundException.class)
    public ProblemDetail handleNotFound(
            CourseNotFoundException ex) {

        ProblemDetail problem =
            ProblemDetail.forStatus(HttpStatus.NOT_FOUND);

        problem.setDetail(ex.getMessage());

        return problem;
    }
}
```

### E. Layering Violations

Correct architecture:

```text
Controller
    |
    v
Service
    |
    v
Repository
    |
    v
Database
```

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests and responses. |
| Service | Contains business logic and transaction management. |
| Repository | Performs database operations. |
| Entity | Represents database records. |
| DTO | Transfers request and response data. |

Avoid:
- Business logic inside controllers.
- Calling repositories directly from controllers.
- Putting business logic inside repository interfaces.
- Missing `@Transactional` on methods that require transaction management.
- Putting transaction boundaries in the wrong layer.

### F. Dependency and API Violations

Review dependencies and annotations:

- Prefer constructor injection instead of field injection.
- Use `jakarta.*` packages with Spring Boot 3.
- Avoid deprecated APIs.
- Verify that generated repository methods actually exist.
- Check that required Maven dependencies are included.

---

## 4. Sample Code Review

### AI-Generated Code with Violations

```java
@RestController
public class CourseController {

    @Autowired
    CourseRepository repo;

    @GetMapping("/getCourses")
    public List<Course> all() {
        return repo.findAll();
    }

    @PostMapping("/addCourse")
    public Course add(@RequestBody Course c) {
        return repo.save(c);
    }

    @GetMapping("/deleteCourse/{id}")
    public void del(@PathVariable Long id) {
        repo.deleteById(id);
    }
}
```

### Violations Identified

| No. | Violation | Correction |
|---|---|---|
| 1 | Field injection using `@Autowired`. | Use constructor injection. |
| 2 | Controller directly accesses repository. | Introduce a service layer. |
| 3 | Verb-based URL `/getCourses`. | Use `/api/courses`. |
| 4 | Entity returned directly. | Use response DTO. |
| 5 | POST does not validate request. | Add constraints and `@Valid`. |
| 6 | POST does not explicitly return 201. | Return `ResponseEntity` with `201 Created`. |
| 7 | GET endpoint deletes a course. | Use `@DeleteMapping`. |
| 8 | No handling for nonexistent course IDs. | Throw and handle `CourseNotFoundException`. |
| 9 | No separation of request and response data. | Use separate DTOs. |

**Main lesson:** AI-generated code is a starting point, not automatically production-ready code.

---

## 5. Practice Tasks

### Task 1 – Fix Every Violation in the Sample

- Reviewed the given CourseController code.
- Identified REST API design violations.
- Replaced field injection with constructor injection.
- Separated controller and repository responsibilities using a service.
- Replaced verb-based URLs with resource-based URLs.
- Used DTOs instead of exposing entities directly.
- Added request validation using `@Valid` and Bean Validation.
- Corrected HTTP methods and status codes.
- Added appropriate exception handling.

### Task 2 – Generate a Full Course API with Copilot

Generated and reviewed a Course CRUD REST API.

Endpoints:

| HTTP Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/courses` | Retrieve all courses. |
| GET | `/api/courses/{id}` | Retrieve a course by ID. |
| POST | `/api/courses` | Create a course. |
| PUT | `/api/courses/{id}` | Update a course. |
| DELETE | `/api/courses/{id}` | Delete a course. |

Reviewed the generated code for:

- REST API design violations.
- Incorrect HTTP status codes.
- Missing validation.
- Direct entity exposure.
- Incorrect controller, service, and repository responsibilities.
- Missing exception handling.
- Incorrect database operations.

Created a review table documenting the actual defects found and the corrections implemented.

---

## 6. Key Takeaways

- Copilot speeds up Spring Boot development by generating boilerplate code.
- AI-generated code must be reviewed before accepting it.
- REST APIs should use resource-based URLs and correct HTTP methods.
- DTOs prevent direct exposure of JPA entities.
- `@Valid` triggers request validation.
- `@RestControllerAdvice` centralizes exception handling.
- `ProblemDetail` provides standardized error responses.
- Constructor injection improves dependency management.
- Controllers, services, and repositories should have separate responsibilities.
- Correct HTTP status codes make REST APIs predictable and consistent.

---

**Day 28 Topic:** AI-Assisted Spring Boot Development – Code Generation, REST API Design, DTOs, Validation, Exception Handling, and Code Review.