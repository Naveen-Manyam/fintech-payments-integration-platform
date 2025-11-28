package com.phonepe.payment.dqr.service;

import com.phonepe.payment.dqr.entity.DqrInitializeTransactionRequest;
import org.springframework.http.ResponseEntity;

public interface DqrService {
    ResponseEntity<?> initTransaction(DqrInitializeTransactionRequest dqrInitializeTransactionRequest);
    byte[] generateQrImage(String qrString);
}
