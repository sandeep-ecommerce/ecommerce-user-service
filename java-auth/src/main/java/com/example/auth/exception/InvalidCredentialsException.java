package com.example.auth.exception;

/**
 * Thrown when a login attempt fails due to an unrecognised username or an
 * incorrect password.
 *
 * <p>The exception message is intentionally generic ("Invalid username or
 * password") to prevent username enumeration — callers must never reveal
 * <em>which</em> field was wrong.
 *
 * <p>Mapped to HTTP 401 Unauthorized by {@link GlobalExceptionHandler}.
 */
public class InvalidCredentialsException extends RuntimeException {

    /**
     * @param message generic credential-failure message
     */
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
