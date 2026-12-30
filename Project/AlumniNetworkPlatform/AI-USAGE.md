# AI Usage Log – Alumni Network Platform

This file documents AI-assisted architecture planning, code generation, manual verification, test results, and corrections made throughout the project.

## Phase 1: Initial Microservices Skeleton
- **Initial Setup:** Created the `AlumniNetworkPlatform` directory tree and initialized `backend/user-service` with Spring Boot `3.4.4`.
- **Verification:** Ran `mvn clean verify` on `user-service` (`Tests run: 1, Failures: 0, Errors: 0`).

## Phase 2: Conversion to Modular Monolithic Architecture + MySQL + Flyway
- **Architecture Change:** Converted from 7 separate microservice folders to a single Spring Boot Maven application (`backend/pom.xml`, `AlumniApplication.java`, port `8080`) with 6 logically isolated business modules (`user`, `profile`, `event`, `job`, `mentorship`, `notification`) and 1 shared MySQL database (`alumni_network_db`).
- **Database Schema:** Created Flyway migrations (`V1__init_schema.sql` for 18 tables + `V2__seed_roles.sql` for 4 roles) with `spring.jpa.hibernate.ddl-auto=validate`.
- **Verification:**
  - `mvn clean verify` (using H2 `MODE=MySQL` + Flyway + `ddl-auto=validate`) passed 4/4 tests (`AlumniApplicationTests`, `UserRepositoryTest`) and generated the JaCoCo report.
  - Live MySQL startup probe reached `MySQL80` on `localhost:3306` and reported `SQL State 28000 / Error Code 1045: Access denied for user 'root'@'localhost'` because `DB_PASSWORD` was not set in the session environment.

## Phase 3: Security, JWT, IDOR Prevention, Refactoring, Testing & Code Quality

### Implemented Changes
- **Authentication & Authorization (Req 1–2):** Added `CustomUserDetailsService`, `JwtService` (HS256 access/refresh with `jti`, `type`, SHA-256 `hashToken`), `JwtAuthenticationFilter`, `CustomAuthenticationEntryPoint`, `CustomAccessDeniedHandler`, `CurrentUserService`, `RefreshToken` + `RefreshTokenRepository` (`V5__add_refresh_tokens.sql`), `AuthService`, and `AuthController` (`/api/v1/auth/{login,refresh,logout,me}`). Updated `SecurityConfig` with CORS, `STATELESS` sessions, explicit public/ADMIN/EVENT_REVIEWER/ALUMNI rules, `@PreAuthorize` on controllers, and removed trusted caller-supplied `adminUserId`/`reviewerId`/`actorUserId` fields.
- **Security Bug Caught & Fixed:** `SecurityJwtIntegrationTest` caught a transaction-rollback bug in `AuthService.refresh(...)` where throwing `BadCredentialsException` rolled back `revokeAllActiveByUserId(...)` during revoked-token reuse detection. Fixed with `@Transactional(noRollbackFor = BadCredentialsException.class)` and `@Modifying(flushAutomatically = true, clearAutomatically = true)` on `RefreshTokenRepository.revokeAllActiveByUserId(...)`.
- **Refactoring (Req 7):** Refactored `JobServiceImpl` (`453` -> `403` lines) and `EventServiceImpl` (`380` -> `359` lines) using `CurrentUserService` and `PaginationUtils.buildDescDefaultPageable(...)`. Prepared PR description in `docs/PR-REFACTORING.md` (no GitHub PR opened).
- **Formatting, Checkstyle & Coverage Gate (Req 8–9):** Added `checkstyle.xml`, `formatter-maven-plugin:2.26.0`, `maven-checkstyle-plugin:3.6.0`, `CONTRIBUTING.md` (fixed `.\mvn` typo), `sonar-maven-plugin:4.0.0.4121`, and JaCoCo `check-service-layer-coverage` (`LINE` `>= 0.70` on `com/alumni/*/service/*ServiceImpl.class` and `com/alumni/auth/service/AuthService.class`). Pinned `<testcontainers.version>1.20.4</testcontainers.version>` in `pom.xml` to match locally cached artifacts.
- **Testing (Req 4–6):** Added `PaginationUtilsTest` (`@ParameterizedTest` — no Strategy pattern existed in the repo), Mockito unit tests (`User`, `Profile`, `Event`, `Job`, `Mentorship`, `Notification`, `Auth`), `SecurityJwtIntegrationTest`, `MySqlTestcontainersIntegrationTest` (`@Testcontainers(disabledWithoutDocker = true)`), and updated all 6 existing `*ControllerIntegrationTest` classes plus `TransactionBehaviorIntegrationTest` to authenticate.

### Verified Build & Test Results (Recorded Verbatim)
- `mvn -o formatter:validate`: **PASSED** (`155` files processed, `0` failed, `0` unformatted).
- `mvn -o checkstyle:check`: **PASSED** (`0` Checkstyle violations).
- `mvn -o compile` / `testCompile`: **PASSED** (`136` main source files, `19` test source files after fixing `TransactionBehaviorIntegrationTest`).
- `mvn -o formatter:validate verify` (before final 4 test fixes): `Tests run: 65, Failures: 4, Errors: 0, Skipped: 1` (`MySqlTestcontainersIntegrationTest` skipped — Docker not installed). All 4 failures were subsequently fixed in:
  - `AuthService.java` (`noRollbackFor = BadCredentialsException.class`)
  - `RefreshTokenRepository.java` (`flushAutomatically = true, clearAutomatically = true`)
  - `NotificationServiceImplTest.java` (`times(2)`)
  - `UserControllerIntegrationTest.java` (persisted `admin@alumni.edu` in DB)
- **Final post-fix re-run:** Pending manual execution (server restarted during final `task-3174` and subsequent unsandboxed Maven run was declined). Run:
  ```powershell
  cd D:\hcl-training\Project\AlumniNetworkPlatform\backend
  mvn -o formatter:format "-Dcheckstyle.skip=true"
  mvn -o formatter:validate clean verify
  ```
- **JaCoCo Baseline (before new tests):** Line `84.1%` (`1519/1806`), Branch `50.4%` (`171/339`), Instruction `80.5%` (`6597/8197`). Post-test `jacoco.csv` will be generated after the final `mvn -o formatter:validate clean verify` run completes.

### Pending Manual / External Items

#### Req 3 — GitHub Copilot Review of `SecurityConfig.securityFilterChain(...)` (`PENDING`)
> Interactive Copilot invocation is unavailable in this environment. Paste this prompt into GitHub Copilot Chat with `SecurityConfig.java` open:
```text
Review SecurityConfig.securityFilterChain(HttpSecurity http) in AlumniNetworkPlatform/backend/src/main/java/com/alumni/config/SecurityConfig.java for Spring Security 6 / Spring Boot 3.4.4 risks:
1. Public endpoints (POST /api/v1/users, /api/v1/auth/login, /api/v1/auth/refresh, /api/v1/auth/logout, GET /actuator/health, Swagger UI).
2. CSRF disabled with stateless JWT Bearer tokens and CORS allowCredentials(true).
3. Ordering of requestMatchers rules (ADMIN, EVENT_REVIEWER, ALUMNI/ADMIN, authenticated fallback, anyRequest().authenticated()).
4. Exception handling (CustomAuthenticationEntryPoint, CustomAccessDeniedHandler) and JwtAuthenticationFilter placement before UsernamePasswordAuthenticationFilter.
5. Check whether any endpoint should be restricted further or could leak sensitive data.
Report each finding with Severity, Risk, and Recommended Fix.
```

#### Req 10 — SonarQube Live Scan & Quality Gate (`BLOCKED` — Docker Desktop not installed)
> Docker is absent from `PATH` and `C:\Program Files\Docker\Docker\`. Once Docker Desktop is installed and running:
```powershell
cd D:\hcl-training\Daily-Task\Day35
docker compose up -d
# Create project key 'alumni-network-backend' at http://localhost:9000 and generate a token
$env:SONAR_TOKEN = "<your-generated-token>"
cd D:\hcl-training\Project\AlumniNetworkPlatform\backend
mvn clean verify sonar:sonar "-Dsonar.token=$env:SONAR_TOKEN"
```

#### Req 11 — GitHub Copilot Unit Tests for Lowest-Coverage Class (`PENDING`)
> Run `mvn -o formatter:validate clean verify` first, inspect `target/site/jacoco/jacoco.csv` sorted by lowest `LINE_COVERED / (LINE_COVERED + LINE_MISSED)` ratio (historically `MentorshipServiceImpl` / `JobServiceImpl` branch hotspots; before new tests, branch coverage hotspots were `JobServiceImpl` `38/92` and `MentorshipServiceImpl` `24/64`), then run this prompt in GitHub Copilot Chat:
```text
Analyze <LowestCoverageClass>.java and its existing test class <LowestCoverageClass>Test.java in AlumniNetworkPlatform/backend.
Generate meaningful JUnit 5 + Mockito unit tests using @ExtendWith(MockitoExtension.class), @Mock, and @InjectMocks (never mock the class under test) covering:
1. Every uncovered branch, conditional statement, and exception path reported by target/site/jacoco/jacoco.csv.
2. Invalid inputs, missing records (ResourceNotFoundException), conflict/business rules (DuplicateResourceException / BusinessRuleException), and IDOR/ownership denials (ForbiddenOperationException).
3. Strict Arrange-Act-Assert structure with assertions on real return values and state changes.
```
