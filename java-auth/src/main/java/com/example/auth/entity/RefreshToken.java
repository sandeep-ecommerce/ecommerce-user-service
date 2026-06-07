package com.example.auth.entity;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * JPA entity representing a long-lived refresh token issued to a user.
 *
 * <p>Maps to the {@code refresh_tokens} table. Each token is linked to the
 * owning {@link User} via a foreign key. Tokens are deleted on logout or when
 * expiry is detected during a refresh attempt.
 *
 * <p>The {@code token} column holds a random UUID-based opaque string — it is
 * never a JWT and carries no embedded claims.
 */
@Entity
@Table(
    name = "refresh_tokens",
    indexes = @Index(name = "idx_refresh_tokens_token", columnList = "token")
)
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Opaque, random token string (UUID-based). Unique across all rows. */
    @Column(nullable = false, unique = true)
    private String token;

    /** The user this refresh token was issued for. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** UTC timestamp after which this token must no longer be accepted. */
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    /** UTC timestamp set once at row creation. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Required by JPA; not intended for direct use. */
    protected RefreshToken() {}

    /**
     * @param token     opaque random token string
     * @param user      the owning user
     * @param expiresAt absolute expiry instant (UTC)
     */
    public RefreshToken(String token, User user, Instant expiresAt) {
        this.token = token;
        this.user = user;
        this.expiresAt = expiresAt;
    }

    @PrePersist
    private void onCreate() {
        createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getToken() { return token; }
    public User getUser() { return user; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getCreatedAt() { return createdAt; }
}
