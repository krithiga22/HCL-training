package com.example.security.dto;

public record TokenResponse(
        String tokenType,
        String accessToken,
        String refreshToken,
        long expiresInSeconds,
        String username,
        String role
) {
}
