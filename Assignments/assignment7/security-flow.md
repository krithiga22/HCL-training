# Security Flow Diagram – Login to Protected Request

```mermaid
sequenceDiagram
    participant C as Client (Postman)
    participant F as JwtAuthenticationFilter
    participant A as AuthController / AuthService
    participant M as AuthenticationManager
    participant J as JwtService
    participant S as SecurityContextHolder
    participant P as Protected Endpoint

    C->>A: 1. POST /api/auth/login {username, password}
    A->>M: 2. Verify credentials (BCrypt)
    M-->>A: 3. Authentication OK (UserDetails + role)
    A->>J: 4. Generate Access Token (5m) & Refresh Token (24h)
    J-->>A: 5. Signed JWTs (HS256)
    A-->>C: 6. 200 OK {accessToken, refreshToken}

    C->>F: 7. GET /api/admin/dashboard (Authorization: Bearer <token>)
    F->>J: 8. Verify signature, expiry & token type = "access"
    J-->>F: 9. Valid -> username extracted
    F->>S: 10. Store Authentication + ROLE_ADMIN
    F->>P: 11. Pass request to SecurityFilterChain / @PreAuthorize
    P-->>C: 12. 200 OK (or 401 if invalid/expired, 403 if wrong role)
```

## Step-by-Step Explanation

1. **Login (`POST /api/auth/login`):** Client sends test `username` and `password`.
2. **Credential Check:** `AuthenticationManager` compares the password against the BCrypt hash stored in `InMemoryUserDetailsManager`.
3. **Token Generation:** `JwtService` creates a short-lived **Access Token** (5 minutes, includes `roles`) and a longer-lived **Refresh Token** (24 hours, `type = "refresh"`), signing both with `jwt.secret`.
4. **Sending the Token:** Client attaches `Authorization: Bearer <accessToken>` on every protected API request.
5. **Token Validation:** `JwtAuthenticationFilter` runs before `UsernamePasswordAuthenticationFilter`, verifies the HS256 signature and expiration, checks `type == "access"`, and sets the authenticated user inside `SecurityContextHolder`.
6. **Role Authorization:** `SecurityFilterChain` and `@PreAuthorize` verify whether the user holds `ROLE_ADMIN` or `ROLE_STUDENT`. Missing/expired/tampered tokens return **401 Unauthorized**; wrong roles return **403 Forbidden**.
