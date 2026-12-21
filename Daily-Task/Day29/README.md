# Day 29 – Spring Security Hands-on (Books API)

Project location: `D:\hcl-training\Daily-Task\Day29\books-api`

---

## 1. Day 29 Objective

Secure the existing **Books API** (`/api/v1/books`) using **Spring Security** with:
- Database-stored users (`users` and `roles` tables)
- **BCrypt** password hashing (never storing plain-text passwords)
- Two roles: **`USER`** and **`ADMIN`**
- URL-based authorization in `SecurityFilterChain`
- Method-level authorization using `@PreAuthorize`
- Custom JSON error responses for **HTTP 401 Unauthorized** and **HTTP 403 Forbidden**

---

## 2. Authentication vs Authorization

| Concept | Question It Answers | Example in This Project |
|---|---|---|
| **Authentication** | *Who are you?* | Checking `username` + `password` via `CustomUserDetailsService` and `BCryptPasswordEncoder` (HTTP Basic or `POST /api/v1/auth/login`). |
| **Authorization** | *What are you allowed to do?* | Allowing `USER` to call `GET /api/v1/books`, while allowing only `ADMIN` to call `POST`, `PUT`, `PATCH`, and `DELETE /api/v1/books`. |

- If **authentication fails or is missing** → HTTP **401 Unauthorized**
- If **authentication succeeds, but the role lacks permission** → HTTP **403 Forbidden**

---

## 3. BCrypt Password Hashing

- Plain-text passwords must **never** be stored in the database because anyone who views or dumps the `users` table could read them.
- **BCrypt** (`BCryptPasswordEncoder`) is a one-way adaptive hashing algorithm that adds a random salt every time a password is encoded.
- During startup (`DataInitializer`), passwords like `"user123"` and `"admin123"` are hashed with `passwordEncoder.encode(...)` before saving to MySQL.
- During login, Spring Security hashes the incoming password and compares it against the stored BCrypt hash using `passwordEncoder.matches(rawPassword, encodedPassword)`.

---

## 4. `USER` and `ADMIN` Roles

Two roles are stored in the `roles` table and linked to users through the `user_roles` join table:

| Seeded Username | Plain Password (for testing) | Assigned Role | Permissions |
|---|---|---|---|
| `user` | `user123` | `USER` (`ROLE_USER`) | Read-only access (`GET /api/v1/books`, `/api/v1/books/{id}`, `/api/v1/books/search`) |
| `admin` | `admin123` | `ADMIN` (`ROLE_ADMIN`) | Full access (`GET`, `POST`, `PUT`, `PATCH`, `DELETE` on `/api/v1/books/**`) |

Inside `CustomUserDetailsService`, database role names (`USER`, `ADMIN`) are converted into Spring Security authorities (`ROLE_USER`, `ROLE_ADMIN`) so `.hasRole("USER")` and `@PreAuthorize("hasRole('ADMIN')")` match properly.

---

## 5. URL-Based Authorization (`SecurityFilterChain`)

Configured in `books_api.config.SecurityConfig`:

```java
.authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/v1/auth/login").permitAll()
        .requestMatchers(HttpMethod.GET, "/api/v1/books/**").hasAnyRole("USER", "ADMIN")
        .requestMatchers(HttpMethod.POST, "/api/v1/books/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.PUT, "/api/v1/books/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.PATCH, "/api/v1/books/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.DELETE, "/api/v1/books/**").hasRole("ADMIN")
        .anyRequest().authenticated()
)
```

- Only `/api/v1/auth/login` is public (`permitAll()`).
- Read endpoints (`GET`) require `USER` or `ADMIN`.
- Write endpoints (`POST`, `PUT`, `PATCH`, `DELETE`) require `ADMIN`.
- CSRF is disabled (`csrf.disable()`) for REST API testing in Postman without browser CSRF tokens.

---

## 6. Method-Level Authorization (`@PreAuthorize`)

- Enabled on `SecurityConfig` using `@EnableMethodSecurity`.
- Applied directly on controller methods in `BookController`:
  - `@PreAuthorize("hasAnyRole('USER', 'ADMIN')")` on `getAllBooks`, `getBookById`, and `searchBooks`.
  - `@PreAuthorize("hasRole('ADMIN')")` on `createBook`, `updateBook`, `patchBook`, and `deleteBook`.
- Why use `@PreAuthorize` too? Even if someone calls a controller method programmatically in tests or adds a URL mapping later, method-level security still enforces the required role.

---

## 7. Custom 401 and 403 JSON Responses

Instead of empty pages or default HTML redirects, Spring Security's exception handlers return `ApiErrorResponse` JSON:

- **`CustomAuthenticationEntryPoint` (HTTP 401 Unauthorized):** Triggered when an unauthenticated user calls a protected URL or sends invalid HTTP Basic credentials.
- **`CustomAccessDeniedHandler` (HTTP 403 Forbidden):** Triggered when an authenticated user (for example, `USER`) tries to access an `ADMIN`-only endpoint or triggers an `@PreAuthorize` denial.

Example **401** JSON:
```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Authentication is required or your credentials are invalid",
  "path": "/api/v1/books",
  "timestamp": "2026-12-19T10:35:00Z"
}
```

Example **403** JSON:
```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "You do not have permission to access this resource",
  "path": "/api/v1/books",
  "timestamp": "2026-12-19T10:35:10Z"
}
```

---

## 8. Architecture Explanation

Reuses the existing `books_api` Book model, DTOs, `BookService`, and `BookController`, and adds clean security layers:

```text
books_api
├── BooksApiApplication.java
├── config
│   ├── SecurityConfig.java              # PasswordEncoder, AuthenticationManager, SecurityFilterChain, @EnableMethodSecurity
│   └── DataInitializer.java             # Seeds USER & ADMIN roles and BCrypt-hashed users on startup
├── controller
│   ├── AuthController.java              # POST /api/v1/auth/login and GET /api/v1/auth/me
│   ├── AuthorController.java            # Existing controller
│   └── BookController.java              # Existing book endpoints + @PreAuthorize role rules
├── dto
│   ├── LoginRequest.java                # Incoming username & password record
│   ├── ApiErrorResponse.java            # Custom 401/403/400 JSON structure
│   └── BookRequest / BookPatchRequest / BookResponse
├── entity
│   ├── User.java                        # JPA entity mapped to users table
│   └── Role.java                        # JPA entity mapped to roles table
├── model
│   └── Book / Author                    # Existing domain models
├── repository
│   ├── UserRepository.java              # Spring Data JPA lookup by username
│   └── RoleRepository.java              # Spring Data JPA lookup by role name
├── security
│   ├── CustomAuthenticationEntryPoint.java  # Writes custom JSON for HTTP 401
│   └── CustomAccessDeniedHandler.java       # Writes custom JSON for HTTP 403
└── service
    ├── BookService.java                 # Existing in-memory Book CRUD logic
    └── CustomUserDetailsService.java    # Loads DB User + Roles into Spring Security UserDetails
```

---

## 9. Required Dependencies (`pom.xml`)

Added to the existing Spring Boot `4.2.0` (`Java 21`) Maven project:
- `spring-boot-starter-security` — `SecurityFilterChain`, `BCryptPasswordEncoder`, `@EnableMethodSecurity`, `@PreAuthorize`
- `spring-boot-starter-data-jpa` — `User` & `Role` entities and JPA repositories
- `spring-boot-starter-validation` — `@NotBlank` validation on `LoginRequest`
- `mysql-connector-j` — MySQL JDBC driver
- `spring-boot-starter-security-test` & `h2` (`test` scope) — automated security integration tests

---

## 10. Database Configuration (`application.properties`)

Configured in `src/main/resources/application.properties`:
```properties
spring.application.name=books-api
server.port=8080

spring.datasource.url=jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:day29_books_security_db}?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Run tests (uses in-memory H2 in `src/test/resources/application.properties`):
```powershell
cd D:\hcl-training\Daily-Task\Day29\books-api
.\mvnw.cmd clean test
```

Run live with MySQL:
```powershell
cd D:\hcl-training\Daily-Task\Day29\books-api
$env:DB_PASSWORD = [Environment]::GetEnvironmentVariable("DB_PASSWORD", "User")
.\mvnw.cmd spring-boot:run
```

---

## 11. API Endpoints & Example Requests / Responses

You can authenticate in **two ways** in Postman:
1. **Option A (Login Endpoint + Session Cookie):** Call `POST /api/v1/auth/login` first; Postman saves the session cookie automatically for the following requests.
2. **Option B (HTTP Basic Auth):** In Postman → **Authorization** → **Basic Auth** → enter `user` / `user123` or `admin` / `admin123`.

| Operation | Method & URL | Allowed Roles | Sample Body / Notes |
|---|---|---|---|
| Login (Public) | `POST /api/v1/auth/login` | Public (`permitAll`) | `{"username":"admin","password":"admin123"}` → `200 OK` |
| Current User | `GET /api/v1/auth/me` | `USER`, `ADMIN` | Returns logged-in username and authorities → `200 OK` |
| Get All Books | `GET /api/v1/books` | `USER`, `ADMIN` | Returns list of books (`401` if unauthenticated) |
| Get Book by ID | `GET /api/v1/books/{id}` | `USER`, `ADMIN` | Returns single book or `404` |
| Search Books | `GET /api/v1/books/search?title=Spring` | `USER`, `ADMIN` | Filters books by `title` and/or `authorId` |
| Create Book | `POST /api/v1/books` | `ADMIN` only | `{"title":"Spring Security","authorId":1,"price":499.0}` → `201` (`403` for `USER`) |
| Update Book | `PUT /api/v1/books/{id}` | `ADMIN` only | Full book JSON → `200` (`403` for `USER`) |
| Patch Book | `PATCH /api/v1/books/{id}` | `ADMIN` only | Partial fields JSON e.g. `{"price":550.0}` → `200` (`403` for `USER`) |
| Delete Book | `DELETE /api/v1/books/{id}` | `ADMIN` only | `204 No Content` (`403` for `USER`) |

Example **Login Success (`200 OK`)**:
```json
{
  "message": "Login successful",
  "username": "admin",
  "roles": ["ROLE_ADMIN"]
}
```

Example **Login Failure (`401 Unauthorized`)**:
```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid username or password",
  "path": "/api/v1/auth/login",
  "timestamp": "2026-12-19T10:35:00Z"
}
```

---

## 12. How the Complete Security Flow Works

1. **Startup:** `DataInitializer` seeds roles (`USER`, `ADMIN`) and users (`user`, `admin`) into MySQL (`users`, `roles`, `user_roles`) with BCrypt-hashed passwords.
2. **Incoming Request:** Every HTTP request first enters Spring Security's `SecurityFilterChain`.
3. **Authentication:**
   - Public URL `/api/v1/auth/login` passes directly to `AuthController`, which delegates username/password verification to `AuthenticationManager` → `CustomUserDetailsService` → `BCryptPasswordEncoder`.
   - Protected URLs read credentials from the `HttpSession` cookie or `Authorization: Basic ...` header. If missing or invalid, `CustomAuthenticationEntryPoint` returns **401 JSON**.
4. **URL Authorization:** `SecurityFilterChain` checks whether the authenticated user holds the role required by the URL and HTTP method (`USER`/`ADMIN` for `GET`, `ADMIN` for `POST`/`PUT`/`PATCH`/`DELETE`). If not, `CustomAccessDeniedHandler` returns **403 JSON**.
5. **Method Authorization:** Before entering the `BookController` method, Spring AOP evaluates `@PreAuthorize(...)`. If the role check fails, `CustomAccessDeniedHandler` returns **403 JSON**.
6. **Controller & Service:** Once all security checks pass, `BookController` delegates to `BookService` and returns the Book API response.
