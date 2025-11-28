
package com.phonepe.payment.common.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_refund_response")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String message;
    private String refundTransactionId; // From RefundData
    private String merchantId; // From RefundData
    private double amount; // From RefundData
    private String status; // From RefundData
    private String serviceType; // e.g., DQR, COLLECT_CALL, PAYMENT_LINK

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
