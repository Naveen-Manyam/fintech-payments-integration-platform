package com.phonepe.payment.statistics.service;

import com.phonepe.payment.statistics.dto.*;

import java.util.List;

public interface StatisticsService {
    HomepageStats getHomepageStats();
    List<ServiceDistribution> getServiceDistribution();
    List<ApiCallsTimeSeriesResponse> getApiCallsTimeSeries(ApiCallsTimeSeriesRequest request);
    List<TransactionStatusDistributionResponse> getTransactionStatusDistribution(TransactionStatusDistributionRequest request);
}
