package com.phonepe.payment.paymentlink.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "payment_link_request")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentLinkRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Merchant ID is required")
    private String merchantId;

    @Column(unique = true)
    private String transactionId;

    private String merchantOrderId;

    @NotNull(message = "Amount is required")
    @Min(value = 1, message = "Amount must be greater than zero")
    private Integer amount;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Mobile number must be a valid 10-digit Indian mobile number")
    private String mobileNumber;

    @NotBlank(message = "Message is required")
    private String message;

    private Integer expiresIn;

    @NotBlank(message = "Store ID is required")
    private String storeId;

    @NotBlank(message = "Provider is required")
    private String provider;

    private String shortName;

    private String subMerchantId;

    private LocalDateTime createdAt;

}
