package com.example.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request payload for {@code POST /api/v1/auth/register}.
 *
 * <p>All fields are validated by the Jakarta Bean Validation framework before
 * the request reaches the service layer.
 */
@Schema(description = "Registration request payload")
public class RegisterRequest {

    /**
     * Desired login name. Must be 3-50 characters and contain only
     * alphanumeric characters or underscores. Enforced unique at registration.
     */
    @Schema(description = "Unique username for the account", example = "Admin")
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Pattern(
        regexp = "^[a-zA-Z0-9_]+$",
        message = "Username may only contain letters, digits, and underscores"
    )
    private String username;

    /**
     * Plain-text password supplied by the user.
     * Hashed with BCrypt before storage; never persisted in plain text.
     *
     * <p>Password rules: minimum 8 characters, at least one uppercase letter (A-Z),
     * one lowercase letter (a-z), one digit (0-9),
     * and one special character from: ! @ # $ % ^ &amp; * _ + - = ?
     */
    @Schema(
        description = "Password (min 8 chars, must include uppercase, lowercase, digit, special char)",
        example = "Admin@1234"
    )
    @NotBlank(message = "Password is required")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*_+\\-=?]).{8,}$",
        message = "Password must be at least 8 characters and contain at least one uppercase letter, "
                + "one lowercase letter, one digit, and one special character (!@#$%^&*_+-=?)"
    )
    private String password;

    public RegisterRequest() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
