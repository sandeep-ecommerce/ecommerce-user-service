package com.example.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for {@code POST /api/v1/auth/logout}.
 */
@Schema(description = "Logout request payload")
public class LogoutRequest {

    @Schema(
        description = "Refresh token to revoke (obtained from login response)",
        example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
    )
    @NotBlank(message = "Refresh token is required")
    private String refreshToken;

    public LogoutRequest() {}

    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
}
