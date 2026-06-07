package com.example.auth.exception;

/**
 * Thrown when a JWT or refresh token fails validation — for example, because
 * it is missing, malformed, expired, or has been explicitly revoked (logout).
 *
 * <p>Mapped to HTTP 401 Unauthorized by {@link GlobalExceptionHandler}.
 */
public class InvalidTokenException extends RuntimeException {

    /**
     * @param message descriptive reason for the failure
     */
    public InvalidTokenException(String message) {
        super(message);
    }
}
