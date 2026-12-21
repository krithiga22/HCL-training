# Assignment 7 – Spring Security and JWT

Project path: `D:\hcl-training\Assignments\assignment7`

---

## 1. Assignment Objective
Assignment 7 — Spring Security and JWT
1. Draw and explain the login-to-protected-request flow for a token-based application.
2. Configure one public endpoint and at least two protected endpoints.
3. Implement role-based authorization for two roles, such as ADMIN and STUDENT.
4. Explain token expiry, signature validation, and refresh-token risks.
5. Review a sample security configuration and list at least five possible weaknesses or missing controls.

## 2. Technologies and Dependencies
- Java `21`, Spring Boot `3.4.4`, Maven
- `spring-boot-starter-web`, `spring-boot-starter-security`, `spring-boot-starter-validation`
- JJWT `0.12.6` (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`)

## 3. Small Architecture
```text
assignment7/
├── pom.xml
├── src/main/java/com/example/security/
│   ├── Assignment7Application.java
│   ├── config/SecurityConfig.java            # Filter chain, BCrypt, test users, 401/403 JSON
│   ├── controller/AuthController.java        # Public, login, refresh, admin, student, profile endpoints
│   ├── security/
│   │   ├── JwtService.java                   # Create & validate access/refresh JWTs
│   │   └── JwtAuthenticationFilter.java      # Reads Bearer token & populates SecurityContext
│   ├── dto/
│   │   ├── LoginRequest.java                 # username, password
│   │   └── TokenResponse.java                # tokenType, accessToken, refreshToken, expiresInSeconds, username, role
│   └── service/AuthService.java              # Login & refresh token logic
├── src/main/resources/
│   ├── application.properties
│   └── application-local.properties.example  # Secret template (real local file is gitignored)
├── security-flow.md
├── security-review-checklist.md
└── README.md
```

## 4. Login-to-Protected-Request Flow
See the full Mermaid diagram and step-by-step explanation in [`security-flow.md`](security-flow.md).
Summary: `POST /api/auth/login` verifies BCrypt credentials → returns `accessToken` + `refreshToken` → client sends `Authorization: Bearer <accessToken>` → `JwtAuthenticationFilter` verifies token & sets `SecurityContextHolder` → Spring checks role rules.

## 5. JWT Structure
A JWT consists of 3 Base64URL parts separated by dots: `HEADER.PAYLOAD.SIGNATURE`
- **Header:** Algorithm (`HS256`) and token type (`JWT`).
- **Payload:** Claims such as `sub` (username), `type` (`access` / `refresh`), `roles`, `iat` (issued at), and `exp` (expiration).
- **Signature:** Cryptographic HMAC-SHA256 hash generated using the server's `jwt.secret`.

## 6. Public vs Protected Endpoints
- **Public (`permitAll()`):** `GET /api/public/welcome`, `POST /api/auth/login`, `POST /api/auth/refresh`
- **Protected (valid JWT required):** `GET /api/admin/dashboard`, `GET /api/student/dashboard`, `GET /api/profile`

## 7. `ADMIN` vs `STUDENT` Roles
Test credentials only (BCrypt-encoded at startup in `SecurityConfig`):

| Username | Password | Role | Allowed Protected Endpoints |
|---|---|---|---|
| `admin` | `admin123` | `ADMIN` (`ROLE_ADMIN`) | `/api/admin/dashboard`, `/api/profile` |
| `student` | `student123` | `STUDENT` (`ROLE_STUDENT`) | `/api/student/dashboard`, `/api/profile` |

## 8. Token Expiry, Signature Validation & Refresh-Token Risks
- **Expiration:** Access token = **5 minutes** (`300000` ms); Refresh token = **24 hours** (`86400000` ms). An expired token throws `ExpiredJwtException` and returns **401 Unauthorized**.
- **Signature validation:** Changing even one character invalidates the HS256 signature and returns **401 Unauthorized** (`"Invalid or tampered JWT token"`).
- **Access vs Refresh token:** Access tokens are short-lived and sent on every API call. Refresh tokens are long-lived and used only at `/api/auth/refresh` to issue a new access token (and cannot be used directly on protected APIs because `type` must be `"access"`).
- **Refresh-token risks:** Because a refresh token lasts longer, if someone steals it they can mint new access tokens until it expires (without server-side revocation/rotation). Keep refresh tokens strictly on secure storage (HTTPS, `HttpOnly` cookies in real apps) and never expose them in URLs or logs.

## 9. API Endpoints & Sample Requests / Responses

| Method & URL | Access | Sample Request / Header | Expected Status & Response |
|---|---|---|---|
| `GET /api/public/welcome` | Public | None | `200 OK` — `{"message":"Welcome! This endpoint is public and does not require a JWT."}` |
| `POST /api/auth/login` | Public | `{"username":"admin","password":"admin123"}` | `200 OK` — `{"tokenType":"Bearer","accessToken":"...","refreshToken":"...","expiresInSeconds":300,"username":"admin","role":"ROLE_ADMIN"}` |
| `POST /api/auth/refresh` | Public | `{"refreshToken":"<refreshToken>"}` | `200 OK` — returns new `accessToken` |
| `GET /api/admin/dashboard` | `ADMIN` | `Authorization: Bearer <adminToken>` | `200 OK` (`403` for `STUDENT`, `401` if unauthenticated) |
| `GET /api/student/dashboard` | `STUDENT` | `Authorization: Bearer <studentToken>` | `200 OK` (`403` for `ADMIN`, `401` if unauthenticated) |
| `GET /api/profile` | `ADMIN`, `STUDENT` | `Authorization: Bearer <token>` | `200 OK` (`401` if missing/expired/tampered) |

## 10. Postman Testing Steps
1. `GET http://localhost:8080/api/public/welcome` → `200 OK` (no auth needed).
2. `GET http://localhost:8080/api/profile` without header → `401 Unauthorized`.
3. `POST http://localhost:8080/api/auth/login` with `admin` / `admin123` → copy `accessToken` & `refreshToken`.
4. `GET http://localhost:8080/api/admin/dashboard` with `Authorization: Bearer <adminToken>` → `200 OK`.
5. `GET http://localhost:8080/api/student/dashboard` with `Authorization: Bearer <adminToken>` → `403 Forbidden`.
6. Repeat login with `student` / `student123`: `/api/student/dashboard` → `200 OK`, `/api/admin/dashboard` → `403 Forbidden`.
7. Modify 1 character in the token → `401 Unauthorized` (`"Invalid or tampered JWT token"`).
8. After 5 minutes (expired access token) → `401 Unauthorized`, then `POST http://localhost:8080/api/auth/refresh` with `{"refreshToken":"<refreshToken>"}` → `200 OK` with a new `accessToken`.

## 11. Security Review Checklist Summary
See [`security-review-checklist.md`](security-review-checklist.md) for the flawed configuration and 6 reviewed weaknesses (rule order, `anyRequest().permitAll()`, `NoOpPasswordEncoder`, hardcoded secret/password, double `ROLE_` prefix, missing `@EnableMethodSecurity` / stateless session policy).

## 12. How to Run
```powershell
cd D:\hcl-training\Assignments\assignment7
mvn spring-boot:run
```
*(If port `8080` is busy, run `mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"`. Note: `application-local.properties` holds the local JWT secret and is gitignored; see `application-local.properties.example` if cloning fresh.)*
