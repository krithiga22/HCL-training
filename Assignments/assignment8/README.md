# Assignment 8 — Backend Testing and Code Quality

Project location: `D:\hcl-training\Assignments\assignment8\StudentManagement`
*(Copied from `assignment6\StudentManagement` so Assignment 6 remains untouched.)*

---

## 1. Six-Requirement Completion Checklist

| # | Requirement | Implementation File(s) | Verification Result |
|---|---|---|---|
| 1 | **JUnit 5 Unit Testing** (`@Test`, `@BeforeEach`, assertions) | [`GradeCalculator.java`](StudentManagement/src/main/java/com/example/studentmanagement/service/GradeCalculator.java)<br>[`GradeCalculatorTest.java`](StudentManagement/src/test/java/com/example/studentmanagement/service/GradeCalculatorTest.java) | Passed (`5` standard `@Test` cases) |
| 2 | **Parameterized Boundary-Value Testing** (`0, 49, 50, 74, 75, 100`) | [`GradeCalculatorTest.java`](StudentManagement/src/test/java/com/example/studentmanagement/service/GradeCalculatorTest.java) | Passed (`6` `@CsvSource` + `4` `@ValueSource` = `10` cases; `15` total in `GradeCalculatorTest`) |
| 3 | **Mockito Service Tests** (`@Mock`, `@InjectMocks`, `when`/`thenReturn`, `verify`) | [`StudentServiceTest.java`](StudentManagement/src/test/java/com/example/studentmanagement/service/StudentServiceTest.java) | Passed (`Tests run: 9, Failures: 0, Errors: 0`) |
| 4 | **Integration / MockMvc REST Endpoint Test** | [`StudentControllerIntegrationTest.java`](StudentManagement/src/test/java/com/example/studentmanagement/StudentControllerIntegrationTest.java) | Passed (`Tests run: 2, Failures: 0, Errors: 0`) |
| 5 | **JaCoCo Code Coverage Report** | [`pom.xml`](StudentManagement/pom.xml)<br>[`target/site/jacoco/index.html`](StudentManagement/target/site/jacoco/index.html) | Generated (**`90.3%` line**, **`70.8%` branch**) |
| 6 | **Code Quality Scan** | [`checkstyle.xml`](StudentManagement/checkstyle.xml)<br>SonarQube note below *(Docker not installed)* | Real Checkstyle scan executed (**`3` `LineLength` code smells**) |

**Total Automated Tests:** **`Tests run: 26, Failures: 0, Errors: 0, Skipped: 0`**

---

## 2. Task 1 & Task 2 — JUnit 5 & Parameterized Testing

### Concepts
- **`@BeforeEach`:** Runs before every test method so each test starts with a clean `GradeCalculator` instance.
- **`@Test` & assertions:** `assertEquals` verifies returned values; `assertThrows` verifies exceptions and messages.
- **Why parameterized tests help for boundary-value testing:** Bugs often hide right at edges (`49` vs `50`, `74` vs `75`, `0`, `100`). `@ParameterizedTest` with `@CsvSource` runs the exact same test logic for every boundary pair without copy-pasting 6 identical test methods.

### Rules Tested in `GradeCalculator`
- `0–49` → `"F"`
- `50–74` → `"B"`
- `75–100` → `"A"`
- `< 0` or `> 100` → throws `IllegalArgumentException`
- Invalid boundaries tested with `@ValueSource`: `-1, -50, 101, 150`.

---

## 3. Task 3 — Mockito (`StudentServiceTest`)

- Uses `@ExtendWith(MockitoExtension.class)`.
- Mocks **`StudentRepository`** (`@Mock`) — never mocks `StudentService` itself (`@InjectMocks` creates the real service with the mocked repository injected).
- Uses `when(...).thenReturn(...)` to simulate repository responses (present, empty, saved) and `verify(...)` / `never()` to confirm repository interactions.
- Uses `ReflectionTestUtils.setField(student, "id", ...)` so the existing `Student` entity remains unmodified.
- Scenarios covered:
  - `getAllStudents()` maps entities to DTOs.
  - `getStudentById()` when present and when missing (`StudentNotFoundException`).
  - `createStudent()` trims whitespace and saves.
  - `updateStudent()` updates all fields.
  - `patchStudent()` rejects empty patch without hitting DB (`never()`), and updates only supplied fields.
  - `deleteStudent()` deletes when found, throws `StudentNotFoundException` without calling `delete()` when missing.

---

## 4. Task 4 — MockMvc Integration Testing (`StudentControllerIntegrationTest`)

Reuses the existing `@SpringBootTest` + `@AutoConfigureMockMvc` + `@Transactional` test using in-memory H2 (`src/test/resources/application.properties`):
- Verifies HTTP status codes (`200`, `201`, `204`, `400`, `404`), JSON fields, validation errors, `PUT`, `PATCH`, and `DELETE` across all 6 `/api/students` endpoints.
- Spring Security is **not** enabled in `StudentManagement`, so no auth bypass was needed.

---

## 5. Task 5 — JaCoCo Code Coverage

### Actual Coverage Results (`target/site/jacoco/jacoco.csv`)

| Scope | Covered / Total | Ratio |
|---|---|---|
| **Line Coverage (`LINE`)** | `140 / 155` | **`90.3%`** |
| **Branch Coverage (`BRANCH`)** | `17 / 24` | **`70.8%`** |
| **Instruction Coverage** | `462 / 513` | **`90.1%`** |

Key class highlights:
- `GradeCalculator`: `8/8` lines (`100%`), `8/8` branches (`100%`)
- `StudentController`: `11/11` lines (`100%`)
- `Student`: `21/21` lines (`100%`)
- `StudentService`: `46/49` lines (`93.9%`), `9/16` branches (`56.3%`) — `7` missed branches come from partial-field `if` combinations inside `patchStudent()`
- Uncovered lines: `StudentManagementApplication.main()` (`2`), `GlobalExceptionHandler` (`4`), `StudentPatchRequest` (`4`), `StudentService` (`3`), `StudentResponse` (`2`)

### What Coverage Measures vs Does NOT Prove
- **Measures:** Which lines, instructions, methods, and decision branches executed during tests.
- **Does NOT prove:**
  - Business correctness (wrong expected values still count as "covered").
  - Absence of bugs or missing requirements.
  - Strength of assertions (a test with no `assert*` still inflates coverage).

### How to Open the HTML Report
```powershell
Start-Process "D:\hcl-training\Assignments\assignment8\StudentManagement\target\site\jacoco\index.html"
```

---

## 6. Task 6 — Code Quality Scan

### Tool Availability Check
- **SonarQube / Docker:** **Not installed on this machine** (`docker` is not present in PATH or `C:\Program Files\Docker\Docker\`). No SonarQube scan results were invented.
  - *Simplest way to run SonarQube later:* Reuse `D:\hcl-training\Daily-Task\Day35\docker-compose.yml` after installing Docker Desktop, then run `mvn clean test sonar:sonar -Dsonar.projectKey=student-management -Dsonar.host.url=http://localhost:9000 -Dsonar.token=$env:SONAR_TOKEN`.
- **Checkstyle (`maven-checkstyle-plugin:3.6.0`):** Available locally and executed!

### Actual Checkstyle Scan Findings (`mvn -o checkstyle:check`)

| # | File & Line | Rule | Category | Severity | Finding |
|---|---|---|---|---|---|
| 1 | `StudentController.java:98` | `LineLength` | Code Smell | Minor | Line is `161` characters (max `120`) — Swagger example JSON |
| 2 | `StudentController.java:135` | `LineLength` | Code Smell | Minor | Line is `164` characters (max `120`) — Swagger example JSON |
| 3 | `StudentPatchRequest.java:8` | `LineLength` | Code Smell | Minor | Line is `122` characters (max `120`) — class description |

- **Bugs found:** `0` *(Checkstyle checks style/convention rules, not runtime bugs)*
- **Vulnerabilities found:** `0` *(requires a security analyzer such as SonarQube)*
- **Security Hotspots found:** `0` *(requires SonarQube manual review)*
- **Code Smells found:** `3` (`Minor` — `LineLength`)

### Difference Between Categories
- **Bug:** Code likely to behave wrongly or crash at runtime.
- **Vulnerability:** Exploitable security weakness.
- **Security Hotspot:** Security-sensitive code needing manual human review.
- **Code Smell:** Maintainability/readability issue that does not immediately break functionality.

*(Severities supported by SonarQube: `Blocker`, `Critical`, `Major`, `Minor`, `Info`.)*

---

## 7. Commands Used

```powershell
cd D:\hcl-training\Assignments\assignment8\StudentManagement

# Run all 26 tests + generate JaCoCo report (offline uses cached dependencies)
mvn -o clean test

# Run Checkstyle code-quality scan
mvn -o checkstyle:check

# Open JaCoCo HTML coverage report in browser
Start-Process "D:\hcl-training\Assignments\assignment8\StudentManagement\target\site\jacoco\index.html"
```
