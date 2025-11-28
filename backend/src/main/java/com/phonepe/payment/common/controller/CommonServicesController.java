
package com.phonepe.payment.common.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.phonepe.payment.common.dto.CancelTransactionRequest;
import com.phonepe.payment.common.dto.CheckTransactionStatusRequest;
import com.phonepe.payment.common.dto.RefundTransactionRequest;
import com.phonepe.payment.common.service.CommonService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@Slf4j
public class CommonServicesController {

    private final CommonService commonService;

    @Autowired
    public CommonServicesController(CommonService commonService) {
        this.commonService = commonService;
    }

    @PostMapping("/service/status")
    public ResponseEntity<?> getPaymentStatus(@Valid @RequestBody CheckTransactionStatusRequest request)
            throws JsonProcessingException {
        return commonService.checkPaymentStatus(request);
    }

    @PostMapping("/service/cancel")
    public ResponseEntity<?> cancelPayment(@Valid @RequestBody CancelTransactionRequest request)
            throws JsonProcessingException {
        return commonService.cancelTransaction(request);
    }

    @PostMapping("/service/refund")
    public ResponseEntity<?> refund(@Valid @RequestBody RefundTransactionRequest request)
            throws JsonProcessingException {
        return commonService.refund(request);
    }

}
