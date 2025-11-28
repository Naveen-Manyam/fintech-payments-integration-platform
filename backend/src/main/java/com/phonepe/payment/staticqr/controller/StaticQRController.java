package com.phonepe.payment.staticqr.controller;

import com.phonepe.payment.staticqr.entity.*;
import com.phonepe.payment.staticqr.service.StaticQRService;
import com.phonepe.payment.util.StructuredLogger;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Static QR code payment transaction operations.
 *
 * <p>
 * This controller provides RESTful endpoints for managing Static QR code
 * transactions
 * through PhonePe APIs. Static QR codes are permanent QR codes that can be used
 * for
 * multiple transactions without regeneration.
 * </p>
 *
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 * @see StaticQRService
 */
@RestController
@RequestMapping("/api/v1/static-qr")
@Slf4j
public class StaticQRController {

    private final StaticQRService staticQRService;

    @Autowired
    public StaticQRController(StaticQRService staticQRService) {
        this.staticQRService = staticQRService;
    }

    @PostMapping("/transaction/list")
    public ResponseEntity<?> initTransaction(
            @Valid @RequestBody StaticQRTransactionListRequest staticQRTransactionListRequest) {
        try {
            return staticQRService.getTransactionList(staticQRTransactionListRequest);
        } finally {
            StructuredLogger.clearMDC();
        }
    }

    @PostMapping("/transaction/metadata")
    public ResponseEntity<?> getTransactionMetadata(
            @Valid @RequestBody StaticQRMetadataRequest staticQRMetadataRequest) {
        try {
            return staticQRService.getTransactionMetadata(staticQRMetadataRequest);
        } finally {
            StructuredLogger.clearMDC();
        }
    }

}
