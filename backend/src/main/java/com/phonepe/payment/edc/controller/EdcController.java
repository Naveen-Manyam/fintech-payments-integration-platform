package com.phonepe.payment.edc.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.phonepe.payment.edc.entity.EdcCheckTransactionStatusRequest;
import com.phonepe.payment.edc.entity.EdcInitializeTransactionRequest;
import com.phonepe.payment.edc.service.EdcService;
import com.phonepe.payment.util.StructuredLogger;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

/**
 * REST Controller for Electronic Data Capture (EDC) payment transaction
 * operations.
 *
 * <p>
 * This controller provides RESTful endpoints for managing EDC-based payment
 * transactions
 * through PhonePe APIs. It serves as the HTTP interface layer between client
 * applications
 * and the underlying EDC service layer for point-of-sale terminal integrations.
 * </p>
 *
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 * @see EdcService
 */
@RestController
@RequestMapping("/api/v1/edc")
@Slf4j
public class EdcController {

    private final EdcService edcService;

    @Autowired
    public EdcController(EdcService edcService) {
        this.edcService = edcService;
    }

    @PostMapping("/init")
    public ResponseEntity<?> initTransaction(
            @Valid @RequestBody EdcInitializeTransactionRequest edcInitializeTransactionRequest) throws JsonProcessingException {
        try {
            return edcService.initTransaction(edcInitializeTransactionRequest);
        } finally {
            StructuredLogger.clearMDC();
        }
    }

    @PostMapping("/status")
    public ResponseEntity<?> getPaymentStatus(
            @Valid @RequestBody EdcCheckTransactionStatusRequest edcCheckTransactionStatusRequest) throws Exception {
        try {
            return edcService.checkPaymentStatus(edcCheckTransactionStatusRequest);
        } finally {
            StructuredLogger.clearMDC();
        }
    }
}
