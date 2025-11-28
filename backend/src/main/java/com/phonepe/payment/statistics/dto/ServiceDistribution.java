package com.phonepe.payment.statistics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceDistribution {
    private String serviceType;
    private Long transactionCount;
}
