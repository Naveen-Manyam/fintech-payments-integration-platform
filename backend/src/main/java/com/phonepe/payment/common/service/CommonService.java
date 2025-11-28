package com.phonepe.payment.common.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.phonepe.payment.common.dto.CancelTransactionRequest;
import com.phonepe.payment.common.dto.CancelTransactionResponse;
import com.phonepe.payment.common.dto.CheckTransactionStatusRequest;
import com.phonepe.payment.common.dto.CheckTransactionStatusResponse;
import com.phonepe.payment.common.dto.RefundTransactionRequest;
import com.phonepe.payment.common.dto.RefundTransactionResponse;
import com.phonepe.payment.common.entity.CallbackRequest;
import com.phonepe.payment.common.entity.PaymentServiceConfig;
import org.springframework.http.ResponseEntity;

public interface CommonService {
    void init();

    PaymentServiceConfig getServiceConfig(String serviceName);

    ResponseEntity<CancelTransactionResponse> cancelTransaction(CancelTransactionRequest request);

    ResponseEntity<RefundTransactionResponse> refund(RefundTransactionRequest request);

    ResponseEntity<CheckTransactionStatusResponse> checkPaymentStatus(CheckTransactionStatusRequest request)
            throws JsonProcessingException;

    void processCallback(CallbackRequest callBackRequest, String xVerifyHeader);
}
