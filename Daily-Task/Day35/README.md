# Day 35 – SonarQube and AI-Assisted Testing

Hands-on folder: `D:\hcl-training\Daily-Task\Day35`
Reused Books API project: `D:\hcl-training\Daily-Task\Day34\books-api` *(no duplicate Books API project was created)*

---

## Status Summary (Honest Verification)

| Part | Status | Details |
|---|---|---|
| **Task 1 – Docker Compose & SonarQube config** | **Ready (Docker not installed on this PC)** | `docker-compose.yml`, `.env.example`, `.gitignore`, and `sonar-maven-plugin` are configured. Live container startup, dashboard scan, top-10 issue fixes, and Quality Gate verification are **pending Docker Desktop installation** — no scan results were invented. |
| **Task 2 – AI-Assisted Testing (`BookService`)** | **Completed & Verified** | 8 Arrange-Act-Assert unit tests reviewed and passing in `BookServiceTest.java`. |
| **Task 2 – Manual Mutation-Style Checks** | **Completed & Verified** | 2 controlled bugs introduced, **both detected and killed** by `BookServiceTest`, then `BookService.java` was restored and verified. |
| **Full Books API Build (`clean verify`)** | **Passing** | `0` Checkstyle violations, `18` tests passing (`0` failures), JaCoCo 70% `LINE` & `BRANCH` checks met. |

---

## 1. Day 35 Objectives
1. Run **SonarQube** locally using **Docker Compose** + **PostgreSQL**, scan the existing Maven **Books API**, inspect issues/hotspots, fix actionable issues, and understand the **Quality Gate**.
2. Use **AI-assisted unit testing** on `BookService`, critically review every test (mocks vs real logic, assertions, over-stubbing), and validate test strength using **manual mutation-style checks**.

---

## 2. What Is SonarQube?
**SonarQube** is a continuous code quality and security analysis server. Unlike Checkstyle (which mainly checks formatting/naming), SonarQube analyzes **bugs, security vulnerabilities, security hotspots, code smells, duplication, and technical debt**, and tracks quality over time on a web dashboard (`http://localhost:9000`).

---

## 3. SonarQube Architecture and Scanning Workflow
```text
Maven Books API (.\mvnw.cmd sonar:sonar)
        │
        ▼
SonarScanner for Maven (analyzes source, compiled bytecode & JaCoCo XML)
        │  HTTP + analysis token (-Dsonar.token)
        ▼
SonarQube Server (Docker container on 127.0.0.1:9000)
        │
        ▼
PostgreSQL Database (stores scan history, issues, Quality Gate status)
```

---

## 4. How SonarQube Runs Using Docker
- **Docker** runs SonarQube and PostgreSQL inside isolated containers without installing PostgreSQL or SonarQube directly on Windows.
- **Docker Compose** starts both containers together, creates an internal network (`db:5432`), manages startup order (`service_healthy`), and persists data via named volumes.

> **Why it wasn't started yet:** Running `docker --version`, `where.exe docker`, and checking `C:\Program Files\Docker\Docker\` confirmed **Docker Desktop is not installed on this machine**.

---

## 5. Important Docker Compose Configuration Details
File: [`docker-compose.yml`](docker-compose.yml)

| Setting | Purpose |
|---|---|
| `image: sonarqube:lts-community` | Official free Long-Term Support SonarQube edition |
| `image: postgres:15-alpine` | Lightweight official PostgreSQL image compatible with SonarQube |
| `127.0.0.1:9000:9000` | Exposes SonarQube **only on localhost**, not to other devices on the network |
| `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_DB` | Credentials loaded from `.env` (gitignored; template in [`.env.example`](.env.example)) |
| `SONAR_JDBC_URL/USERNAME/PASSWORD` | Connects SonarQube to the `db` container |
| `healthcheck` + `depends_on: service_healthy` | Ensures PostgreSQL is ready before SonarQube boots |
| Named volumes (`sonarqube_data`, `postgresql_data`, etc.) | Keeps projects, tokens, and scan history after container restarts |

---

## 6. How to Scan a Maven Project (After Installing Docker Desktop)
Configured in `D:\hcl-training\Daily-Task\Day34\books-api\pom.xml`:
- `sonar.projectKey=books-api`
- `sonar.projectName=Books API`
- `sonar.host.url=http://localhost:9000`
- Plugin: `org.sonarsource.scanner.maven:sonar-maven-plugin:4.0.0.4121` *(no token hardcoded in `pom.xml`!)*

Step-by-step once Docker Desktop is installed:
```powershell
# 1. Start SonarQube & PostgreSQL
cd D:\hcl-training\Daily-Task\Day35
Copy-Item .env.example .env
# Edit .env to set a strong POSTGRES_PASSWORD
docker compose up -d
docker compose ps

# 2. Open http://localhost:9000 (default first login: admin / admin -> change password)
# 3. Create Project -> Manually -> Key: books-api -> Generate a project token

# 4. Run tests (generates JaCoCo report) and scan with token passed via env var
cd D:\hcl-training\Daily-Task\Day34\books-api
$env:SONAR_TOKEN = "paste-your-generated-token-here"
.\mvnw.cmd clean verify sonar:sonar "-Dsonar.token=$env:SONAR_TOKEN"
```
**Key parameters:**
- `clean verify`: compiles code, runs Checkstyle, runs tests, generates JaCoCo report, and enforces the 70% threshold.
- `sonar:sonar`: invokes SonarScanner for Maven to upload analysis to `http://localhost:9000`.
- `-Dsonar.token=...`: authenticates the scan without storing secrets in Git.

---

## 7. Bugs vs Code Smells vs Vulnerabilities vs Security Hotspots

| Category | Meaning | Rating |
|---|---|---|
| **Bug** | Code likely to behave incorrectly or crash at runtime | Reliability (`A`–`E`) |
| **Code Smell** | Maintainability issue (harder to read/change, not necessarily broken) | Maintainability (`A`–`E`) |
| **Vulnerability** | Confirmed security weakness attackers can exploit | Security (`A`–`E`) |
| **Security Hotspot** | Security-sensitive code that needs **manual human review** (not always a real vulnerability!) | Reviewed separately |

---

## 8. What Is a Quality Gate?
A **Quality Gate** is a pass/fail checklist (default: *Sonar way*) applied after every scan — typically checking new/overall **coverage, duplications, bugs/reliability, vulnerabilities/security, and reviewed hotspots**. If any condition fails, the Quality Gate turns red (`FAILED`) so teams know not to merge/release until fixed.

---

## 9. What Is Technical Debt?
**Technical debt** is SonarQube's estimated time needed to fix all code smells (for example, `15min` or `2h`). It helps teams prioritize refactoring work before complexity slows down delivery.

---

## 10. How to Read SonarQube Results
When you open `http://localhost:9000` → **Projects** → **Books API** → **Issues**:
1. **Issue description:** Short rule message explaining what is wrong.
2. **Severity / impact:** `BLOCKER`, `CRITICAL`, `MAJOR`, `MINOR`, `INFO` (or Clean Code impact: High/Medium/Low).
3. **Affected file & line number:** Exact Java file and line highlighted inline.
4. **Recommended fix:** Click **Why is this an issue?** to view compliant vs non-compliant examples.
5. **Security Hotspots tab:** Review each hotspot manually and mark as **Safe** or **Fixed** (never blindly treat every hotspot as a vulnerability).

> **Note on Top 10 Issues:** Live SonarQube issue inspection and re-scanning could not run yet because Docker is not installed. Once you run the scan above, inspect the **Issues** and **Security Hotspots** tabs, fix only real actionable findings (do not invent bugs to hit 10), re-run `.\mvnw.cmd clean verify`, and re-scan.

---

## 11. What Is AI-Assisted Testing?
Using an AI tool (such as GitHub Copilot) to suggest unit tests from an existing service, then **critically reviewing, editing, and verifying** each test instead of accepting it blindly.

### Review of `BookServiceTest.java` (8 Tests)
Selected service: [`BookService.java`](../Day34/books-api/src/main/java/com/example/books/service/BookService.java) (in-memory `ArrayList` store + sequential `nextId`).

- **Arrange-Act-Assert (AAA):** Every test cleanly separates setup (*Arrange*), calling the method under test (*Act*), and checking outcomes (*Assert*).
- **What is mocked?** **Nothing** — `BookService` has no repository or external dependency, so calling `new BookService()` tests 100% real service logic directly without mocks or over-stubbing.
- **Test-by-test check:**
  1. `shouldReturnEmptyListWhenNoBooksAdded` — boundary: empty initial store → asserts `isEmpty()`.
  2. `shouldReturnNullWhenSearchingEmptyList` — boundary: lookup on empty list → asserts `null`.
  3. `shouldAddAndRetrieveBooksWithSequentialIds` — normal flow: checks `id` (`1L`, `2L`), `title`, `author`, `price` for **both** books and list ordering.
  4. `shouldReturnMatchingBookWhenMultipleBooksExist` — branch/filtering: searches `2L` (not first element!) and verifies exact fields so a hardcoded `books.get(0)` bug cannot pass.
  5. `shouldReturnNullWhenIdDoesNotExist` — missing data: `999L` → asserts `null`.
  6. `shouldReturnNullWhenIdIsNull` — invalid input: `null` ID → asserts `null` without throwing.
  7. `shouldThrowNullPointerExceptionWhenAddingNullBook` — exception behavior: documents current `addBook(null)` contract and confirms list stays empty.
  8. `shouldAssignSequentialIdEvenIfCallerProvidesId` — boundary: caller-supplied `99L` is overwritten with `1L`.

---

## 12. Testing Mocks vs Actual Service Logic
If you mock the class under test (or only assert that a mocked method returned the exact stubbed value), the test passes even when real business logic is broken. Always execute real service logic and assert returned values, state changes, or thrown exceptions.

---

## 13. Missing Assertions and Over-Stubbing
- **Missing assertions:** A test that only calls `service.addBook(...)` without asserting IDs, fields, or list size can pass even if the method does nothing.
- **Over-stubbing:** Configuring unnecessary `when(...).thenReturn(...)` rules makes tests brittle and hides what behavior actually matters.

---

## 14. What Is Manual Mutation-Style Testing?
Temporarily introducing a **tiny intentional bug** (a *mutant*) into production code, running the unit tests, and confirming that **at least one test fails** (*kills the mutant*). Then restoring the original code and re-running the full suite.

---

## 15. Actual Manual Mutation-Style Check Results

| # | Intentional Mutation in `BookService.java` | Test Run Result | Status | Failing Tests That Caught It |
|---|---|---|---|---|
| 1 | `book.setId(nextId++);` → `book.setId(nextId);` (stopped incrementing IDs) | `Tests run: 8, Failures: 2` | **Killed** | `shouldAddAndRetrieveBooksWithSequentialIds` (`expected <2> but was <1>`), `shouldReturnMatchingBookWhenMultipleBooksExist` (`expected not <null>`) |
| 2 | `book.getId().equals(id)` → `!book.getId().equals(id)` (inverted lookup filter) | `Tests run: 8, Failures: 4` | **Killed** | `shouldAssignSequentialIdEvenIfCallerProvidesId`, `shouldReturnMatchingBookWhenMultipleBooksExist` (`expected <2> but was <1>`), `shouldReturnNullWhenIdDoesNotExist`, `shouldReturnNullWhenIdIsNull` |

After restoring `BookService.java` to its original code, full verification ran cleanly:
- `.\mvnw.cmd clean verify` → **`0 Checkstyle violations`**, **`Tests run: 18, Failures: 0, Errors: 0, Skipped: 0`**, **`All coverage checks have been met.`** (`BUILD SUCCESS`).

---

## 16. Commands Used During the Hands-on
```powershell
# Check Docker availability
docker --version; docker compose version; docker info --format "{{.ServerVersion}}"

# Run expanded BookService unit tests
cd D:\hcl-training\Daily-Task\Day34\books-api
.\mvnw.cmd test "-Dtest=BookServiceTest"

# Run full verification (Checkstyle + Tests + JaCoCo report + 70% threshold)
.\mvnw.cmd clean verify

# After installing Docker Desktop:
cd D:\hcl-training\Daily-Task\Day35
Copy-Item .env.example .env
docker compose up -d
cd D:\hcl-training\Daily-Task\Day34\books-api
.\mvnw.cmd clean verify sonar:sonar "-Dsonar.token=$env:SONAR_TOKEN"
```

---

## 17. Problems Encountered and Solutions
1. **Docker not installed on this PC** → `docker` was not found in PATH or `C:\Program Files\Docker\Docker\`. Created `docker-compose.yml` + `.env.example` + Maven plugin config and documented exact commands without inventing fake scan results.
2. **Existing `BookServiceTest` only checked 2 scenarios** → Expanded to 8 Arrange-Act-Assert tests covering empty state, multi-book lookup, null ID, null book exception, and caller-supplied ID overwrite.

---

## 18. What I Learned
- **SonarQube complements Checkstyle & JaCoCo:** Checkstyle enforces style, JaCoCo measures coverage, and SonarQube tracks bugs, vulnerabilities, security hotspots, technical debt, and Quality Gates.
- **Security hotspots require review:** Not every hotspot is an exploitable vulnerability — review context first.
- **Good tests catch real bugs:** Manual mutation-style checks immediately prove whether unit tests verify real logic or only give a false sense of safety.
- **Never commit secrets:** Keep database passwords in `.env` (gitignored) and pass `SONAR_TOKEN` at runtime rather than hardcoding it in `pom.xml`.
