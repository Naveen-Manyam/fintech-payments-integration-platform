package com.phonepe.payment.paymentlink.service;

import com.phonepe.payment.paymentlink.entity.PaymentLinkRequest;
import org.springframework.http.ResponseEntity;

public interface PaymentLinkService {
    String convertToJson(Object obj) throws Exception;
    ResponseEntity<?> initTransaction(PaymentLinkRequest paymentLinkRequest);
}
