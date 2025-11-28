
package com.phonepe.payment.common.dto;

import com.phonepe.payment.common.constants.ServiceType;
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
public class CheckTransactionStatusRequest {

    @NotBlank(message = "Transaction ID is required")
    private String transactionId;

    @NotBlank(message = "Merchant ID is required")
    private String merchantId;

    @NotBlank(message = "Provider is required")
    private String provider;

    @NotNull(message = "Service type is required")
    private ServiceType serviceType;
}
