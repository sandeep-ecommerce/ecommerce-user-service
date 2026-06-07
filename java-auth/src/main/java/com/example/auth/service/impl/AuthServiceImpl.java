package com.example.auth.service.impl;

import com.example.auth.dto.request.LoginRequest;
import com.example.auth.dto.request.LogoutRequest;
import com.example.auth.dto.request.RefreshTokenRequest;
import com.example.auth.dto.request.RegisterRequest;
import com.example.auth.dto.response.AuthResponse;
import com.example.auth.entity.RefreshToken;
import com.example.auth.entity.User;
import com.example.auth.exception.InvalidCredentialsException;
import com.example.auth.exception.InvalidTokenException;
import com.example.auth.exception.UserAlreadyExistsException;
import com.example.auth.repository.RefreshTokenRepository;
import com.example.auth.repository.UserRepository;
import com.example.auth.security.JwtProvider;
import com.example.auth.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Default implementation of {@link AuthService}.
 *
 * <p>All public methods run within a Spring-managed transaction. Reads are
 * marked {@code readOnly = true} where no write occurs, allowing the
 * persistence provider (Hibernate) to apply read optimisations.
 *
 * <h3>Security notes</h3>
 * <ul>
 *   <li>Passwords are hashed with BCrypt (work factor 10) before persistence.</li>
 *   <li>Login errors return the same generic message regardless of whether the
 *       username or the password was wrong, preventing username enumeration.</li>
 *   <li>Expired refresh tokens are deleted eagerly to prevent stale row
 *       accumulation.</li>
 * </ul>
 */
@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final long refreshTokenExpiryDays;

    /**
     * @param userRepository         repository for {@link User} entities
     * @param refreshTokenRepository repository for {@link RefreshToken} entities
     * @param passwordEncoder        BCrypt encoder used for hashing and matching
     * @param jwtProvider            JWT generator and validator
     * @param refreshTokenExpiryDays refresh token lifetime in days
     *                               (default: 7, configure via {@code auth.jwt.refresh-token-expiry-days})
     */
    public AuthServiceImpl(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            BCryptPasswordEncoder passwordEncoder,
            JwtProvider jwtProvider,
            @Value("${auth.jwt.refresh-token-expiry-days:7}") long refreshTokenExpiryDays) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.refreshTokenExpiryDays = refreshTokenExpiryDays;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Username uniqueness is checked via {@code existsByUsername} (no full
     * entity load) before the BCrypt hash is computed, keeping the happy path
     * as fast as possible.
     */
    @Override
    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException(
                    "Username '" + request.getUsername() + "' is already taken");
        }
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        userRepository.save(new User(request.getUsername(), hashedPassword));
    }

    /**
     * {@inheritDoc}
     *
     * <p>Both a missing user and a wrong password produce the same
     * {@link InvalidCredentialsException} to prevent username enumeration.
     */
    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .filter(u -> passwordEncoder.matches(request.getPassword(), u.getPasswordHash()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        if (user.getStatus() == User.Status.DELETED) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        return issueTokenPair(user);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Expired tokens are deleted as a side effect so that stale rows do
     * not accumulate in the {@code refresh_tokens} table.
     */
    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken stored = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new InvalidTokenException("Invalid or unrecognised refresh token"));

        if (stored.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(stored);
            throw new InvalidTokenException("Refresh token has expired. Please log in again.");
        }

        User user = stored.getUser();
        List<String> roles = Arrays.asList(user.getRole().split(","));
        String newAccessToken = jwtProvider.generateToken(user.getUsername(), roles);
        return new AuthResponse(
                newAccessToken,
                null,
                jwtProvider.getAccessTokenValidityMs() / 1000
        );
    }

    /**
     * {@inheritDoc}
     *
     * <p>Uses a bulk JPQL delete (via {@link RefreshTokenRepository#deleteByToken})
     * to avoid the extra SELECT a {@code findByToken + delete} sequence would require.
     */
    @Override
    public void logout(LogoutRequest request) {
        refreshTokenRepository.deleteByToken(request.getRefreshToken());
    }

    // ── private helpers ───────────────────────────────────────────────────────

    /**
     * Generates a new access token and a new refresh token for the given user,
     * persists the refresh token, and returns both bundled in an {@link AuthResponse}.
     *
     * @param user the authenticated user
     * @return response containing both tokens and token metadata
     */
    private AuthResponse issueTokenPair(User user) {
        List<String> roles = Arrays.asList(user.getRole().split(","));
        String accessToken = jwtProvider.generateToken(user.getUsername(), roles);
        String refreshTokenValue = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plus(refreshTokenExpiryDays, ChronoUnit.DAYS);

        refreshTokenRepository.save(new RefreshToken(refreshTokenValue, user, expiresAt));

        return new AuthResponse(
                accessToken,
                refreshTokenValue,
                jwtProvider.getAccessTokenValidityMs() / 1000
        );
    }
}
