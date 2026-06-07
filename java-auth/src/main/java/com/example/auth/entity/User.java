package com.example.auth.entity;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * JPA entity representing a registered user account.
 *
 * <p>Maps to the {@code users} table. The {@code username} column carries a
 * unique constraint at both the database level and the application level
 * (enforced in {@code AuthServiceImpl}).
 *
 * <p>Passwords are <strong>never</strong> stored in plain text; only the
 * BCrypt hash is persisted in {@code password_hash}.
 */
@Entity
@Table(
    name = "users",
    indexes = @Index(name = "idx_users_username", columnList = "username")
)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique login name chosen at registration; used as the JWT subject. */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** BCrypt-hashed password. Never exposed in API responses. */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    public enum Status { ACTIVE, DELETED }

    /** Role assigned to this user, e.g. {@code "USER"} or {@code "ADMIN"}. */
    @Column(name = "role", nullable = false, length = 50)
    private String role = "USER";

    /** Lifecycle status of the account. Deleted users cannot log in. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Status status = Status.ACTIVE;

    /** UTC timestamp set once at row creation. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** UTC timestamp updated automatically on every modification. */
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Required by JPA; not intended for direct use. */
    protected User() {}

    /**
     * @param username     unique username (already validated by the caller)
     * @param passwordHash BCrypt hash of the raw password
     */
    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

    @PrePersist
    private void onCreate() {
        createdAt = updatedAt = Instant.now();
    }

    @PreUpdate
    private void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
