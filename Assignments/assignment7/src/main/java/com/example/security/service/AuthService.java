package com.example.security.service;

import com.example.security.dto.LoginRequest;
import com.example.security.dto.TokenResponse;
import com.example.security.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserDetailsService userDetailsService,
            JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    public TokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        return new TokenResponse(
                "Bearer",
                accessToken,
                refreshToken,
                jwtService.getAccessTokenExpirationSeconds(),
                userDetails.getUsername(),
                extractPrimaryRole(userDetails)
        );
    }

    public TokenResponse refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BadCredentialsException("Refresh token is required");
        }

        try {
            String trimmedToken = refreshToken.trim();
            String username = jwtService.extractUsername(trimmedToken);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (!jwtService.isRefreshTokenValid(trimmedToken, userDetails)) {
                throw new BadCredentialsException("Invalid or wrong-type refresh token");
            }

            String newAccessToken = jwtService.generateAccessToken(userDetails);
            return new TokenResponse(
                    "Bearer",
                    newAccessToken,
                    trimmedToken,
                    jwtService.getAccessTokenExpirationSeconds(),
                    userDetails.getUsername(),
                    extractPrimaryRole(userDetails)
            );
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BadCredentialsException("Invalid, tampered, or expired refresh token", ex);
        }
    }

    private String extractPrimaryRole(UserDetails userDetails) {
        return userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("UNKNOWN");
    }
}
