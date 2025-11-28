package com.phonepe.payment.common.entity;

import com.phonepe.payment.common.dto.CommonConfig;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "payment_service_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentServiceConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "service_name", nullable = false, unique = true)
    private String serviceName;

    @Column(name = "salt_key", nullable = false)
    private String saltKey;

    @Column(name = "salt_index", nullable = false)
    private String saltIndex;

    @Column(name = "base_url", nullable = false)
    private String baseUrl;

    @Column(name = "numeric_value", nullable = false)
    private String numericValue;

    @Column(name = "callback_url", nullable = false)
    private String callbackUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "config", nullable = false, columnDefinition = "jsonb")
    private CommonConfig config;

    // Connection timeout configurations
    @Builder.Default
    @Column(name = "connection_timeout")
    private Integer connectionTimeout = 30000;

    @Builder.Default
    @Column(name = "read_timeout")
    private Integer readTimeout = 30000;

    @Builder.Default
    @Column(name = "write_timeout")
    private Integer writeTimeout = 30000;

    // Connection pool configurations
    @Builder.Default
    @Column(name = "pool_max_connections")
    private Integer poolMaxConnections = 500;

    @Builder.Default
    @Column(name = "pool_pending_acquire_max")
    private Integer poolPendingAcquireMax = 1000;

    @Builder.Default
    @Column(name = "pool_max_idle_time")
    private Integer poolMaxIdleTime = 20000;

    @Builder.Default
    @Column(name = "pool_max_life_time")
    private Integer poolMaxLifeTime = 60000;

    @Builder.Default
    @Column(name = "pool_evict_interval")
    private Integer poolEvictInterval = 30000;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
