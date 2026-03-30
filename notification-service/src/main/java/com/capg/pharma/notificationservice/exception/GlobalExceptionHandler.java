package com.capg.pharma.notificationservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/*
 * GlobalExceptionHandler Class
 *
 * Centralized exception handler for the Notification Service.
 * Converts exceptions into standardized JSON error responses.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /* Method: handleIllegalArgument
     * Description: Handles illegal argument errors.
     * @param ex - the exception
     * @return 400 Bad Request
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
     * Description: Builds a standardized error response body.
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
