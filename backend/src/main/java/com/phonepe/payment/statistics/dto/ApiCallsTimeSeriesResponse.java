package com.phonepe.payment.statistics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiCallsTimeSeriesResponse {
    private String time; // e.g., "00:00", "04:00"
    private Long calls;
}
