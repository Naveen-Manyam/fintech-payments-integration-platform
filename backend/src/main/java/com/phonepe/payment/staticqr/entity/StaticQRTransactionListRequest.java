package com.phonepe.payment.staticqr.entity;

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

@Data
@Entity
@Table(name="static_qr_transaction_list_request")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaticQRTransactionListRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Provider is required")
    private String provider;

    @NotNull(message = "Size is required")
    @Min(value = 1, message = "Size must be greater than zero")
    private Integer size;

    @NotBlank(message = "Merchant ID is required")
    private String merchantId;

    @NotBlank(message = "Store ID is required")
    private String storeId;

    private Long amount;

    private LocalDateTime createdAt;

    private Long startTimestamp;

}

