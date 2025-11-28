
package com.phonepe.payment.dqr.controller;

import com.phonepe.payment.dqr.entity.DqrInitializeTransactionRequest;
import com.phonepe.payment.dqr.entity.DqrInitializeTransactionResponse;
import com.phonepe.payment.dqr.service.DqrService;
import com.phonepe.payment.util.StructuredLogger;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 * @see DqrService
 * @see DqrInitializeTransactionRequest
 * @see DqrInitializeTransactionResponse
 * @see StructuredLogger
 */
@RestController
@RequestMapping("/api/v1/dqr")
@Slf4j
public class DqrController {

    private final DqrService dqrService;

    @Autowired
    public DqrController(DqrService dqrService) {
        this.dqrService = dqrService;
    }

    /**
     * Initializes a Dynamic QR (DQR) transaction.
     * 
     * @throws IllegalArgumentException when request validation fails
     * @see DqrInitializeTransactionRequest
     * @see DqrService#initTransaction(DqrInitializeTransactionRequest)
     */
    @PostMapping(value = "/init", produces = { MediaType.IMAGE_PNG_VALUE })
    public ResponseEntity<?> initTransaction(
            @Valid @RequestBody DqrInitializeTransactionRequest dqrInitializeTransactionRequest) {
        try {
            return dqrService.initTransaction(dqrInitializeTransactionRequest);
        } finally {
            StructuredLogger.clearMDC();
        }
    }
}
