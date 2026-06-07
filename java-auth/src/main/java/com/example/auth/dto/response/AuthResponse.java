package com.example.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Payload returned inside {@link ApiResponse} on successful authentication or
 * token refresh.
 *
 * <p>{@code refreshToken} is present only after an initial login. It is
 * {@code null} when the response is issued by the refresh endpoint, which only
 * rotates the access token.
 */
@Schema(description = "Authentication token response")
public class AuthResponse {

    @Schema(
        description = "Short-lived JWT used to authenticate API requests",
        example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJBZG1pbiIsImlhdCI6MTcwNTMyMDAwMCwiZXhwIjoxNzA1MzIwOTAwfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"
    )
    private final String accessToken;

    @Schema(
        description = "Long-lived opaque token used to obtain new access tokens. Null on refresh.",
        example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
    )
    private final String refreshToken;

    @Schema(description = "Token type, always Bearer", example = "Bearer")
    private final String tokenType;

    @Schema(description = "Access token validity in seconds", example = "900")
    private final long expiresIn;

    /**
     * @param accessToken  signed JWT access token
     * @param refreshToken opaque refresh token, or {@code null} for refresh-only responses
     * @param expiresIn    access token lifetime in seconds
     */
    public AuthResponse(String accessToken, String refreshToken, long expiresIn) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.tokenType = "Bearer";
        this.expiresIn = expiresIn;
    }

    public String getAccessToken() { return accessToken; }
    public String getRefreshToken() { return refreshToken; }
    public String getTokenType() { return tokenType; }
    public long getExpiresIn() { return expiresIn; }
}
