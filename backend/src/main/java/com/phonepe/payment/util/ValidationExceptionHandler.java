package com.phonepe.payment.util;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Global validation exception handler for Jakarta Bean Validation errors.
 *
 * <p>This handler intercepts validation failures and converts them into
 * standardized FailureApiResponse objects consistent with the application's
 * error response format.</p>
 *
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 */
@RestControllerAdvice
@Slf4j
public class ValidationExceptionHandler {

    /**
     * Handles validation exceptions thrown when request body validation fails.
     *
     * @param ex The validation exception
     * @return ResponseEntity with FailureApiResponse containing validation error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<FailureApiResponse<Object>> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex) {

        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();

        String errorMessage;
        if (fieldErrors.size() == 1) {
            errorMessage = fieldErrors.get(0).getDefaultMessage();
        } else {
            // Multiple validation errors
            errorMessage = fieldErrors.stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.joining(", "));
        }

        log.warn("Validation failed: {}", errorMessage);

        FailureApiResponse<Object> failureResponse = FailureApiResponse.<Object>builder()
                .success(false)
                .code("VALIDATION_ERROR")
                .message(errorMessage)
                .data(null)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(failureResponse);
    }

    /**
     * Handles constraint violation exceptions thrown during entity persistence.
     * Extracts clean validation messages from Jakarta Bean Validation constraints.
     *
     * @param ex The constraint violation exception
     * @return ResponseEntity with FailureApiResponse containing clear validation error message
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<FailureApiResponse<Object>> handleConstraintViolation(
            ConstraintViolationException ex) {

        String errorMessage = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));

        log.warn("Constraint violation: {}", errorMessage);

        FailureApiResponse<Object> failureResponse = FailureApiResponse.<Object>builder()
                .success(false)
                .code("VALIDATION_ERROR")
                .message(errorMessage)
                .data(null)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(failureResponse);
    }

    /**
     * Handles database constraint violations (unique constraints, foreign keys, etc.).
     * Provides user-friendly messages for common database constraint violations.
     *
     * @param ex The data integrity violation exception
     * @return ResponseEntity with FailureApiResponse containing clear error message
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<FailureApiResponse<Object>> handleDataIntegrityViolation(
            DataIntegrityViolationException ex) {

        String errorMessage = "Data integrity constraint violated";

        // Extract user-friendly message from the exception
        String exceptionMessage = ex.getMostSpecificCause().getMessage();
        if (exceptionMessage != null) {
            if (exceptionMessage.contains("duplicate key") || exceptionMessage.contains("unique constraint")) {
                errorMessage = "A record with this information already exists";
            } else if (exceptionMessage.contains("foreign key")) {
                errorMessage = "Referenced record does not exist";
            } else if (exceptionMessage.contains("not-null")) {
                errorMessage = "Required field is missing";
            }
        }

        log.warn("Data integrity violation: {}", exceptionMessage);

        FailureApiResponse<Object> failureResponse = FailureApiResponse.<Object>builder()
                .success(false)
                .code("DATA_INTEGRITY_ERROR")
                .message(errorMessage)
                .data(null)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(failureResponse);
    }
}
