package com.phonepe.payment.statistics.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionStatusDistributionRequest {
    @NotBlank(message = "Duration is required (e.g., '24h', '7d', 'all')")
    private String duration; // e.g., "24h", "7d", "all"

    private String serviceType; // Optional: e.g., "DQR", "COLLECT_CALL"
}
