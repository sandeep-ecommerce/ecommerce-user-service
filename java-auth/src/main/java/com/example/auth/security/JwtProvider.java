package com.example.auth.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * Provides JWT creation and verification for the authentication microservice.
 *
 * <p>Tokens are signed with HMAC-SHA256. The signing secret is read from
 * {@code auth.jwt.secret} (override via the {@code JWT_SECRET} environment
 * variable in production). The access-token lifetime is configured through
 * {@code auth.jwt.access-token-expiry-ms}.
 *
 * <p>This class is stateless and thread-safe once constructed.
 *
 * @see com.auth0.jwt.JWT
 */
@Component
public class JwtProvider {

    private final Algorithm algorithm;
    private final long accessTokenValidityMs;

    /**
     * @param secret               HMAC-SHA256 signing secret
     * @param accessTokenValidityMs access token lifetime in milliseconds
     *                              (default: 900 000 ms = 15 min)
     */
    public JwtProvider(
            @Value("${auth.jwt.secret:dev-secret-change-me}") String secret,
            @Value("${auth.jwt.access-token-expiry-ms:900000}") long accessTokenValidityMs) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.accessTokenValidityMs = accessTokenValidityMs;
    }

    /**
     * Issues a signed JWT with the given subject and a computed expiry time.
     *
     * <p>The token carries three standard claims:
     * <ul>
     *   <li>{@code sub} — the supplied subject (typically the username)</li>
     *   <li>{@code iat} — issued-at timestamp (UTC)</li>
     *   <li>{@code exp} — expiry timestamp (UTC, = iat + {@code accessTokenValidityMs})</li>
     * </ul>
     *
     * @param subject value to embed as the {@code sub} claim
     * @return compact, URL-safe JWT string
     */
    public String generateToken(String subject) {
        return generateToken(subject, List.of());
    }

    public String generateToken(String subject, List<String> roles) {
        Instant now = Instant.now();
        return JWT.create()
                .withSubject(subject)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusMillis(accessTokenValidityMs)))
                .withClaim("roles", roles)
                .sign(algorithm);
    }

    /**
     * Verifies the given token's signature and expiry, then returns its
     * decoded form for claim extraction.
     *
     * @param token compact JWT string to verify
     * @return decoded JWT on success
     * @throws com.auth0.jwt.exceptions.JWTVerificationException if the token
     *         is invalid, expired, or tampered with
     */
    public DecodedJWT validateToken(String token) {
        return JWT.require(algorithm).build().verify(token);
    }

    /**
     * @return the configured access-token validity in milliseconds
     */
    public long getAccessTokenValidityMs() {
        return accessTokenValidityMs;
    }
}
