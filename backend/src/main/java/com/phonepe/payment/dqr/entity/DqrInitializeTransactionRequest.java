package com.phonepe.payment.dqr.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "dqr_initialize_transaction_request")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DqrInitializeTransactionRequest {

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
    private Long amount;

    private Integer expiresIn;

    @NotBlank(message = "Store ID is required")
    private String storeId;

    @NotBlank(message = "Provider is required")
    private String provider;

    private LocalDateTime createdAt;
}
