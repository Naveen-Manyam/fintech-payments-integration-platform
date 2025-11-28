package com.phonepe.payment.collect.service;

import com.phonepe.payment.collect.entity.CollectCallRequest;
import org.springframework.http.ResponseEntity;

public interface CollectService {
    String convertToJson(Object obj) throws Exception;
    ResponseEntity<?> initiateCollectCall(CollectCallRequest request);
}
