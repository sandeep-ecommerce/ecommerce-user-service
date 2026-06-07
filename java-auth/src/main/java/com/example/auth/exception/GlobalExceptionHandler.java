package com.example.auth.exception;

import com.example.auth.dto.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralised exception handler for all REST controllers in the auth service.
 *
 * <p>Maps domain exceptions and Spring validation failures to consistent
 * {@link ErrorResponse} payloads so every error — regardless of origin — has
 * the same JSON shape as successful responses.
 *
 * <p>Handler precedence (most specific first):
 * <ol>
 *   <li>{@link MethodArgumentNotValidException} — bean-validation failures → 422</li>
 *   <li>{@link UserAlreadyExistsException} → 409</li>
 *   <li>{@link InvalidCredentialsException} → 401</li>
 *   <li>{@link InvalidTokenException} → 401</li>
 *   <li>{@link IllegalArgumentException} → 400</li>
 *   <li>{@link Exception} (catch-all) → 500</li>
 * </ol>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles {@code @Valid} annotation failures on request bodies.
     *
     * <p>Returns HTTP 422 with a {@code errors} map where each key is the
     * offending field name and each value is the constraint message.
     *
     * @param ex Spring's validation exception containing all field errors
     * @return 422 response with field-level error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> fieldErrors.put(fe.getField(), fe.getDefaultMessage()));

        ErrorResponse body = new ErrorResponse(
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                "Validation Failed",
                "One or more fields are invalid",
                fieldErrors
        );
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(body);
    }

    /**
     * Handles duplicate-username registration attempts.
     *
     * @param ex exception carrying the conflict detail
     * @return 409 Conflict
     */
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleUserAlreadyExists(UserAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                new ErrorResponse(HttpStatus.CONFLICT.value(), "Conflict", ex.getMessage()));
    }

    /**
     * Handles failed login attempts.
     *
     * @param ex exception with the (generic) reason
     * @return 401 Unauthorized
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                new ErrorResponse(HttpStatus.UNAUTHORIZED.value(), "Unauthorized", ex.getMessage()));
    }

    /**
     * Handles invalid, expired, or revoked JWT / refresh-token errors.
     *
     * @param ex exception with the reason
     * @return 401 Unauthorized
     */
    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ErrorResponse> handleInvalidToken(InvalidTokenException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                new ErrorResponse(HttpStatus.UNAUTHORIZED.value(), "Unauthorized", ex.getMessage()));
    }

    /**
     * Handles explicit bad-request conditions raised by the service or
     * controller layer (e.g., missing required fields in untyped endpoints).
     *
     * @param ex exception with the reason
     * @return 400 Bad Request
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Bad Request", ex.getMessage()));
    }

    /**
     * Catch-all handler for any unhandled {@link Exception}.
     *
     * <p>Returns HTTP 500 without leaking internal stack-trace details to the
     * caller. The original exception should be logged at the service layer.
     *
     * @param ex the unhandled exception
     * @return 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ErrorResponse(
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "Internal Server Error",
                        "An unexpected error occurred. Please try again later."
                ));
    }
}
