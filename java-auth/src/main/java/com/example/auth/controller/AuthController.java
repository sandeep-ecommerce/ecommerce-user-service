package com.example.auth.controller;

import com.example.auth.dto.request.LoginRequest;
import com.example.auth.dto.request.LogoutRequest;
import com.example.auth.dto.request.RefreshTokenRequest;
import com.example.auth.dto.request.RegisterRequest;
import com.example.auth.dto.response.ApiResponse;
import com.example.auth.dto.response.AuthResponse;
import com.example.auth.exception.InvalidTokenException;
import com.example.auth.security.JwtProvider;
import com.example.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller that exposes the authentication API for this microservice.
 *
 * <p>Base path: {@code /api/v1/auth}
 *
 * <p>This controller is intentionally kept thin: it validates the incoming
 * request (via {@code @Valid}), delegates all business logic to
 * {@link AuthService}, and maps the result to an HTTP response. No business
 * logic lives here.
 *
 * <h3>Endpoints</h3>
 * <table border="1" cellpadding="4">
 *   <tr><th>Method</th><th>Path</th><th>Description</th></tr>
 *   <tr><td>POST</td><td>/api/v1/auth/register</td><td>Register a new user</td></tr>
 *   <tr><td>POST</td><td>/api/v1/auth/login</td><td>Login and obtain tokens</td></tr>
 *   <tr><td>POST</td><td>/api/v1/auth/refresh</td><td>Refresh access token</td></tr>
 *   <tr><td>POST</td><td>/api/v1/auth/logout</td><td>Revoke refresh token</td></tr>
 *   <tr><td>POST</td><td>/api/v1/auth/token/create</td><td>Create a JWT (utility)</td></tr>
 *   <tr><td>POST</td><td>/api/v1/auth/token/validate</td><td>Validate a JWT (utility)</td></tr>
 *   <tr><td>GET</td><td>/api/v1/auth/protected</td><td>Protected demo endpoint</td></tr>
 * </table>
 *
 * <p>Swagger UI: <a href="http://localhost:4001/swagger-ui/index.html">
 *     http://localhost:4001/swagger-ui/index.html</a>
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "User registration, login, token refresh, and logout")
public class AuthController {

    private final AuthService authService;
    private final JwtProvider jwtProvider;

    /**
     * @param authService service handling all auth business logic
     * @param jwtProvider used directly only by the utility token endpoints
     */
    public AuthController(AuthService authService, JwtProvider jwtProvider) {
        this.authService = authService;
        this.jwtProvider = jwtProvider;
    }

    // ── Core auth endpoints ───────────────────────────────────────────────────

    /**
     * Registers a new user account.
     *
     * <p>The request body is validated with JSR-380 annotations on
     * {@link RegisterRequest} before reaching the service layer. Validation
     * failures are handled uniformly by
     * {@link com.example.auth.exception.GlobalExceptionHandler}.
     *
     * @param request registration payload (username, password)
     * @return 201 Created on success
     */
    @Operation(summary = "Register a new user")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(
            @Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully"));
    }

    /**
     * Authenticates a user and returns an access token and a refresh token.
     *
     * @param request login credentials (username, password)
     * @return 200 OK with {@link AuthResponse} containing both tokens
     */
    @Operation(summary = "Login and obtain access + refresh tokens")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        AuthResponse tokens = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", tokens));
    }

    /**
     * Issues a new access token using a valid, unexpired refresh token.
     *
     * <p>The refresh token is <em>not</em> rotated — it remains valid until it
     * expires or is explicitly revoked via {@code /logout}.
     *
     * @param request payload containing the refresh token
     * @return 200 OK with a new access token
     */
    @Operation(summary = "Refresh the access token")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse tokens = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", tokens));
    }

    /**
     * Revokes the given refresh token, effectively ending the session.
     *
     * <p>This endpoint is idempotent: calling it with an already-revoked or
     * non-existent token returns 200 without error.
     *
     * @param request payload containing the refresh token to revoke
     * @return 200 OK
     */
    @Operation(summary = "Logout (revoke refresh token)")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody LogoutRequest request) {
        authService.logout(request);
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully"));
    }

    // ── Token utility endpoints (service-to-service / testing) ───────────────

    /**
     * Creates a signed JWT for any given subject.
     *
     * <p>Intended for service-to-service scenarios or manual testing. In
     * production, access to this endpoint should be restricted to internal
     * network traffic only.
     *
     * @param body JSON object containing a non-blank {@code sub} field
     * @return 200 OK with the generated JWT string
     */
    @Operation(summary = "Create a JWT for a given subject (utility / service-to-service)")
    @PostMapping("/token/create")
    public ResponseEntity<ApiResponse<Map<String, String>>> createToken(
            @RequestBody Map<String, String> body) {
        String sub = body.get("sub");
        if (sub == null || sub.isBlank()) {
            throw new IllegalArgumentException("Field 'sub' is required and must not be blank");
        }
        String token = jwtProvider.generateToken(sub);
        return ResponseEntity.ok(ApiResponse.success("Token created", Map.of("token", token)));
    }

    /**
     * Validates a JWT and returns its embedded subject claim.
     *
     * <p>Useful for other microservices that need to verify a token issued by
     * this auth service without sharing the signing secret.
     *
     * @param body JSON object containing a non-blank {@code token} field
     * @return 200 OK with the {@code sub} claim; 401 if the token is invalid
     */
    @Operation(summary = "Validate a JWT and return its subject claim (utility)")
    @PostMapping("/token/validate")
    public ResponseEntity<ApiResponse<Map<String, String>>> validateToken(
            @RequestBody Map<String, String> body) {
        String token = body.get("token");
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Field 'token' is required and must not be blank");
        }
        try {
            var decoded = jwtProvider.validateToken(token);
            return ResponseEntity.ok(
                    ApiResponse.success("Token is valid", Map.of("sub", decoded.getSubject())));
        } catch (Exception e) {
            throw new InvalidTokenException("Token is invalid or expired");
        }
    }

    // ── Protected demo endpoint ───────────────────────────────────────────────

    /**
     * A sample protected resource that demonstrates Bearer-token validation.
     *
     * <p>Extracts the JWT from the {@code Authorization: Bearer <token>} header,
     * validates it, and returns the embedded subject.
     *
     * @param authHeader value of the HTTP {@code Authorization} header
     * @return 200 OK with the authenticated subject; 401 if the token is missing or invalid
     */
    @Operation(summary = "Protected demo endpoint — requires Authorization: Bearer <token>")
    @GetMapping("/protected")
    public ResponseEntity<ApiResponse<Map<String, String>>> protectedEndpoint(
            @RequestHeader(name = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new InvalidTokenException(
                    "Authorization header with a Bearer token is required");
        }
        try {
            var decoded = jwtProvider.validateToken(authHeader.substring(7));
            return ResponseEntity.ok(
                    ApiResponse.success("Access granted", Map.of("sub", decoded.getSubject())));
        } catch (Exception e) {
            throw new InvalidTokenException("Token is invalid or expired");
        }
    }
}
