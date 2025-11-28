
package com.phonepe.payment.paymentlink.controller;

import com.phonepe.payment.paymentlink.entity.PaymentLinkRequest;
import com.phonepe.payment.paymentlink.service.PaymentLinkService;
import com.phonepe.payment.util.StructuredLogger;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Payment Link transaction operations.
 *
 * <p>
 * This controller provides RESTful endpoints for managing Payment Link
 * transactions
 * through PhonePe APIs. Payment Links allow customers to complete payments
 * through
 * a web-based interface accessible via URL links.
 * </p>
 *
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 * @see PaymentLinkService
 */
@RestController
@RequestMapping("/api/v1/paymentLink")
@Slf4j
public class PaymentLinkController {

    private final PaymentLinkService paymentLinkService;

    @Autowired
    public PaymentLinkController(PaymentLinkService paymentLinkService) {
        this.paymentLinkService = paymentLinkService;
    }

    @PostMapping("/getPaymentLink")
    public ResponseEntity<?> initTransaction(@Valid @RequestBody PaymentLinkRequest paymentLinkRequest) {
        try {
            return paymentLinkService.initTransaction(paymentLinkRequest);
        } finally {
            StructuredLogger.clearMDC();
        }
    }
}
