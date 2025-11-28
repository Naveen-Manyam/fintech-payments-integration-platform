package com.phonepe.payment.statistics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HomepageStats {
    private Long monthlyTransactionCount;
    private Long monthlyVolume;
    private Long activeMerchants;
}
