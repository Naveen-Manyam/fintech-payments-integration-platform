package com.phonepe.payment.collect.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity class representing a PhonePe Collect Call request.
 *
 * <p>
 * This entity stores the request details for PhonePe collect call transactions,
 * including merchant information, transaction details, and instrument
 * configuration
 * for mobile-based payment collection.
 * </p>
 *
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 * @see CollectCallResponse
 */
@Entity
@Table(name = "collect_call_request")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CollectCallRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Merchant ID is required")
    @Column(nullable = false)
    private String merchantId;

    @NotBlank(message = "Provider is required")
    private String provider;

    @Column(nullable = false, unique = true)
    private String transactionId;

    @Column(nullable = false)
    private String merchantOrderId;

    @NotNull(message = "Amount is required")
    @Min(value = 1, message = "Amount must be greater than zero")
    @Column(nullable = false)
    private Integer amount;

    @NotBlank(message = "Instrument type is required")
    @Column(nullable = false)
    private String instrumentType;

    @NotBlank(message = "Instrument reference is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Instrument reference must be a valid 10-digit Indian mobile number")
    @Column(nullable = false)
    private String instrumentReference;

    private String message;

    @Email(message = "Email must be a valid email address")
    private String email;

    private Integer expiresIn;

    private String shortName;

    @NotBlank(message = "Store ID is required")
    private String storeId;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}