package com.example.auth.dto.response;

import java.time.Instant;
import java.util.Map;

/**
 * Standard error envelope returned by {@link com.example.auth.exception.GlobalExceptionHandler}
 * for all failed requests.
 *
 * <p>Example (validation failure):
 * <pre>{@code
 * {
 *   "status":    422,
 *   "error":     "Validation Failed",
 *   "message":   "One or more fields are invalid",
 *   "timestamp": "2024-01-15T10:30:00Z",
 *   "errors": {
 *     "username": "Username must be between 3 and 50 characters",
 *     "password": "Password must be at least 8 characters"
 *   }
 * }
 * }</pre>
 */
public class ErrorResponse {

    private final int status;
    private final String error;
    private final String message;
    private final Instant timestamp;

    /**
     * Field-level validation errors; {@code null} for non-validation failures.
     * Key = field name, value = constraint message.
     */
    private final Map<String, String> errors;

    /**
     * Constructor for general (non-validation) errors.
     *
     * @param status  HTTP status code
     * @param error   short HTTP status description (e.g., "Unauthorized")
     * @param message human-readable detail message
     */
    public ErrorResponse(int status, String error, String message) {
        this(status, error, message, null);
    }

    /**
     * Constructor for validation errors that carry field-level details.
     *
     * @param status  HTTP status code
     * @param error   short HTTP status description
     * @param message summary message
     * @param errors  map of field name → constraint violation message
     */
    public ErrorResponse(int status, String error, String message, Map<String, String> errors) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = Instant.now();
        this.errors = errors;
    }

    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public Instant getTimestamp() { return timestamp; }
    public Map<String, String> getErrors() { return errors; }
}
