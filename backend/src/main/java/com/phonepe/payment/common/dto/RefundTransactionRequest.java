
package com.phonepe.payment.common.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundTransactionRequest {

    @NotBlank(message = "Merchant ID is required")
    private String merchantId;

    @NotBlank(message = "Original transaction ID is required")
    private String originalTransactionId;

    @NotBlank(message = "Merchant order ID is required")
    private String merchantOrderId;

    private String transactionId; // New field for the refund transaction's unique ID

    private String merchantTransactionId;

    @NotNull(message = "Amount is required")
    @Min(value = 1, message = "Amount must be greater than zero")
    private Long amount;

    @NotBlank(message = "Message is required")
    private String message;

    @NotBlank(message = "Provider is required")
    private String provider;

    @NotBlank(message = "Service type is required")
    private String serviceType;
}
