
package com.phonepe.payment.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundTransactionResponse {

    private String code;

    private String message;

    private RefundData data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefundData {

        @JsonProperty("transactionId")
        private String refundTransactionId;

        @JsonProperty("merchantId")
        private String merchantId;

        @JsonProperty("amount")
        private double amount;

        @JsonProperty("status")
        private String status;
    }
}
