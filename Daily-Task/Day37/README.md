# Day 37 – Structured Logging + Monitoring Awareness

## 1. Objective of Day 37
Practice **structured JSON logging** and **basic application monitoring** in the existing Spring Boot **Books API** using:
- **SLF4J** (logging facade)
- **Logback** (logging implementation with JSON encoder and rolling file appender)
- **MDC** (`Mapped Diagnostic Context`) with a **Correlation ID** servlet filter
- **Email masking** to protect sensitive user data in logs
- **Spring Boot Actuator** (`/actuator/health` and `/actuator/metrics`)
- A simple **custom `HealthIndicator`** (`bookCatalog`)

No new API features, authentication changes, database changes, or external monitoring stacks (Docker, Prometheus, Grafana, ELK, Zipkin) were added.

---

## 2. What Is Structured Logging?
Structured logging writes each log entry as a **key-value data object** (typically **JSON**) instead of a free-form sentence.

Because every field has a clear name (`@timestamp`, `level`, `logger_name`, `message`, `correlationId`), log tools can easily **search, filter, sort, and group** logs without fragile regex parsing.

---

## 3. Normal Text Logging vs. JSON Logging

| Feature | Normal Text Logging | Structured JSON Logging |
|---|---|---|
| Format | Plain human-readable line | One valid JSON object per line |
| Easy for humans to read? | Yes | Slightly harder without a viewer |
| Easy for tools to search/filter? | Hard (needs regex) | Yes (filter directly by `level`, `correlationId`, etc.) |
| Handles extra metadata (MDC)? | Often gets messy | Added automatically as JSON fields |

**Example (Plain text):**
```text
2026-12-29 23:20:01 INFO BookController - Fetched all books count=2
```

**Example (JSON using Spring Boot's built-in `logstash` format):**
```json
{"@timestamp":"2026-12-29T17:50:01.123Z","@version":"1","message":"Fetched all books count=2","logger_name":"com.example.books.controller.BookController","thread_name":"http-nio-8080-exec-1","level":"INFO","level_value":20000,"correlationId":"day36-trace-001"}
```

---

## 4. What Are SLF4J and Logback?
- **SLF4J (Simple Logging Facade for Java):** The **interface** your Java code calls (`Logger`, `LoggerFactory.getLogger(...)`). Your code depends on SLF4J, not on a specific logging library.
- **Logback:** The default **implementation** included with Spring Boot. It actually formats the message and writes it to the console, a file, or a rolling archive.
- **Bonus:** Spring Boot `3.4+` / `4.x` includes `org.springframework.boot.logging.logback.StructuredLogEncoder` built in, so we get JSON (`logstash` format) with **zero extra logging dependencies**.

---

## 5. Log Levels
Ordered from **most detailed** to **most severe**:

| Level | When to Use | Example |
|---|---|---|
| `TRACE` | Very fine-grained step-by-step tracing (rarely enabled in production) | Loop iterations, raw parsing steps |
| `DEBUG` | Developer troubleshooting details (enabled when debugging) | Method arguments, cache hit/miss |
| `INFO` | Normal, meaningful application events | Request handled, book created |
| `WARN` | Something unexpected happened, but the app keeps running | Book ID not found (`404`) |
| `ERROR` | A serious failure that stopped an operation | Unhandled exception, service failure |

Setting a logger to `INFO` outputs `INFO`, `WARN`, and `ERROR` (and hides `DEBUG` and `TRACE`).

---

## 6. What Is MDC and Why Is Correlation ID Useful?
- **MDC (`Mapped Diagnostic Context`)** is a small **thread-local key-value map** managed by SLF4J. Values placed into MDC are automatically attached to every log message written on the same thread during that request.
- A **Correlation ID** is a unique ID (such as a UUID) tied to **one HTTP request**.
- **Why it is useful:** When 100 users hit the API at the same time, their log lines are mixed together. Filtering by `correlationId` shows **every single log line** belonging to that one request from start to finish.

---

## 7. How the Correlation ID Filter Works
File: `books-api/src/main/java/com/example/books/logging/CorrelationIdFilter.java`

1. Runs once per HTTP request (`OncePerRequestFilter`) with highest precedence.
2. Reads the incoming `X-Correlation-ID` header.
3. If missing or blank, generates a new `UUID`.
4. Stores it in MDC under key `correlationId`.
5. Adds `X-Correlation-ID` to the HTTP response header so the client/Postman can see it.
6. Calls `filterChain.doFilter(request, response)` and logs the request method, URI, and status.
7. In the `finally` block, calls `MDC.remove("correlationId")` so reused servlet threads **never leak** an old request's ID into the next request.

---

## 8. What Is a Rolling File Appender and Why Is It Needed?
A single log file that grows forever will eventually **fill up the server disk** and crash the application.

A **Rolling File Appender** (`RollingFileAppender` with `SizeAndTimeBasedRollingPolicy` in `logback-spring.xml`):
- Writes active logs to `logs/books-api.log`.
- Rotates the log into a compressed archive `logs/archive/books-api.<date>.<index>.log.gz`:
  - every **day** (`%d{yyyy-MM-dd}`), **or**
  - whenever the file reaches **`5MB`** (`<maxFileSize>5MB</maxFileSize>`).
- Keeps only the last **`7` days** (`<maxHistory>7</maxHistory>`).
- Caps total archived size at **`50MB`** (`<totalSizeCap>50MB</totalSizeCap>`).

---

## 9. Why Sensitive Data Must Not Appear Directly in Logs
Logs are often shared with developers, QA engineers, and monitoring tools—and kept for weeks. Logging plain-text sensitive data creates **security and privacy risks** (data leaks, compliance violations).

**Never log:**
- Passwords or password hashes
- JWT tokens, refresh tokens, API keys, or `Authorization` headers
- Full personal data such as unmasked emails, phone numbers, or card numbers

**Email Masking Utility:** `books-api/src/main/java/com/example/books/logging/EmailMasker.java`
- `EmailMasker.mask("krithiga@gmail.com")` -> `k*****@gmail.com`
- `EmailMasker.mask(null)` / blank / invalid -> `***`
- `EmailMasker.maskIfEmail("user")` -> `user` (leaves non-email text unchanged)

---

## 10. What Is Spring Boot Actuator?
**Spring Boot Actuator** (`spring-boot-starter-actuator`) adds ready-made **operational HTTP endpoints** to inspect whether a running Spring Boot application is healthy and how it is performing—without writing boilerplate monitoring code.

In `application.properties`, we expose **only** two endpoints (minimal attack surface):
```properties
management.endpoints.web.exposure.include=health,metrics
management.endpoint.health.show-details=always
```

---

## 11. What Are `/actuator/health` and `/actuator/metrics`?
- **`/actuator/health`:** Reports overall application status (`UP` or `DOWN`) plus individual components (such as `diskSpace`, `ping`, and our custom `bookCatalog`).
- **`/actuator/metrics`:** Lists available metric names (JVM memory, CPU, HTTP server requests, GC pauses, threads). You can inspect any specific metric via `/actuator/metrics/<metric-name>`, e.g. `/actuator/metrics/jvm.memory.used`.

---

## 12. What Is a Custom `HealthIndicator`?
A custom `HealthIndicator` lets your app report health for a **domain/application condition** of your choice.

File: `books-api/src/main/java/com/example/books/health/BookCatalogHealthIndicator.java`
- Registered with `@Component("bookCatalog")` -> shown as `components.bookCatalog` inside `/actuator/health`.
- Implements Spring Boot 4's `org.springframework.boot.health.contributor.HealthIndicator`.
- Reads `app.health.catalog-ready` from `application.properties`:
  - `true` -> returns `UP` with `"message": "Book catalog service is ready"`.
  - `false` -> returns `DOWN` with `"message": "Book catalog service is temporarily unavailable"`.

---

## 13. How to Run the Application
> Note: This project uses `SecurityConfig` with HTTP Basic authentication (`user` / `user123` or `admin` / `admin123`), left unchanged from the existing Books API.

```powershell
cd D:\hcl-training\Daily-Task\Day36\books-api
mvn clean verify
mvn spring-boot:run
```

To test the custom health indicator reporting `DOWN`:
```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--app.health.catalog-ready=false"
```

---

## 14. How to Test Correlation ID Using Postman
1. **Without header (UUID auto-generated):**
   - Method: `GET`
   - URL: `http://localhost:8080/api/books`
   - Auth: Basic Auth -> Username `user`, Password `user123`
   - Response Headers -> check `X-Correlation-ID` (contains a generated UUID).
2. **With custom header (reused):**
   - Method: `GET`
   - URL: `http://localhost:8080/api/books`
   - Auth: Basic Auth -> `user` / `user123`
   - Request Header: `X-Correlation-ID: my-postman-trace-101`
   - Response Header -> `X-Correlation-ID: my-postman-trace-101`.

---

## 15. How to Check JSON Logs and Rolling Log Files
- Active log file: `D:\hcl-training\Daily-Task\Day36\books-api\logs\books-api.log`
- Archived rotated files: `D:\hcl-training\Daily-Task\Day36\books-api\logs\archive\` (created when size > `5MB` or on next day)
- Filter for a specific correlation ID in PowerShell:
```powershell
Select-String -Path "logs\books-api.log" -Pattern "my-postman-trace-101"
```

---

## 16. How to Access Actuator Endpoints
Use Basic Auth (`user` / `user123`) in Postman or PowerShell:

```powershell
curl.exe -u user:user123 http://localhost:8080/actuator/health
curl.exe -u user:user123 http://localhost:8080/actuator/metrics
curl.exe -u user:user123 http://localhost:8080/actuator/metrics/jvm.memory.used
```

---

## 17. Expected Outputs (Examples)

**`/actuator/health` (when `app.health.catalog-ready=true`):**
```json
{
  "status": "UP",
  "components": {
    "bookCatalog": {
      "status": "UP",
      "details": {
        "catalogReady": true,
        "message": "Book catalog service is ready"
      }
    },
    "diskSpace": { "status": "UP" },
    "ping": { "status": "UP" }
  }
}
```

**`/actuator/metrics`:**
```json
{
  "names": [
    "application.ready.time",
    "jvm.memory.used",
    "http.server.requests",
    "system.cpu.usage"
  ]
}
```

**JSON log line with correlation ID:**
```json
{"@timestamp":"...","level":"INFO","logger_name":"com.example.books.logging.CorrelationIdFilter","message":"Handled request method=GET uri=/api/books status=200","correlationId":"my-postman-trace-101"}
```

**JSON log line with masked email:**
```json
{"@timestamp":"...","level":"INFO","logger_name":"com.example.books.logging.Day36LoggingMonitoringTest","message":"Sample notification target email=k*****@gmail.com","correlationId":"day36-mask-check"}
```

---

## Key Concepts to Explain to Your Trainer
1. **Why JSON logs?** Machine-searchable key-value pairs instead of fragile regex parsing.
2. **SLF4J vs. Logback:** Facade (API) vs. implementation (writer).
3. **Why `finally { MDC.remove(...); }`?** Servlet threads are reused from a pool; skipping cleanup causes cross-request ID leaks.
4. **Why rolling file appender?** Prevents unbounded disk growth by rotating by size/date and deleting old archives.
5. **Why mask emails and never log secrets?** Protects user PII and credentials from leaking into log files.
6. **Why minimal Actuator exposure?** Only exposing `health` and `metrics` reduces unnecessary operational exposure.
7. **Spring Boot 4 note:** `Health` / `HealthIndicator` live in `org.springframework.boot.health.contributor`, and `StructuredLogEncoder` is built directly into Spring Boot (`org.springframework.boot.logging.logback.StructuredLogEncoder`).
