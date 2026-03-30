package com.capg.pharma.authservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/*
 * GlobalExceptionHandler Class
 *
 * Centralized exception handler for the Auth Service.
 * Catches domain exceptions and validation errors, converting them into
 * consistent JSON error responses with timestamp, status, error, and message.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /* Method: handleUserAlreadyExists
     * Description: Handles duplicate email registration attempts.
     * @param ex - the exception thrown by AuthService
     * @return 409 Conflict with error details
     */
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleUserAlreadyExists(UserAlreadyExistsException ex) {
        return buildError(HttpStatus.CONFLICT, ex.getMessage());
    }

    /* Method: handleUserNotFound
     * Description: Handles login attempts with an unregistered email.
     * @param ex - the exception thrown by AuthService
     * @return 404 Not Found with error details
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFound(UserNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /* Method: handleInvalidCredentials
     * Description: Handles login attempts with a wrong password.
     * @param ex - the exception thrown by AuthService
     * @return 401 Unauthorized with error details
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidCredentials(InvalidCredentialsException ex) {
        return buildError(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    /* Method: handleValidation
     * Description: Handles Bean Validation failures on request bodies.
     *              Returns a map of field names to their specific error messages.
     * @param ex - the validation exception with field-level errors
     * @return 400 Bad Request with fieldErrors map
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fe.getField(), fe.getDefaultMessage());
        }
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Validation Failed");
        body.put("fieldErrors", fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /* Method: handleIllegalArgument
     * Description: Handles invalid role names and other illegal argument errors.
     * @param ex - the exception
     * @return 400 Bad Request with error details
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /* Method: handleGeneric
     * Description: Catch-all handler for any unexpected exceptions.
     * @param ex - the unexpected exception
     * @return 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }

    /* Method: buildError
     * Description: Builds a standardized error response body with timestamp,
     *              HTTP status code, reason phrase, and message.
     * @param status  - the HTTP status to return
     * @param message - the human-readable error message
     * @return ResponseEntity with the error body
     */
    private ResponseEntity<Map<String, Object>> buildError(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
