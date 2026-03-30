package com.capg.pharma.orderservice.exception;

import feign.FeignException;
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
 * Centralized exception handler for the Order Service.
 * Handles domain exceptions and Feign client errors from downstream services,
 * converting them into standardized JSON error responses.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /* Method: handleOrderNotFound
     * Description: Handles order not found errors.
     * @param ex - the exception
     * @return 404 Not Found
     */
    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleOrderNotFound(OrderNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /* Method: handleInvalidStatus
     * Description: Handles invalid order status string errors.
     * @param ex - the exception
     * @return 400 Bad Request
     */
    @ExceptionHandler(InvalidOrderStatusException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidStatus(InvalidOrderStatusException ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /* Method: handleFeignNotFound
     * Description: Handles Feign 404 errors (e.g. medicine not found in catalog).
     * @param ex - the Feign exception
     * @return 400 Bad Request
     */
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Map<String, Object>> handleFeignNotFound(FeignException.NotFound ex) {
        return buildError(HttpStatus.BAD_REQUEST, "Referenced resource not found: " + ex.getMessage());
    }

    /* Method: handleFeign
     * Description: Handles other Feign errors when a downstream service is unavailable.
     * @param ex - the Feign exception
     * @return 503 Service Unavailable
     */
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> handleFeign(FeignException ex) {
        return buildError(HttpStatus.SERVICE_UNAVAILABLE, "Downstream service error: " + ex.status());
    }

    /* Method: handleAccessDenied
     * Description: Handles insufficient permissions errors.
     * @param ex - the access denied exception
     * @return 403 Forbidden
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        return buildError(HttpStatus.FORBIDDEN, "Access denied: insufficient permissions");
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
