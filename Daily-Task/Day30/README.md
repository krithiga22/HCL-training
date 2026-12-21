# Day 30 – JWT Authentication (Books API)

Project path: `D:\hcl-training\Daily-Task\Day30\books-api`

---

## 1. Objective
Add basic stateless **JWT (JSON Web Token)** authentication to the Books API using three endpoints:
- `POST /auth/login`
- `POST /auth/refresh`
- `POST /auth/logout`

## 2. What is JWT?
A **JWT** is a compact, signed string sent in HTTP headers (`Authorization: Bearer <token>`) to prove who the user is without storing sessions on the server.

## 3. JWT Structure
A JWT has 3 Base64URL parts separated by dots (`.`): `HEADER.PAYLOAD.SIGNATURE`
1. **Header:** Algorithm (`HS256`) and token type (`JWT`).
2. **Payload:** Claims — username (`sub`), `type` (`access` / `refresh`), `roles`, issued time (`iat`), expiry (`exp`).
3. **Signature:** Hash created from `header + "." + payload` using the server's **signing secret** (`jwt.secret`).

## 4. Access Token vs Refresh Token
| Token | Purpose | Expiry | Contains `roles`? |
|---|---|---|---|
| **Access Token** | Sent on every API request | **5 minutes** (`300000` ms) | Yes |
| **Refresh Token** | Used only at `/auth/refresh` to get a new access token | **24 hours** (`86400000` ms) | No |

## 5. JWT Generation Flow
1. User sends `username` and `password` to `POST /auth/login`.
2. `AuthenticationManager` checks credentials via `CustomUserDetailsService` + `BCryptPasswordEncoder`.
3. `JwtService` signs and returns both `accessToken` and `refreshToken` in `TokenResponse`.

## 6. JWT Filter Working Flow
`JwtAuthenticationFilter` runs once per request before `UsernamePasswordAuthenticationFilter`:
1. Reads `Authorization: Bearer <token>`.
2. Parses and verifies the signature + expiry with `JwtService`.
3. Extracts the username (`sub`) and checks `type == "access"`.
4. Loads the user and stores `UsernamePasswordAuthenticationToken` in `SecurityContextHolder`.
5. If invalid/expired/tampered, sets a `jwtError` attribute and leaves the user unauthenticated → `401 Unauthorized` JSON.

## 7. Token Expiration
- Configured in `application.properties`: `jwt.access-token-expiration-ms=300000` (5 min) and `jwt.refresh-token-expiration-ms=86400000` (24 hr).
- Once `exp` passes, `JwtService` throws `ExpiredJwtException` and the API returns `401`:
  `"JWT access token has expired. Use POST /auth/refresh."`

## 8. Refresh Token Working Flow
1. Client sends `{"refreshToken":"<token>"}` to `POST /auth/refresh`.
2. `AuthService` validates signature, expiry, and confirms `type == "refresh"`.
3. Generates and returns a brand-new `accessToken` (`200 OK`), keeping the valid refresh token.

## 9. Tampered Token
Changing even 1 character in the header, payload, or signature breaks the HMAC-SHA256 signature check. `JwtService` rejects it with `JwtException` → `401`:
`"Invalid or tampered JWT token"`

## 10. Logout Limitation in Stateless JWT
Because JWT is **stateless**, the server does not store active tokens. `POST /auth/logout` simply tells the client to delete its stored tokens — already issued tokens stay valid until they expire (no blacklist/Redis is used in this beginner exercise).

## 11. Minimal Architecture
Reuses existing `books_api` Book/User/Role classes and adds only **2 JWT DTOs** (`LoginRequest`, `TokenResponse`):

```text
books_api
├── config/SecurityConfig.java             # Stateless filter chain + JWT filter
├── controller/AuthController.java         # /auth/login, /auth/refresh, /auth/logout
├── dto/
│   ├── LoginRequest.java                  # username, password
│   └── TokenResponse.java                 # tokenType, accessToken, refreshToken, expiresInSeconds
├── security/
│   ├── JwtService.java                    # Generate, parse, and validate JWTs
│   └── JwtAuthenticationFilter.java       # Reads Bearer token & sets SecurityContext
└── service/AuthService.java               # Login, refresh, and simple logout logic
```
*(Existing `User`, `Role`, `UserRepository`, `CustomUserDetailsService`, `ApiErrorResponse`, `CustomAuthenticationEntryPoint`, `CustomAccessDeniedHandler`, and `Book*` classes are reused without duplication.)*

## 12. Dependencies (`pom.xml`)
Added on top of the Day 29 Spring Boot `4.2.0` (`Java 21`) project:
- `io.jsonwebtoken:jjwt-api:0.12.6`
- `io.jsonwebtoken:jjwt-impl:0.12.6` (`runtime`)
- `io.jsonwebtoken:jjwt-jackson:0.12.6` (`runtime`)

## 13. Configuration (`application.properties`)
```properties
spring.config.import=optional:classpath:application-local.properties
spring.datasource.url=jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:day30_books_jwt_db}?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD}

jwt.secret=${JWT_SECRET}
jwt.access-token-expiration-ms=300000
jwt.refresh-token-expiration-ms=86400000
```
The signing secret is kept outside Git in `src/main/resources/application-local.properties` (gitignored). See `application-local.properties.example` for setup.

Run commands:
```powershell
cd D:\hcl-training\Daily-Task\Day30\books-api
$env:DB_PASSWORD = [Environment]::GetEnvironmentVariable("DB_PASSWORD", "User")
.\mvnw.cmd spring-boot:run
```
Seeded users: `admin` / `admin123` (`ROLE_ADMIN`), `user` / `user123` (`ROLE_USER`).

## 14 & 15. API Endpoints, Postman Examples & Expected Responses

| Step | Request | Expected Status & Response |
|---|---|---|
| 1. Login | `POST /auth/login`<br>`{"username":"admin","password":"admin123"}` | `200 OK`<br>`{"tokenType":"Bearer","accessToken":"...","refreshToken":"...","expiresInSeconds":300}` |
| 2. Access protected API | `POST /api/v1/books` or `GET /api/v1/books`<br>Header: `Authorization: Bearer <accessToken>` | `201` / `200 OK` (`403 Forbidden` if `user` calls `POST`) |
| 3. Wait 5 min (expired token) | `GET /api/v1/books`<br>Header: `Authorization: Bearer <expiredAccessToken>` | `401 Unauthorized`<br>`"JWT access token has expired. Use POST /auth/refresh."` |
| 4. Refresh | `POST /auth/refresh`<br>`{"refreshToken":"<refreshToken>"}` | `200 OK`<br>Returns new `accessToken` |
| 5. Access with new token | `GET /api/v1/books`<br>Header: `Authorization: Bearer <newAccessToken>` | `200 OK` |
| 6. Tampered token | Change 1 char in `<accessToken>`, call `GET /api/v1/books` | `401 Unauthorized`<br>`"Invalid or tampered JWT token"` |
| 7. Logout | `POST /auth/logout` | `200 OK`<br>`"Logged out on client side. Delete your access and refresh tokens."` |

## 16. Complete End-to-End Flow
```text
POST /auth/login  ──▶  accessToken (5 min) + refreshToken (24 hr)
       │
       ▼
GET /api/v1/books (Bearer accessToken)  ──▶  200 OK
       │
  [after 5 min]
       │
       ▼
GET /api/v1/books (expired accessToken) ──▶  401 Unauthorized
       │
       ▼
POST /auth/refresh (refreshToken)       ──▶  new accessToken (5 min)
       │
       ▼
GET /api/v1/books (new accessToken)     ──▶  200 OK
```
