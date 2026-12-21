package com.example.security.controller;

import com.example.security.dto.LoginRequest;
import com.example.security.dto.TokenResponse;
import com.example.security.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // 1. Public endpoint (no login required)
    @GetMapping("/public/welcome")
    public ResponseEntity<Map<String, String>> publicWelcome() {
        return ResponseEntity.ok(Map.of(
                "message", "Welcome! This endpoint is public and does not require a JWT."
        ));
    }

    // 2. Login endpoint (returns access + refresh JWT)
    @PostMapping("/auth/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // 3. Refresh endpoint (returns new access token)
    @PostMapping("/auth/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody Map<String, String> request) {
        return ResponseEntity.ok(authService.refresh(request.get("refreshToken")));
    }

    // 4. Protected endpoint: ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/dashboard")
    public ResponseEntity<Map<String, Object>> adminDashboard(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "message", "Welcome to the ADMIN dashboard!",
                "username", authentication.getName(),
                "roles", extractRoles(authentication)
        ));
    }

    // 5. Protected endpoint: STUDENT only
    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/student/dashboard")
    public ResponseEntity<Map<String, Object>> studentDashboard(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "message", "Welcome to the STUDENT dashboard!",
                "username", authentication.getName(),
                "roles", extractRoles(authentication)
        ));
    }

    // 6. Protected endpoint: ADMIN or STUDENT
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> profile(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "message", "Authenticated user profile",
                "username", authentication.getName(),
                "roles", extractRoles(authentication)
        ));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthenticationError(AuthenticationException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "status", 401,
                "error", "Unauthorized",
                "message", ex.getMessage() != null ? ex.getMessage() : "Invalid credentials"
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationError(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .findFirst()
                .orElse("Invalid request");
        return ResponseEntity.badRequest().body(Map.of(
                "status", 400,
                "error", "Bad Request",
                "message", message
        ));
    }

    private List<String> extractRoles(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
    }
}
