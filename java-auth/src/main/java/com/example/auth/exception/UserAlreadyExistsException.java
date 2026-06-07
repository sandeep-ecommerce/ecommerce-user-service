package com.example.auth.exception;

/**
 * Thrown when a registration attempt uses a username that is already present
 * in the {@code users} table.
 *
 * <p>Mapped to HTTP 409 Conflict by {@link GlobalExceptionHandler}.
 */
public class UserAlreadyExistsException extends RuntimeException {

    /**
     * @param message descriptive message (e.g., "Username 'alice' is already taken")
     */
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
