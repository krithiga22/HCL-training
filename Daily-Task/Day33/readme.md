# Day 33 – Integration Testing and Refactoring

## 1. Topics Learned

### MockMvc Testing
- Tested REST API endpoints without starting a real web server.
- Used `@WebMvcTest` to test the controller layer.
- Used `MockMvc` to perform HTTP requests.
- Used `@MockitoBean` to mock service dependencies.
- Verified HTTP response status codes.
- Tested request validation and security rules.

### HTTP Status Code Testing

Tested the following responses:

| Status | Meaning | Test scenario |
|---|---|---|
| 200 | OK | Successfully retrieve books |
| 201 | Created | Successfully create a book |
| 400 | Bad Request | Invalid request body |
| 401 | Unauthorized | Request without authentication |
| 403 | Forbidden | User without required role |
| 404 | Not Found | Book does not exist |

### Integration Testing
- Learned the difference between unit, controller-slice, and integration testing.
- Used `@SpringBootTest` to load the Spring application context.
- Used Testcontainers to run a real MySQL database inside a Docker container.
- Used `@Testcontainers` and `@Container` to manage the container lifecycle.
- Used `@DynamicPropertySource` to configure database connection properties dynamically.
- Verified that the MySQL container starts successfully.

### Docker and Testcontainers
- Learned why Docker is required for Testcontainers.
- Pulled the MySQL Docker image.
- Connected Testcontainers to Docker Desktop.
- Learned how Testcontainers provides an isolated database environment for integration tests.

## 2. Technologies Used

- Java 21
- Spring Boot
- Spring MVC
- Spring Security
- Spring Validation
- JUnit 5
- Mockito
- MockMvc
- Testcontainers
- MySQL 8
- Docker
- Maven

## 3. Testing Commands

Run all tests:

```bash
mvn clean test
```

Run only controller tests:

```bash
mvn -Dtest=BookControllerTest test
```

Run only integration tests:

```bash
mvn -Dtest=BooksIntegrationTest test
```

## 4. Test Results

- Total tests passed: 7
- Failures: 0
- Errors: 0
- Build status: SUCCESS

## 5. Key Learnings

- MockMvc helps test controller endpoints without starting a real HTTP server.
- Mockito helps isolate the controller from its service dependency.
- `@WebMvcTest` focuses on the web layer.
- `@SpringBootTest` loads the full Spring application context.
- Testcontainers provides real database environments for integration testing.
- Docker allows tests to run against isolated database containers.
- Automated tests help identify regressions when application code changes.

