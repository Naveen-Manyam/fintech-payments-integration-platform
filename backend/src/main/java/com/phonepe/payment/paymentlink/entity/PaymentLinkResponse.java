package com.phonepe.payment.paymentlink.entity;

import jakarta.persistence.*;
import lombok.*;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
@Table(name="payment_link_response")
public class PaymentLinkResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean success;

    private String code;

    private String message;

    private PaymentResponseData data;


    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentResponseData {

        private String transactionId;

        private Integer amount;

        private String merchantId;

        private String merchantOrderId;

        private String upiIntent;

        private String payLink;

        private String mobileNumber;
    }
}


