package books_api.service;

import books_api.dto.LoginRequest;
import books_api.dto.TokenResponse;
import books_api.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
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
                jwtService.getAccessTokenExpirationSeconds()
        );
    }

    public TokenResponse refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BadCredentialsException("Refresh token is required");
        }

        try {
            String username = jwtService.extractUsername(refreshToken.trim());
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (!jwtService.isRefreshTokenValid(refreshToken.trim(), userDetails)) {
                throw new BadCredentialsException("Invalid or wrong-type refresh token");
            }

            String newAccessToken = jwtService.generateAccessToken(userDetails);
            return new TokenResponse(
                    "Bearer",
                    newAccessToken,
                    refreshToken.trim(),
                    jwtService.getAccessTokenExpirationSeconds()
            );
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BadCredentialsException("Invalid, tampered, or expired refresh token", ex);
        }
    }

    public Map<String, String> logout() {
        return Map.of(
                "message", "Logged out on client side. Delete your access and refresh tokens.",
                "note", "JWT is stateless: already issued tokens remain valid until they expire because no server blacklist is used."
        );
    }
}
