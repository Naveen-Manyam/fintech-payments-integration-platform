package com.phonepe.payment.collect.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity class representing a PhonePe Collect Call response.
 *
 * <p>This entity stores the response details from PhonePe collect call API,
 * including transaction status, generated transaction ID, and merchant information
 * returned after initiating a collect call transaction.</p>
 *
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 * @see CollectCallRequest
 */
@Entity
@Table(name = "collect_call_response")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CollectCallResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Boolean success;

    private String code;

    private String message;

    @Embedded
    private CollectCallResponseData data;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CollectCallResponseData {

        private String transactionId;

        private String merchantOrderId;

        private Integer amount;

        private String merchantId;

        private String providerReferenceId;


    }
}