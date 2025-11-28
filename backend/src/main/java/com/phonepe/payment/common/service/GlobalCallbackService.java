package com.phonepe.payment.common.service;

import com.phonepe.payment.common.entity.CallbackRequest;

public interface GlobalCallbackService {
    boolean validateXVerify(CallbackRequest callBackRequest, String xVerifyHeader);
    void processCallback(CallbackRequest callBackRequest, String xVerifyHeader);
}
