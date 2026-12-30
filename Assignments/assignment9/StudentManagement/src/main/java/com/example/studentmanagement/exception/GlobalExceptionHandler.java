package com.example.studentmanagement.exception;

import com.example.studentmanagement.logging.CorrelationIdFilter;
import com.example.studentmanagement.logging.LogSanitizer;
import io.swagger.v3.oas.annotations.media.Schema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(StudentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleStudentNotFound(StudentNotFoundException ex) {
        LOGGER.warn("Resource not found: {}", LogSanitizer.redactSecrets(ex.getMessage()));
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException ex) {
        LOGGER.warn("Invalid request: {}", LogSanitizer.redactSecrets(ex.getMessage()));
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> fieldErrors.put(err.getField(), err.getDefaultMessage()));
        // Log only field names and rules; never log raw rejected values (may contain PII or secrets)
        LOGGER.warn("Validation failed for fields={}", fieldErrors.keySet());
        return buildResponse(HttpStatus.BAD_REQUEST, "Validation failed", fieldErrors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableJson(HttpMessageNotReadableException ex) {
        LOGGER.warn("Malformed JSON request body rejected");
        return buildResponse(HttpStatus.BAD_REQUEST, "Malformed or unreadable JSON request body", null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        LOGGER.warn("Type mismatch for parameter={}", ex.getName());
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid value for parameter '" + ex.getName() + "'",
                null
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        LOGGER.error("Database constraint violation during persistence errorType={}",
                ex.getClass().getSimpleName());
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Database constraint violation (for example, duplicate email address)",
                null
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedFailure(Exception ex) {
        // ERROR level for unexpected service failures; log sanitized message and origin
        // instead of raw exception text so tokens/passwords in exception messages never leak.
        String origin = ex.getStackTrace().length > 0 ? ex.getStackTrace()[0].toString() : "unknown";
        LOGGER.error("Unexpected service failure errorType={} message={} origin={}",
                ex.getClass().getSimpleName(),
                LogSanitizer.redactSecrets(ex.getMessage()),
                origin);
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please share correlationId with support.",
                null
        );
    }

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            Map<String, String> errors) {
        String correlationId = MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);
        ErrorResponse body = new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                message,
                Instant.now(),
                correlationId,
                errors
        );
        return ResponseEntity.status(status).body(body);
    }

    @Schema(description = "Standard error response returned when a request fails")
    public record ErrorResponse(
            @Schema(example = "400") int status,
            @Schema(example = "Bad Request") String error,
            @Schema(example = "Validation failed") String message,
            Instant timestamp,
            @Schema(example = "req-12345") String correlationId,
            Map<String, String> errors
    ) {
    }
}
