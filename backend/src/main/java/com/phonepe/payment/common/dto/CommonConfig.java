package com.phonepe.payment.common.dto;

import lombok.Data;

@Data
public class CommonConfig {
    private String endpoint;
    private Integer expiresIn;
    private String refundEndPoint;
    private String cancelEndPoint;
    private String cancelEndPointPath;
    private String checkPaymentStatusEndPoint;
    private String checkPaymentStatusEndPointPath;
    private String metadataEndpoint;
    private String merchantType;
}
