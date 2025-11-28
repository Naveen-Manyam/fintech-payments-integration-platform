package com.phonepe.payment.staticqr.service;

import com.phonepe.payment.staticqr.entity.StaticQRMetadataRequest;
import com.phonepe.payment.staticqr.entity.StaticQRTransactionListRequest;
import org.springframework.http.ResponseEntity;

public interface StaticQRService {
    String convertToJson(Object obj) throws Exception;
    ResponseEntity<?> getTransactionList(StaticQRTransactionListRequest staticQRTransactionListRequest);
    ResponseEntity<?> getTransactionMetadata(StaticQRMetadataRequest request);
}
