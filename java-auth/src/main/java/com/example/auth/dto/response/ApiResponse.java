package com.example.auth.dto.response;

/**
 * Standard API response envelope used for all successful responses.
 *
 * <p>Every endpoint wraps its payload in this type so clients always receive a
 * consistent top-level structure:
 * <pre>{@code
 * {
 *   "success": true,
 *   "message": "Login successful",
 *   "data": { ... }
 * }
 * }</pre>
 *
 * @param <T> type of the response payload; use {@link Void} when there is no data
 */
public class ApiResponse<T> {

    private final boolean success;
    private final String message;
    private final T data;

    private ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    /**
     * Creates a successful response with a message and a data payload.
     *
     * @param message human-readable status message
     * @param data    response payload
     * @param <T>     payload type
     * @return wrapped response
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    /**
     * Creates a successful response with only a message and no data payload.
     * Suitable for operations such as register, logout, etc.
     *
     * @param message human-readable status message
     * @return wrapped response with {@code null} data
     */
    public static ApiResponse<Void> success(String message) {
        return new ApiResponse<>(true, message, null);
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public T getData() { return data; }
}
