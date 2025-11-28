
package com.phonepe.payment.common.controller;

import com.phonepe.payment.common.entity.CallbackRequest;
import com.phonepe.payment.common.service.GlobalCallbackService;
import com.phonepe.payment.util.FailureApiResponse;
import com.phonepe.payment.util.StructuredLogger;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@Slf4j
public class GlobalCallbackController {

    private final GlobalCallbackService globalCallbackService;

    @Autowired
    public GlobalCallbackController(GlobalCallbackService globalCallbackService) {
        this.globalCallbackService = globalCallbackService;
    }

    @PostMapping("/s2s-callback")
    public ResponseEntity<?> handleS2SCallback(
            @Valid @RequestBody CallbackRequest callbackRequest,
            @RequestHeader("X-VERIFY") String xVerify) {
        try {
            globalCallbackService.processCallback(callbackRequest, xVerify);

            return ResponseEntity.ok().body(FailureApiResponse.builder()
                    .success(true)
                    .code("200")
                    .message("Callback processed successfully")
                    .build());

        } finally {
            StructuredLogger.clearMDC();
        }
    }
}
