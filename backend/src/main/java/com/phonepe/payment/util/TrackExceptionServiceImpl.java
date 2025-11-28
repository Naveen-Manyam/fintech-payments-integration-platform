package com.phonepe.payment.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;

/**
 * Service for tracking and persisting exceptions with comprehensive logging.
 *
 * <p>
 * This service provides centralized exception tracking functionality that
 * captures, logs, and persists exception information to the database for
 * monitoring and debugging purposes. It supports both simple exception logging
 * and contextual exception tracking with business operation details.
 * </p>
 *
 * <p>
 * Key Features:
 * <ul>
 * <li>Automatic exception persistence to database</li>
 * <li>Structured logging with unique exception IDs</li>
 * <li>Context-aware exception tracking with transaction IDs</li>
 * <li>Performance metrics for exception handling operations</li>
 * <li>Fallback handling for persistence failures</li>
 * <li>Stack trace capture and storage</li>
 * </ul>
 *
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 * @see StructuredLogger
 * @see TrackExceptionRepository
 */
@Service
@Slf4j
public class TrackExceptionServiceImpl implements TrackExceptionService {

    @Autowired
    private TrackExceptionRepository trackExceptionRepository;

    @SuppressWarnings("null")
    @Override
    public void logException(Exception ex) {
        logException(ex, null);
    }

    @SuppressWarnings("null")
    @Override
    public void logException(Exception ex, String serviceName) {
        long startTime = System.currentTimeMillis();
        String exceptionId = StructuredLogger.generateRequestId();

        try {
            StructuredLogger.forLogger(log)
                    .operation("EXCEPTION_TRACKING_START")
                    .field("exceptionId", exceptionId)
                    .field("exceptionType", ex.getClass().getSimpleName())
                    .field("exceptionMessage", ex.getMessage())
                    .field("serviceName", serviceName)
                    .timestamp()
                    .debug("Starting exception tracking and persistence");

            ExceptionTrackResponse exceptionLog = ExceptionTrackResponse.builder()
                    .message(ex.getMessage())
                    .exception(getStackTraceAsString(ex))
                    .serviceName(serviceName)
                    .createdAt(LocalDateTime.now())
                    .build();

            trackExceptionRepository.save(exceptionLog);

            StructuredLogger.forLogger(log)
                    .operation("EXCEPTION_TRACKING_SUCCESS")
                    .field("exceptionId", exceptionId)
                    .field("exceptionType", ex.getClass().getSimpleName())
                    .field("serviceName", serviceName)
                    .field("persistedToDatabase", true)
                    .responseTime(System.currentTimeMillis() - startTime)
                    .timestamp()
                    .info("Exception tracked and persisted successfully");

        } catch (Exception persistenceException) {
            StructuredLogger.forLogger(log)
                    .operation("EXCEPTION_TRACKING_ERROR")
                    .field("exceptionId", exceptionId)
                    .field("originalExceptionType", ex.getClass().getSimpleName())
                    .field("serviceName", serviceName)
                    .field("persistenceError", persistenceException.getMessage())
                    .error(persistenceException)
                    .responseTime(System.currentTimeMillis() - startTime)
                    .timestamp()
                    .error("Failed to persist exception to database", persistenceException);
        }
    }

    @SuppressWarnings("null")
    @Override
    public void logExceptionWithContext(Exception ex, String operation, String transactionId, Object context) {
        logExceptionWithContext(ex, operation, transactionId, context, null);
    }

    @SuppressWarnings("null")
    @Override
    public void logExceptionWithContext(Exception ex, String operation, String transactionId, Object context, String serviceName) {
        long startTime = System.currentTimeMillis();
        String exceptionId = StructuredLogger.generateRequestId();

        try {
            StructuredLogger.forLogger(log)
                    .operation("EXCEPTION_TRACKING_WITH_CONTEXT_START")
                    .field("exceptionId", exceptionId)
                    .field("businessOperation", operation)
                    .transactionId(transactionId)
                    .field("exceptionType", ex.getClass().getSimpleName())
                    .field("serviceName", serviceName)
                    .field("context", context)
                    .timestamp()
                    .debug("Starting exception tracking with business context");

            ExceptionTrackResponse exceptionLog = ExceptionTrackResponse.builder()
                    .message(ex.getMessage())
                    .exception(getStackTraceAsString(ex))
                    .serviceName(serviceName)
                    .createdAt(LocalDateTime.now())
                    .build();

            trackExceptionRepository.save(exceptionLog);

            StructuredLogger.forLogger(log)
                    .operation("EXCEPTION_TRACKING_WITH_CONTEXT_SUCCESS")
                    .field("exceptionId", exceptionId)
                    .field("businessOperation", operation)
                    .transactionId(transactionId)
                    .field("serviceName", serviceName)
                    .responseTime(System.currentTimeMillis() - startTime)
                    .timestamp()
                    .info("Exception with context tracked and persisted successfully");

        } catch (Exception persistenceException) {
            StructuredLogger.forLogger(log)
                    .operation("EXCEPTION_TRACKING_WITH_CONTEXT_ERROR")
                    .field("exceptionId", exceptionId)
                    .field("businessOperation", operation)
                    .transactionId(transactionId)
                    .field("serviceName", serviceName)
                    .error(persistenceException)
                    .responseTime(System.currentTimeMillis() - startTime)
                    .timestamp()
                    .error("Failed to persist exception with context to database", persistenceException);
        }
    }

    private String getStackTraceAsString(Throwable ex) {
        StringWriter sw = new StringWriter();
        ex.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    @Override
    public void logPerformanceMetric(String operation, long executionTimeMs, boolean isSlowOperation) {
        StructuredLogger.Patterns.logPerformanceMetric(log, operation, "TrackExceptionService",
                executionTimeMs, isSlowOperation);
    }
}
