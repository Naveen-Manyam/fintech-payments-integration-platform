package com.phonepe.payment.edc.entity;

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
import java.util.List;

@Entity
@Table(name = "edc_initialize_transaction_request")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EdcInitializeTransactionRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Merchant ID is required")
    private String merchantId;

    @NotBlank(message = "Store ID is required")
    private String storeId;

    @NotBlank(message = "Order ID is required")
    private String orderId;

    @Column(unique = true)
    private String transactionId;

    private String merchantOrderId;

    @NotBlank(message = "Terminal ID is required")
    private String terminalId;

    private String integrationMappingType;

    private List<String> paymentModes;

    @NotNull(message = "Amount is required")
    @Min(value = 1, message = "Amount must be greater than zero")
    private Long amount;

    @NotBlank(message = "Provider is required")
    private String provider;

    private Integer timeAllowedForHandoverToTerminalSeconds;

    private LocalDateTime createdAt;

}
