package com.phonepe.payment.statistics.service;

import com.phonepe.payment.common.repository.StatusResponseRepository;
import com.phonepe.payment.statistics.dto.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class StatisticsServiceImpl implements StatisticsService {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private StatusResponseRepository statusResponseRepository;
    
    private static final java.util.Map<String, String> SERVICE_TABLE_MAP = new java.util.HashMap<>();
    static {
        SERVICE_TABLE_MAP.put("COLLECT_CALL", "collect_call_request");
        SERVICE_TABLE_MAP.put("DYNAMIC_QR", "dqr_initialize_transaction_request");
        SERVICE_TABLE_MAP.put("EDC", "edc_initialize_transaction_request");
        SERVICE_TABLE_MAP.put("PAYMENT_LINK", "payment_link_request");
    }

    @Override
    public HomepageStats getHomepageStats() {
        log.info("Fetching homepage stats");

        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minus(30, ChronoUnit.DAYS);

        String unionQuery = SERVICE_TABLE_MAP.values().stream()
                .map(tableName -> "SELECT merchant_id, amount, created_at FROM " + tableName)
                .collect(Collectors.joining(" UNION ALL "));

        String sql = "WITH all_transactions_cte AS (" + unionQuery + "), " +
                     "all_filtered_data AS (" +
                     "  SELECT merchant_id, amount, created_at " +
                     "  FROM all_transactions_cte " +
                     "  WHERE created_at >= :startTime AND created_at <= :endTime" +
                     ") " +
                     "SELECT " +
                     "  (SELECT COUNT(*) FROM all_filtered_data) as monthlyTransactionCount, " +
                     "  (SELECT SUM(amount) FROM all_filtered_data) as monthlyVolume, " +
                     "  (SELECT COUNT(DISTINCT merchant_id) FROM all_filtered_data) as activeMerchants";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("startTime", startTime);
        query.setParameter("endTime", endTime);

        Object[] result = (Object[]) query.getSingleResult();

        return HomepageStats.builder()
                .monthlyTransactionCount(((Number) result[0]).longValue())
                .monthlyVolume(((Number) result[1]).longValue() / 100) // Convert paisa to rupees
                .activeMerchants(((Number) result[2]).longValue())
                .build();
    }


    @Override
    public List<ServiceDistribution> getServiceDistribution() {
        log.info("Fetching service distribution stats");

        String unionQuery = SERVICE_TABLE_MAP.entrySet().stream()
            .map(entry -> "SELECT '" + entry.getKey() + "' as service_type FROM " + entry.getValue())
            .collect(Collectors.joining(" UNION ALL "));

        String sql = "SELECT service_type, COUNT(*) as transactionCount " +
                     "FROM (" + unionQuery + ") as all_transactions " +
                     "GROUP BY service_type";

        Query query = entityManager.createNativeQuery(sql);

        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();

        return results.stream()
                .map(row -> new ServiceDistribution((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }

    @Override
    public List<ApiCallsTimeSeriesResponse> getApiCallsTimeSeries(ApiCallsTimeSeriesRequest request) {
        log.info("Fetching API calls time series with request: {}", request);

        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = parseDuration(request.getDuration(), endTime);

        // PostgreSQL date formatting function
        String dateTruncFunction = "TO_CHAR(created_at, '" + ("daily".equalsIgnoreCase(request.getInterval()) ? "YYYY-MM-DD" : "YYYY-MM-DD HH24:00") + "')";

        String sql = buildTimeSeriesQuery(request.getServiceType(), dateTruncFunction);

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("startTime", startTime);
        query.setParameter("endTime", endTime);

        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();

        return results.stream()
                .map(row -> new ApiCallsTimeSeriesResponse((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }

    private String buildTimeSeriesQuery(String serviceType, String dateTruncFunction) {
        StringBuilder queryBuilder = new StringBuilder();

        queryBuilder.append("SELECT time_group, SUM(call_count) as total_calls FROM (");

        boolean first = true;
        if (serviceType != null && !serviceType.isEmpty()) {
            String tableName = SERVICE_TABLE_MAP.get(serviceType.toUpperCase());
            if (tableName != null) {
                appendSubQuery(queryBuilder, tableName, dateTruncFunction);
                first = false;
            }
        } else {
            for (String tableName : SERVICE_TABLE_MAP.values()) {
                if (!first) {
                    queryBuilder.append(" UNION ALL ");
                }
                appendSubQuery(queryBuilder, tableName, dateTruncFunction);
                first = false;
            }
        }

        queryBuilder.append(") AS combined_data GROUP BY time_group ORDER BY time_group");
        return queryBuilder.toString();
    }

    private void appendSubQuery(StringBuilder builder, String tableName, String dateTruncFunction) {
        builder.append("SELECT ")
               .append(dateTruncFunction)
               .append(" as time_group, COUNT(*) as call_count FROM ")
               .append(tableName)
               .append(" WHERE created_at >= :startTime AND created_at <= :endTime GROUP BY time_group");
    }


    @Override
    public List<TransactionStatusDistributionResponse> getTransactionStatusDistribution(
            TransactionStatusDistributionRequest request) {
        log.info("Fetching transaction status distribution with request: {}", request);

        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = parseDuration(request.getDuration(), endTime);

        List<StatusCount> statusCounts;

        // EDC uses a different table and field (status instead of payment_state)
        if ("EDC".equalsIgnoreCase(request.getServiceType())) {
            statusCounts = getEdcStatusDistribution(startTime, endTime);
        } else {
            statusCounts = statusResponseRepository.countByStatus(
                    request.getServiceType(),
                    startTime,
                    endTime
            );
        }

        return statusCounts.stream()
                .map(sc -> new TransactionStatusDistributionResponse(sc.getStatus(), sc.getCount()))
                .collect(Collectors.toList());
    }

    private List<StatusCount> getEdcStatusDistribution(LocalDateTime startTime, LocalDateTime endTime) {
        // Convert LocalDateTime to epoch milliseconds for BIGINT timestamp comparison
        long startTimeMillis = startTime.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        long endTimeMillis = endTime.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();

        String sql = "SELECT status, COUNT(*) as count " +
                     "FROM edc_transactions_status_response " +
                     "WHERE timestamp >= :startTime AND timestamp <= :endTime " +
                     "GROUP BY status";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("startTime", startTimeMillis);
        query.setParameter("endTime", endTimeMillis);

        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();

        return results.stream()
                .map(row -> new StatusCount((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }

    private LocalDateTime parseDuration(String duration, LocalDateTime endTime) {
        if (duration == null || duration.isEmpty()) {
            return endTime.minus(24, ChronoUnit.HOURS); // Default to last 24 hours
        }
        if ("all".equalsIgnoreCase(duration)) {
            return LocalDateTime.of(1970, 1, 1, 0, 0); // Return a very early date for "all"
        }

        long value = Long.parseLong(duration.substring(0, duration.length() - 1));
        char unit = duration.charAt(duration.length() - 1);

        return switch (unit) {
            case 'h' -> endTime.minus(value, ChronoUnit.HOURS);
            case 'd' -> endTime.minus(value, ChronoUnit.DAYS);
            case 'w' -> endTime.minus(value, ChronoUnit.WEEKS);
            case 'm' -> endTime.minus(value, ChronoUnit.MONTHS);
            case 'y' -> endTime.minus(value, ChronoUnit.YEARS);
            default -> endTime.minus(24, ChronoUnit.HOURS); // Default
        };
    }
}
