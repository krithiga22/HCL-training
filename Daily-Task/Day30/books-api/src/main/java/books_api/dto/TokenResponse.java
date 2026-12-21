package books_api.dto;

public record TokenResponse(
        String tokenType,
        String accessToken,
        String refreshToken,
        long expiresInSeconds
) {
}
