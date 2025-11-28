package com.phonepe.payment.util;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Unified custom exception for all API-specific errors across the application.
 *
 * <p>This exception replaces all service-specific exceptions (EdcApiException,
 * DqrApiException, etc.) with a single, centralized exception class that can be
 * used across all modules.</p>
 *
 * <p>The exception includes:
 * <ul>
 *   <li>HTTP status code for proper REST response mapping</li>
 *   <li>Error code for client-side error handling</li>
 *   <li>User-friendly error message</li>
 * </ul>
 *
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 */
@Getter
public class ApiException extends RuntimeException {
    private final HttpStatus httpStatus;
    private final String errorCode;

    /**
     * Creates a new ApiException with HTTP status, error code, and message.
     *
     * @param httpStatus The HTTP status to return
     * @param errorCode  The error code for client-side handling
     * @param message    User-friendly error message
     */
    public ApiException(HttpStatus httpStatus, String errorCode, String message) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
    }

    /**
     * Creates a new ApiException with default INTERNAL_SERVER_ERROR status.
     *
     * @param errorCode The error code for client-side handling
     * @param message   User-friendly error message
     */
    public ApiException(String errorCode, String message) {
        this(HttpStatus.INTERNAL_SERVER_ERROR, errorCode, message);
    }

    /**
     * Creates a BAD_REQUEST ApiException.
     *
     * @param message User-friendly error message
     * @return ApiException with BAD_REQUEST status
     */
    public static ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", message);
    }

    /**
     * Creates a NOT_FOUND ApiException.
     *
     * @param message User-friendly error message
     * @return ApiException with NOT_FOUND status
     */
    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", message);
    }

    /**
     * Creates an UNAUTHORIZED ApiException.
     *
     * @param message User-friendly error message
     * @return ApiException with UNAUTHORIZED status
     */
    public static ApiException unauthorized(String message) {
        return new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", message);
    }

    /**
     * Creates an INTERNAL_SERVER_ERROR ApiException.
     *
     * @param message User-friendly error message
     * @return ApiException with INTERNAL_SERVER_ERROR status
     */
    public static ApiException internalError(String message) {
        return new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", message);
    }

    /**
     * Creates a SERVICE_UNAVAILABLE ApiException.
     *
     * @param message User-friendly error message
     * @return ApiException with SERVICE_UNAVAILABLE status
     */
    public static ApiException serviceUnavailable(String message) {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", message);
    }
}
