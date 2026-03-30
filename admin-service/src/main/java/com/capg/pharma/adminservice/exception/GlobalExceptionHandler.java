package com.capg.pharma.adminservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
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
 * Centralized exception handler for the Admin Service.
 * NOTE: FeignException handlers are intentionally removed — Resilience4j
 * @CircuitBreaker fallback methods handle Feign failures now. If we kept
 * FeignException handlers here, they would intercept before the fallback runs.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /* Method: handleAdminService
     * Description: Handles admin business rule violations.
     * @param ex - the exception
     * @return 400 Bad Request with error details
     */
    @ExceptionHandler(AdminServiceException.class)
    public ResponseEntity<Map<String, Object>> handleAdminService(AdminServiceException ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /* Method: handleAccessDenied
     * Description: Handles insufficient permissions — user lacks ADMIN role.
     * @param ex - the access denied exception
     * @return 403 Forbidden
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        return buildError(HttpStatus.FORBIDDEN, "Access denied: ADMIN role required");
    }

    /* Method: handleValidation
     * Description: Handles Bean Validation failures on request bodies.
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

    /* Method: handleGeneric
     * Description: Catch-all handler for any unexpected exceptions including
     *              RuntimeExceptions thrown by Resilience4j fallback methods
     *              when a downstream service is unavailable.
     * @param ex - the unexpected exception
     * @return 503 Service Unavailable for downstream failures, 500 for others
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        String msg = ex.getMessage();
        if (msg != null && msg.contains("unavailable")) {
            return buildError(HttpStatus.SERVICE_UNAVAILABLE, msg);
        }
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
