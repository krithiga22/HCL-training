# Assignment 9 — Logging and Monitoring

## Objective
Add clean **SLF4J + Logback** diagnostic logging, **correlation ID tracking**, **sensitive-data sanitization**, and a **basic production monitoring checklist** to the `StudentManagement` Spring Boot application.

---

## Completed Requirements

| # | Requirement | Implementation |
|---|---|---|
| 1 | Add SLF4J logging to a Spring Boot application | Added SLF4J + Logback (`logback-spring.xml`) with rolling file appender (`logs/student-management.log`, `5MB`/daily rotation, `7` days history, `50MB` cap) in `StudentManagement/`. |
| 2 | Choose appropriate log levels | `INFO`: startup & normal CRUD (`StudentManagementApplication`, `StudentService`, `CorrelationIdFilter`); `DEBUG`: low-level lookup trace; `WARN`: validation failures, empty PATCH, malformed JSON, type mismatch, 404 not found; `ERROR`: database constraint and unexpected service failures (`GlobalExceptionHandler`). |
| 3 | Include request/correlation ID in diagnostic logs | `CorrelationIdFilter` reads `X-Correlation-ID` (generates a UUID if missing), puts it in SLF4J `MDC` (`corr=...`), echoes it in the response header and `ErrorResponse.correlationId`, records `durationMs`, and clears `MDC` in `finally`. |
| 4 | Remove passwords, tokens, and unnecessary PII from logs | `LogSanitizer` masks emails (`ananya.sharma@example.com` -> `a*****@example.com`) and redacts `password`, `token`, `secret`, `authorization` values. Replaced hardcoded `DB_PASSWORD` in `application.properties` with `${DB_PASSWORD:}`. `GlobalExceptionHandler` logs only failed field names (never raw request bodies) and logs sanitized exception message + origin instead of unsanitized stack-trace text. |
| 5 | Basic production monitoring checklist | Created [monitoring-checklist.md](monitoring-checklist.md) covering **availability**, **latency**, **errors**, **resource use**, and **log hygiene**, plus minimal Spring Boot Actuator exposure (`health,metrics`). |

---

## Submission Deliverables
1. **Sanitized Log Extract:** [sanitized-log-sample.log](sanitized-log-sample.log)
2. **Production Monitoring Checklist:** [monitoring-checklist.md](monitoring-checklist.md)
3. **Spring Boot Implementation:** [StudentManagement/](StudentManagement/)

### What Our Sanitization Test Caught & Fixed
During verification, `LoggingAndMonitoringTest` caught a real secret leak: passing the raw `Exception` object (`ex`) to `LOGGER.error(..., ex)` printed `RuntimeException: Downstream error token=fake-jwt-abc` inside the stack trace even though `ex.getMessage()` was redacted in the log message. Updating `GlobalExceptionHandler.handleUnexpectedFailure` to log the sanitized message plus the top stack frame (`origin=...`) eliminated the leak.

---

## How to Run and Verify

```powershell
cd D:\hcl-training\Assignments\assignment9\StudentManagement
mvn -o clean test
```

To run the application against local MySQL:
```powershell
$env:DB_PASSWORD = "<your-mysql-password>"
mvn spring-boot:run
```

Then test with Postman or PowerShell:
- `GET http://localhost:8080/api/students` (check `X-Correlation-ID` header generated automatically)
- `POST http://localhost:8080/api/students` with header `X-Correlation-ID: my-req-1` (check masked email in `logs\student-management.log`)
- `GET http://localhost:8080/actuator/health`
- `GET http://localhost:8080/actuator/metrics`
