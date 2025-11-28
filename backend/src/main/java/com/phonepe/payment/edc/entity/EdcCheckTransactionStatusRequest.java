package com.phonepe.payment.edc.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "edc_transactions_status_request")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EdcCheckTransactionStatusRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Transaction ID is required")
    private String transactionId;

    @NotBlank(message = "Merchant ID is required")
    private String merchantId;

    @NotBlank(message = "Provider is required")
    private String provider;

    private LocalDateTime checkedStatusAt;
}
