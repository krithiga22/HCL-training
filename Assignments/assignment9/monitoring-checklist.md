# Production Monitoring Checklist — StudentManagement API

A basic production monitoring checklist covering **availability**, **latency**, **errors**, and **resource use**, plus **log hygiene**.

---

## 1. Availability
- [ ] **Health endpoint:** Monitor `GET /actuator/health` every 30–60 seconds; alert if status is not `UP` for 2 consecutive checks.
- [ ] **Uptime & synthetic check:** Run a periodic lightweight check (e.g., `GET /api/students` returning `200`) from outside the server network.
- [ ] **Database connectivity:** Verify MySQL `student_management` connection check stays `UP` inside Actuator health.
- [ ] **Process restarts:** Alert on unexpected application restarts or crash loops (e.g., > 2 restarts in 15 minutes).
- [ ] **Deployment verification:** Confirm `StudentManagement application started successfully.` appears in logs after every release.

## 2. Latency
- [ ] **Response time percentiles:** Track `p50`, `p95`, and `p99` latency from `http.server.requests` (`/actuator/metrics/http.server.requests`).
- [ ] **Baseline targets (example):**
  - `GET /api/students` `p95 < 300 ms`
  - `POST / PUT / PATCH / DELETE` `p95 < 500 ms`
- [ ] **Alert threshold:** Warn if `p95 > 1000 ms` for 5 minutes; page if `p99 > 3000 ms`.
- [ ] **Slow queries & timeouts:** Set database connection/query timeouts so slow SQL never hangs all HTTP threads.

## 3. Errors
- [ ] **HTTP 5xx error rate:** Alert if `5xx` responses exceed `1%` of total requests over 5 minutes (critical if `> 5%`).
- [ ] **HTTP 4xx spikes:** Watch for sudden jumps in `400` (validation failures / malformed payloads) or `404` (broken clients/IDs).
- [ ] **ERROR log volume:** Monitor count of `ERROR` log entries (unexpected exceptions, DB constraint/connectivity failures).
- [ ] **Correlation ID tracing:** Confirm every `4xx`/`5xx` error response returns `correlationId` so support can trace exact log lines via `corr=<id>`.

## 4. Resource Use
- [ ] **CPU utilization:** Warn at `> 75%` sustained for 10 minutes; critical at `> 90%`.
- [ ] **JVM heap memory:** Monitor `/actuator/metrics/jvm.memory.used` vs `jvm.memory.max`; warn at `> 80%` heap after GC (possible memory leak).
- [ ] **GC pauses:** Monitor `/actuator/metrics/jvm.gc.pause` to ensure garbage collection is not stalling requests.
- [ ] **Disk space & log rotation:** Monitor disk free space (`disk.free` / warning `< 15%`); confirm `RollingFileAppender` archives rotate at `5MB`/daily and keep at most `7` days / `50MB`.
- [ ] **Database connection pool:** Track active vs max HikariCP connections (`hikaricp.connections.active`); alert if pool stays `> 85%` saturated.
- [ ] **Thread count:** Watch Tomcat/JVM thread counts for stuck or leaking threads.

## 5. Logging & Data-Sanitization Hygiene
- [ ] **No secrets in logs:** Passwords, `DB_PASSWORD`, API keys, tokens, and `Authorization` headers never appear in log files.
- [ ] **PII minimized:** Email addresses are masked (`a*****@example.com`), raw validation payloads are never logged.
- [ ] **MDC cleanup:** `CorrelationIdFilter` removes `correlationId` in `finally` to prevent ID leaks across pooled threads.
- [ ] **Minimal Actuator exposure:** Only `health` and `metrics` are exposed in production (`show-details=when_authorized`).
- [ ] **Access control & retention:** Restrict log file read access to authorized personnel and expire archives automatically after retention window.

---

## Quick Verification Commands
```powershell
# Health check
curl.exe http://localhost:8080/actuator/health

# Available metrics
curl.exe http://localhost:8080/actuator/metrics

# Specific HTTP latency / count metric
curl.exe http://localhost:8080/actuator/metrics/http.server.requests

# JVM memory metric
curl.exe http://localhost:8080/actuator/metrics/jvm.memory.used
```
