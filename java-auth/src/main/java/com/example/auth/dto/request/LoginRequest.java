package com.example.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for {@Code POST /api/v1/auth/login}.
 */
@Schema(description = "Login request payload")
public class LoginRequest {

    @Schema(name = "username", description = "Login username", example = "Admin")
    @JsonProperty("username")
    @NotBlank(message = "Username is required")
    private String username;

    @Schema(description = "Account password", example = "Admin@1234")
    @NotBlank(message = "Password is required")
    private String password;

    public LoginRequest() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
