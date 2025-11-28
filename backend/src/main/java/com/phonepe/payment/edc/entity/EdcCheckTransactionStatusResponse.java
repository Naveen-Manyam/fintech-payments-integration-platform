package com.phonepe.payment.edc.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "edc_transactions_status_response")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EdcCheckTransactionStatusResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean success;

    private String code;

    private String message;

    @Embedded
    private PaymentData data;

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentData {

        private String merchantId;
        private String storeId;
        private String terminalId;
        private String orderId;
        private String transactionId;
        private String referenceNumber;
        private String paymentMode;
        private Long amount;
        private String status;
        private String responseCode;
        private Long timestamp;

        @Transient
        private List<PaymentInstrument> paymentInstruments;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentInstrument {

        private String type;

        @Column(name = "response_amount", nullable = true)
        private Long amount;

        private String last4Digits;

        private String cardNetwork;

        private String cardType;
    }
}