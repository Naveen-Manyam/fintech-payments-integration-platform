package com.phonepe.payment.statistics.controller;

import com.phonepe.payment.statistics.dto.*;
import com.phonepe.payment.statistics.service.StatisticsService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/statistics")
@Slf4j
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/service-distribution")
    public ResponseEntity<List<ServiceDistribution>> getServiceDistribution() {
        log.info("Received request for service distribution");
        List<ServiceDistribution> response = statisticsService.getServiceDistribution();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/homepage-summary")
    public ResponseEntity<HomepageStats> getHomepageStats() {
        log.info("Received request for homepage stats");
        HomepageStats response = statisticsService.getHomepageStats();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api-calls-time-series")
    public ResponseEntity<List<ApiCallsTimeSeriesResponse>> getApiCallsTimeSeries(@Valid ApiCallsTimeSeriesRequest request) {
        log.info("Received request for API Calls Time Series: {}", request);
        List<ApiCallsTimeSeriesResponse> response = statisticsService.getApiCallsTimeSeries(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/transaction-status-distribution")
    public ResponseEntity<List<TransactionStatusDistributionResponse>> getTransactionStatusDistribution(@Valid TransactionStatusDistributionRequest request) {
        log.info("Received request for Transaction Status Distribution: {}", request);
        List<TransactionStatusDistributionResponse> response = statisticsService.getTransactionStatusDistribution(request);
        return ResponseEntity.ok(response);
    }
}
