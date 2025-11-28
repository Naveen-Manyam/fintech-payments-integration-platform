package com.phonepe.payment.staticqr.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.Map;

@Entity
@Table(name = "static_qr_callback_response")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaticQRCallbackResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean success;

    private String code;

    private String message;

    @Embedded
    private CallbackResponseData data;

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CallbackResponseData {

        private String transactionId;

        private String merchantId;

        private String providerReferenceId;

        private int amount;

        private String paymentState;

        private String payResponseCode;

        @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
        @JoinColumn(name = "callback_response_id")
        private List<CallbackPaymentMode> paymentModes;

        @ElementCollection
        @CollectionTable(name = "static_qr_callback_transaction_context", joinColumns = @JoinColumn(name = "response_id"))
        @MapKeyColumn(name = "context_key")
        @Column(name = "context_value")
        private Map<String, String> transactionContext;
    }

    @Entity
    @Table(name = "static_qr_callback_payment_mode")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CallbackPaymentMode {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String mode;

        private int amount;

        private String utr;
    }
}

