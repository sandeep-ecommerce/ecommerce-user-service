package com.example.auth.service;

import com.example.auth.dto.request.LoginRequest;
import com.example.auth.dto.request.LogoutRequest;
import com.example.auth.dto.request.RefreshTokenRequest;
import com.example.auth.dto.request.RegisterRequest;
import com.example.auth.dto.response.AuthResponse;
import com.example.auth.exception.InvalidCredentialsException;
import com.example.auth.exception.InvalidTokenException;
import com.example.auth.exception.UserAlreadyExistsException;

/**
 * Contract for the core authentication operations exposed by this microservice.
 *
 * <p>Implementations are responsible for:
 * <ul>
 *   <li>User registration and credential storage</li>
 *   <li>Credential validation and token issuance</li>
 *   <li>Access-token renewal via refresh tokens</li>
 *   <li>Session revocation (logout)</li>
 * </ul>
 *
 * @see com.example.auth.service.impl.AuthServiceImpl
 */
public interface AuthService {

    /**
     * Registers a new user account.
     *
     * <p>The raw password is hashed before storage; it is never persisted in
     * plain text.
     *
     * @param request registration payload containing username and password
     * @throws UserAlreadyExistsException if the requested username is already taken
     */
    void register(RegisterRequest request);

    /**
     * Authenticates a user and returns a pair of tokens.
     *
     * <p>On success, the returned {@link AuthResponse} contains both an
     * access token (short-lived JWT) and a refresh token (long-lived opaque
     * string stored in the database).
     *
     * @param request login payload containing username and password
     * @return {@link AuthResponse} with access and refresh tokens
     * @throws InvalidCredentialsException if the username is unknown or the
     *         password does not match the stored hash
     */
    AuthResponse login(LoginRequest request);

    /**
     * Issues a new access token in exchange for a valid, unexpired refresh token.
     *
     * <p>The refresh token itself is <em>not</em> rotated by this operation.
     * If the token is expired, it is deleted from the database as a side effect.
     *
     * @param request payload containing the refresh token
     * @return {@link AuthResponse} with a new access token ({@code refreshToken} is {@code null})
     * @throws InvalidTokenException if the refresh token is unrecognised or has expired
     */
    AuthResponse refreshToken(RefreshTokenRequest request);

    /**
     * Revokes the given refresh token, effectively ending the user's session.
     *
     * <p>This operation is idempotent: if the token does not exist (already
     * revoked or never issued), it completes silently without error.
     *
     * @param request payload containing the refresh token to revoke
     */
    void logout(LogoutRequest request);
}
