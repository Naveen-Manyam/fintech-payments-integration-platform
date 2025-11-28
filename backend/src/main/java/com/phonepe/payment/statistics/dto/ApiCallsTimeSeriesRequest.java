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
public class ApiCallsTimeSeriesRequest {
    @NotBlank(message = "Interval is required (e.g., 'hourly', 'daily')")
    private String interval; // e.g., "hourly", "daily"
    
    @NotBlank(message = "Duration is required (e.g., '24h', '7d', '30d')")
    private String duration; // e.g., "24h", "7d", "30d"

    private String serviceType; // Optional: e.g., "DQR", "COLLECT_CALL"
}
