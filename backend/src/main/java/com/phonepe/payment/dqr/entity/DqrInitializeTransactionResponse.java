package com.phonepe.payment.dqr.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "dqr_initialize_transaction_response")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DqrInitializeTransactionResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean success;

    private String code;

    private String message;

    @Embedded
    private DataDto data;

    @Embeddable
    @Data
    public static class DataDto {
        private String transactionId;

        private double amount;

        private String merchantId;

        @Column(length = 5000)
        private String qrString;
    }
}
