package com.phonepe.payment.statistics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionStatusDistributionResponse {
    private String name; // e.g., "Success", "Failed", "Pending"
    private Long value;
}
