# Day 31 – Flaw Hunt: Spring Security Configuration Review

> **Note:** No trainer-supplied files were present inside `Day31`, so these 3 examples represent common AI-generated Spring Security configuration flaws for practice. You can replace `SecurityConfigFlawed.java` in any folder if your trainer provides specific snippets.


## Structure
```text
Day31/
├── FlawHunt/
│   ├── Config1/
│   │   ├── SecurityConfigFlawed.java
│   │   └── SecurityConfigFixed.java
│   ├── Config2/
│   │   ├── SecurityConfigFlawed.java
│   │   └── SecurityConfigFixed.java
│   └── Config3/
│       ├── SecurityConfigFlawed.java
│       └── SecurityConfigFixed.java
└── README.md
```

---

## 1. Objective
Review 3 Spring Security configurations, identify common security mistakes, understand why each mistake is dangerous, and fix them with minimal beginner-friendly code.

---

## 2. Configuration 1 – Open Access & Wrong Rule Order
Files: `FlawHunt/Config1/SecurityConfigFlawed.java` → `SecurityConfigFixed.java`

| Flaw Identified | Why It Is Dangerous | Fix Applied |
|---|---|---|
| `requestMatchers("/api/**").permitAll()` placed **before** `/api/admin/**` | Spring Security matches rules top-to-bottom. The broad rule matches first, so the admin rule is never reached. | Placed specific rules first (`/api/public/**`, then `/api/admin/**`, then `/api/**`). |
| `anyRequest().permitAll()` | Exposes every new or forgotten endpoint to the public by default. | Changed to `anyRequest().authenticated()` (deny-by-default). |
| No login/auth method configured | Even protected rules cannot authenticate users properly. | Added `.httpBasic(Customizer.withDefaults())`. |

---

## 3. Configuration 2 – Plain-Text Passwords & Disabled CSRF
Files: `FlawHunt/Config2/SecurityConfigFlawed.java` → `SecurityConfigFixed.java`

| Flaw Identified | Why It Is Dangerous | Fix Applied |
|---|---|---|
| `.csrf(AbstractHttpConfigurer::disable)` with `formLogin()` | Session-cookie apps without CSRF protection are vulnerable to Cross-Site Request Forgery attacks. | Kept CSRF enabled with `.csrf(Customizer.withDefaults())`. |
| `NoOpPasswordEncoder.getInstance()` | Stores and compares passwords in plain text — if leaked, every password is exposed. | Replaced with `BCryptPasswordEncoder` (salted one-way hash). |
| Hardcoded password `"admin123"` in source code | Secrets committed in Git can be read by anyone with repository access. | Loaded from `APP_ADMIN_PASSWORD` environment variable and hashed with `encoder.encode(...)`. |

---

## 4. Configuration 3 – Missing Method Security, Wrong Role Prefix & Open Writes
Files: `FlawHunt/Config3/SecurityConfigFlawed.java` → `SecurityConfigFixed.java`

| Flaw Identified | Why It Is Dangerous | Fix Applied |
|---|---|---|
| Missing `@EnableMethodSecurity` | All `@PreAuthorize` annotations on controllers/services are silently ignored. | Added `@EnableMethodSecurity` on the configuration class. |
| `.hasRole("ROLE_ADMIN")` | `hasRole()` automatically adds `ROLE_`, causing Spring to check for `ROLE_ROLE_ADMIN` (misconfiguration / broken access). | Changed to `.hasRole("ADMIN")`. |
| `POST` and `DELETE /api/books/**` set to `permitAll()` | Allows anonymous users to create or delete records without logging in. | Restricted `GET` to `USER`/`ADMIN` and `POST`/`DELETE` to `ADMIN`. |

---

## 5. Corrected Configuration Summary
- **Config 1:** Specific paths before broad paths, `anyRequest().authenticated()`, and explicit authentication enabled.
- **Config 2:** CSRF enabled for session-based login, `BCryptPasswordEncoder`, and password loaded from an environment variable.
- **Config 3:** `@EnableMethodSecurity` enabled, `"ADMIN"` without duplicate `"ROLE_"` prefix, and HTTP write methods restricted to `ADMIN`.

---

## 6. What I Learned
1. **Rule order matters:** Always place specific `requestMatchers` before wildcard rules like `/api/**`.
2. **Default to locked down:** Use `anyRequest().authenticated()`, never `permitAll()` as the fallback.
3. **Never use plain-text passwords:** Always hash with `BCryptPasswordEncoder` and keep secrets out of Java files.
4. **Keep CSRF enabled for session login:** Only disable CSRF when building stateless non-browser APIs that don't rely on cookies.
5. **Double-check role names and method security:** Always add `@EnableMethodSecurity` when using `@PreAuthorize`, and never include `ROLE_` inside `hasRole(...)`.
