# Security Configuration Review Checklist

## Sample Flawed Configuration Reviewed

```java
@Configuration
public class FlawedSecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ROLE_ADMIN")
                .anyRequest().permitAll()
            )
            .formLogin(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public UserDetailsService users() {
        return new InMemoryUserDetailsManager(
            User.withUsername("admin").password("admin123").roles("ADMIN").build()
        );
    }
}
```

## Identified Weaknesses & Corrections

- [x] **1. Broad `permitAll()` placed before `/api/admin/**`**
  - **Problem:** `/api/**` matches first (top-to-bottom evaluation), so the admin rule is never reached.
  - **Risk:** Anyone can access admin endpoints without authentication or roles.
  - **Correction:** Place specific public routes (`/api/public/**`, `/api/auth/login`) first, then `/api/admin/**`, then `/api/student/**`.

- [x] **2. Fallback `anyRequest().permitAll()`**
  - **Problem:** Every unspecified or newly added endpoint is open to the public by default.
  - **Risk:** Accidental exposure of sensitive endpoints as the application grows.
  - **Correction:** Always end with `.anyRequest().authenticated()` (deny-by-default).

- [x] **3. Using `NoOpPasswordEncoder` (plain-text passwords)**
  - **Problem:** Passwords are stored and compared in plain text.
  - **Risk:** Any credential leak immediately reveals every user's real password.
  - **Correction:** Use `BCryptPasswordEncoder` to hash passwords with random salts.

- [x] **4. Hardcoded plain-text password & secret in Java source code**
  - **Problem:** Passwords/signing keys embedded inside Java classes get committed to Git.
  - **Risk:** Anyone with repository access can log in or forge JWT tokens.
  - **Correction:** Store secrets in environment variables (`JWT_SECRET`) or gitignored `application-local.properties`.

- [x] **5. Incorrect `hasRole("ROLE_ADMIN")` prefix**
  - **Problem:** Spring Security automatically prepends `ROLE_` inside `hasRole(...)`, so it checks for `ROLE_ROLE_ADMIN`.
  - **Risk:** Authorization fails unexpectedly or leads developers to loosen rules out of confusion.
  - **Correction:** Pass `"ADMIN"` (without `ROLE_`) to `hasRole("ADMIN")`.

- [x] **6. Missing `@EnableMethodSecurity` and stateless session policy**
  - **Problem:** Without `@EnableMethodSecurity`, `@PreAuthorize` is ignored; without `SessionCreationPolicy.STATELESS`, cookie sessions may be created when disabling CSRF.
  - **Risk:** Method-level access checks silently fail, and disabling CSRF on session-based apps opens CSRF vulnerabilities.
  - **Correction:** Add `@EnableMethodSecurity` and set `SessionCreationPolicy.STATELESS` for JWT APIs (or keep CSRF enabled if using `formLogin()`).
