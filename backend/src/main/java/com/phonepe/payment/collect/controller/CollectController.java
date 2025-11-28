
package com.phonepe.payment.collect.controller;

import com.phonepe.payment.collect.entity.CollectCallRequest;
import com.phonepe.payment.collect.service.CollectService;
import com.phonepe.payment.util.StructuredLogger;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for PhonePe Collect Call payment operations.
 * 
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 * @see CollectService
 */
@RestController
@RequestMapping("/api/v1/collect")
@Slf4j
public class CollectController {

    private final CollectService collectService;

    @Autowired
    public CollectController(CollectService collectService) {
        this.collectService = collectService;
    }

    @PostMapping("/collect-call")
    public ResponseEntity<?> initiateCollectCall(@Valid @RequestBody CollectCallRequest collectCallRequest) {

        try {
            return collectService.initiateCollectCall(collectCallRequest);
        } finally {
            StructuredLogger.clearMDC();
        }
    }
}