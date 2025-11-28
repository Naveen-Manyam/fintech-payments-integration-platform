package com.phonepe.payment.util;

public interface TrackExceptionService {
    void logException(Exception ex);
    void logException(Exception ex, String serviceName);
    void logExceptionWithContext(Exception ex, String operation, String transactionId, Object context);
    void logExceptionWithContext(Exception ex, String operation, String transactionId, Object context, String serviceName);
    void logPerformanceMetric(String operation, long executionTimeMs, boolean isSlowOperation);
}
