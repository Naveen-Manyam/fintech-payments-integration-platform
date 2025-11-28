package com.phonepe.payment.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler for the entire PhonePe MiddleWare application.
 *
 * <p>
 * This controller advice provides centralized exception handling for all
 * unhandled exceptions across the application. It serves as the fallback
 * exception handler with the lowest precedence, ensuring that any exceptions
 * not caught by module-specific handlers are properly handled and logged.
 * </p>
 *
 * <p>
 * Key Features:
 * <ul>
 * <li>Handles common Spring framework exceptions (validation, HTTP errors)</li>
 * <li>Handles custom ApiException for business logic errors</li>
 * <li>Handles validation errors (ConstraintViolation, MethodArgumentNotValid)</li>
 * <li>Handles database integrity violations</li>
 * <li>Handles WebClient errors from external API calls</li>
 * <li>Provides standardized error responses with unique request IDs</li>
 * <li>Comprehensive structured logging for all exceptions</li>
 * <li>Security violation detection and logging</li>
 * <li>Automatic exception persistence via TrackExceptionService</li>
 * <li>User-friendly error messages for client applications</li>
 * </ul>
 *
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 * @see TrackExceptionService
 * @see FailureApiResponse
 * @see ApiException
 */
@RestControllerAdvice
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalApplicationExceptionHandler {

    @Autowired
    private TrackExceptionService trackExceptionService;

    /**
     * Extract service name from request URI
     * Example: /api/v1/dqr/init -> DQR
     * Example: /api/v1/payment-link/create -> PAYMENT-LINK
     */
    private String extractServiceName(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri != null && uri.contains("/api/")) {
            String[] parts = uri.split("/");
            // URL format: /api/v1/service-name/endpoint
            // parts[0] = ""
            // parts[1] = "api"
            // parts[2] = "v1" (version)
            // parts[3] = "service-name" (what we want)
            if (parts.length > 3) {
                // Skip version (v1, v2, etc.) and get service name
                String potentialVersion = parts[2];
                if (potentialVersion.matches("^v\\d+$")) {
                    // It's a version, return the next part as service name
                    return parts[3].toUpperCase();
                } else {
                    // No version, this is the service name
                    return potentialVersion.toUpperCase();
                }
            }
        }
        return "UNKNOWN";
    }

    /**
     * Handles custom ApiException thrown from business logic across all services.
     *
     * @param ex      The API exception
     * @param request The HTTP request
     * @return ResponseEntity with failure response and appropriate HTTP status
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<?> handleApiException(ApiException ex, HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        StructuredLogger.forLogger(log)
                .operation("API_EXCEPTION")
                .requestId(requestId)
                .field("exceptionType", "ApiException")
                .field("errorCode", ex.getErrorCode())
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .httpStatus(ex.getHttpStatus().value())
                .error(ex)
                .timestamp()
                .error("API exception occurred: " + ex.getMessage(), ex);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(ex.getHttpStatus())
                .body(new FailureApiResponse<>(false, ex.getErrorCode(), ex.getMessage(), null));
    }

    /**
     * Handles constraint violation exceptions thrown during entity persistence.
     * Extracts clean validation messages from Jakarta Bean Validation constraints.
     *
     * @param ex      The constraint violation exception
     * @param request The HTTP request
     * @return ResponseEntity with user-friendly validation error message
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        String errorMessage = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));

        StructuredLogger.forLogger(log)
                .operation("CONSTRAINT_VIOLATION")
                .requestId(requestId)
                .field("exceptionType", "ConstraintViolationException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .field("validationErrors", errorMessage)
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .error(ex)
                .timestamp()
                .warn("Constraint violation: " + errorMessage);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new FailureApiResponse<>(false, "VALIDATION_ERROR", errorMessage, null));
    }

    /**
     * Handles database constraint violations (unique constraints, foreign keys, etc.).
     * Provides user-friendly messages for common database constraint violations.
     *
     * @param ex      The data integrity violation exception
     * @param request The HTTP request
     * @return ResponseEntity with clear error message
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDataIntegrityViolation(DataIntegrityViolationException ex,
            HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        String errorMessage = "Data integrity constraint violated";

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

        StructuredLogger.forLogger(log)
                .operation("DATA_INTEGRITY_VIOLATION")
                .requestId(requestId)
                .field("exceptionType", "DataIntegrityViolationException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .error(ex)
                .timestamp()
                .warn("Data integrity violation: " + exceptionMessage);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new FailureApiResponse<>(false, "DATA_INTEGRITY_ERROR", errorMessage, null));
    }

    /**
     * Handles JSON processing exceptions.
     *
     * @param ex      The JSON processing exception
     * @param request The HTTP request
     * @return ResponseEntity with error message
     */
    @ExceptionHandler(JsonProcessingException.class)
    public ResponseEntity<?> handleJsonProcessingException(JsonProcessingException ex, HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        StructuredLogger.forLogger(log)
                .operation("JSON_PROCESSING_ERROR")
                .requestId(requestId)
                .field("exceptionType", "JsonProcessingException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .error(ex)
                .timestamp()
                .error("JSON processing error", ex);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new FailureApiResponse<>(false, "JSON_PROCESSING_ERROR", "Invalid JSON format", null));
    }

    /**
     * Handles WebClient response exceptions from external API calls.
     *
     * @param ex      The WebClient response exception
     * @param request The HTTP request
     * @return ResponseEntity with error message
     */
    @ExceptionHandler(WebClientResponseException.class)
    public ResponseEntity<?> handleWebClientResponseException(WebClientResponseException ex,
            HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        StructuredLogger.forLogger(log)
                .operation("EXTERNAL_API_ERROR")
                .requestId(requestId)
                .field("exceptionType", "WebClientResponseException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .field("externalApiStatus", ex.getStatusCode().value())
                .httpStatus(HttpStatus.SERVICE_UNAVAILABLE.value())
                .error(ex)
                .timestamp()
                .error("External API error: HTTP " + ex.getStatusCode(), ex);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new FailureApiResponse<>(false, "EXTERNAL_API_ERROR",
                        "External service returned an error. Please try again later", null));
    }

    /**
     * Handles WebClient request exceptions (connection failures, timeouts).
     *
     * @param ex      The WebClient request exception
     * @param request The HTTP request
     * @return ResponseEntity with error message
     */
    @ExceptionHandler(WebClientRequestException.class)
    public ResponseEntity<?> handleWebClientRequestException(WebClientRequestException ex, HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        StructuredLogger.forLogger(log)
                .operation("EXTERNAL_API_CONNECTION_ERROR")
                .requestId(requestId)
                .field("exceptionType", "WebClientRequestException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .httpStatus(HttpStatus.SERVICE_UNAVAILABLE.value())
                .error(ex)
                .timestamp()
                .error("Failed to connect to external API", ex);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new FailureApiResponse<>(false, "EXTERNAL_API_CONNECTION_ERROR",
                        "Unable to connect to external service. Please try again later", null));
    }

    /**
     * Handles generic WebClient exceptions.
     *
     * @param ex      The WebClient exception
     * @param request The HTTP request
     * @return ResponseEntity with error message
     */
    @ExceptionHandler(WebClientException.class)
    public ResponseEntity<?> handleWebClientException(WebClientException ex, HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        StructuredLogger.forLogger(log)
                .operation("WEBCLIENT_ERROR")
                .requestId(requestId)
                .field("exceptionType", "WebClientException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .httpStatus(HttpStatus.SERVICE_UNAVAILABLE.value())
                .error(ex)
                .timestamp()
                .error("WebClient error occurred", ex);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new FailureApiResponse<>(false, "SERVICE_UNAVAILABLE",
                        "External service is unavailable. Please try again later", null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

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

        StructuredLogger.forLogger(log)
                .operation("VALIDATION_ERROR")
                .requestId(requestId)
                .field("exceptionType", "MethodArgumentNotValidException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .field("validationErrors", errorMessage)
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .error(ex)
                .timestamp()
                .warn("Validation failed: " + errorMessage);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new FailureApiResponse<>(false, "VALIDATION_ERROR", errorMessage, null));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        StructuredLogger.forLogger(log)
                .operation("MALFORMED_REQUEST")
                .requestId(requestId)
                .field("exceptionType", "HttpMessageNotReadableException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .error(ex)
                .timestamp()
                .error("Malformed JSON request", ex);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new FailureApiResponse<>(false, "MALFORMED_REQUEST",
                        "Invalid JSON format in request body", null));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<?> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        StructuredLogger.forLogger(log)
                .operation("METHOD_NOT_SUPPORTED")
                .requestId(requestId)
                .field("exceptionType", "HttpRequestMethodNotSupportedException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .field("supportedMethods", Arrays.toString(ex.getSupportedMethods()))
                .httpStatus(HttpStatus.METHOD_NOT_ALLOWED.value())
                .error(ex)
                .timestamp()
                .error("HTTP method not supported", ex);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(new FailureApiResponse<>(false, "METHOD_NOT_SUPPORTED",
                        "HTTP method " + request.getMethod() + " not supported for this endpoint", null));
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<?> handleNoHandlerFound(NoHandlerFoundException ex, HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        StructuredLogger.forLogger(log)
                .operation("ENDPOINT_NOT_FOUND")
                .requestId(requestId)
                .field("exceptionType", "NoHandlerFoundException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .httpStatus(HttpStatus.NOT_FOUND.value())
                .error(ex)
                .timestamp()
                .error("Endpoint not found", ex);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new FailureApiResponse<>(false, "ENDPOINT_NOT_FOUND",
                        "The requested endpoint was not found", null));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<?> handleMissingParams(MissingServletRequestParameterException ex,
            HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        StructuredLogger.forLogger(log)
                .operation("MISSING_PARAMETER")
                .requestId(requestId)
                .field("exceptionType", "MissingServletRequestParameterException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .field("missingParameter", ex.getParameterName())
                .field("parameterType", ex.getParameterType())
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .error(ex)
                .timestamp()
                .error("Missing required parameter", ex);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new FailureApiResponse<>(false, "MISSING_PARAMETER",
                        "Missing required parameter: " + ex.getParameterName(), null));
    }

    @SuppressWarnings("null")
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<?> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        StructuredLogger.forLogger(log)
                .operation("TYPE_MISMATCH")
                .requestId(requestId)
                .field("exceptionType", "MethodArgumentTypeMismatchException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .field("parameterName", ex.getName())
                .field("providedValue", ex.getValue())
                .field("requiredType", ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown")
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .error(ex)
                .timestamp()
                .error("Parameter type mismatch", ex);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new FailureApiResponse<>(false, "TYPE_MISMATCH",
                        "Invalid parameter type for: " + ex.getName(), null));
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<?> handleSecurityException(SecurityException ex, HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        StructuredLogger.forLogger(log)
                .operation("SECURITY_EXCEPTION")
                .requestId(requestId)
                .field("exceptionType", "SecurityException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .field("remoteAddr", request.getRemoteAddr())
                .field("userAgent", request.getHeader("User-Agent"))
                .httpStatus(HttpStatus.FORBIDDEN.value())
                .error(ex)
                .timestamp()
                .error("Security violation detected", ex);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new FailureApiResponse<>(false, "SECURITY_VIOLATION",
                        "Access denied", null));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        StructuredLogger.forLogger(log)
                .operation("ILLEGAL_ARGUMENT")
                .requestId(requestId)
                .field("exceptionType", "IllegalArgumentException")
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .error(ex)
                .timestamp()
                .error("Invalid argument provided", ex);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new FailureApiResponse<>(false, "INVALID_ARGUMENT",
                        ex.getMessage() != null ? ex.getMessage() : "Invalid argument provided", null));
    }

    // Catch-all handler for any unhandled exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGlobalException(Exception ex, HttpServletRequest request) {
        String requestId = StructuredLogger.generateRequestId();
        String serviceName = extractServiceName(request);

        StructuredLogger.forLogger(log)
                .operation("UNHANDLED_EXCEPTION")
                .requestId(requestId)
                .field("exceptionType", ex.getClass().getSimpleName())
                .field("serviceName", serviceName)
                .field("endpoint", request.getRequestURI())
                .field("method", request.getMethod())
                .field("timestamp", LocalDateTime.now().toString())
                .field("remoteAddr", request.getRemoteAddr())
                .field("userAgent", request.getHeader("User-Agent"))
                .httpStatus(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error(ex)
                .timestamp()
                .error("Unhandled exception occurred", ex);

        trackExceptionService.logException(ex, serviceName);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new FailureApiResponse<>(false, "INTERNAL_SERVER_ERROR",
                        "An unexpected error occurred. Please contact support with request ID: " + requestId, null));
    }
}
