
package com.phonepe.payment.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckTransactionStatusResponse {

    private boolean success;

    private String code;

    private String message;

    private PaymentData data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PaymentData {

        private String merchantId;

        private String transactionId;

        private Long amount;

        private String paymentState;

        private Object paymentInstrument; // Keeping as Object for flexibility
    }
}
