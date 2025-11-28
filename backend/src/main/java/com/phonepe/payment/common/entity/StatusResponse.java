
package com.phonepe.payment.common.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_status_response")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatusResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean success;
    private String code;
    private String message;
    private String transactionId; // From PaymentData
    private String merchantId; // From PaymentData
    private Long amount; // From PaymentData
    private String paymentState; // From PaymentData
    private String paymentInstrument; // From PaymentData
    private String serviceType; // e.g., DQR, COLLECT_CALL, PAYMENT_LINK

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
