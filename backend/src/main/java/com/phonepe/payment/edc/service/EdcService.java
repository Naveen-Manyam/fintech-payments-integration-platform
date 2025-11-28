package com.phonepe.payment.edc.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.phonepe.payment.edc.entity.EdcCheckTransactionStatusRequest;
import com.phonepe.payment.edc.entity.EdcInitializeTransactionRequest;
import org.springframework.http.ResponseEntity;

public interface EdcService {
    ResponseEntity<?> initTransaction(EdcInitializeTransactionRequest edcInitializeTransactionRequest) throws JsonProcessingException;
    ResponseEntity<?> checkPaymentStatus(EdcCheckTransactionStatusRequest request) throws JsonProcessingException;
}
