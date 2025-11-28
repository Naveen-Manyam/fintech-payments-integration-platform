
package com.phonepe.payment.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_cancel_request")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CancelRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    private String transactionId;
    private String provider;
    private String merchantId;
    private String reason;
    private String serviceType; // e.g., DQR, COLLECT_CALL, PAYMENT_LINK

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
