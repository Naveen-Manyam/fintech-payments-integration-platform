package com.phonepe.payment.common.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "phonepe_callback_response")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CallbackResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Boolean success;

    private String code;

    private String message;

    private String transactionId;

    private String merchantId;

    private String providerReferenceId;

    private Integer amount;

    private String paymentState;

    private String payResponseCode;

    private String mobileNumber;

    private String phoneNumber;

    private String customerName;

    @ElementCollection
    @CollectionTable(name = "phonepe_callback_transaction_context", joinColumns = @JoinColumn(name = "response_id"))
    @MapKeyColumn(name = "context_key")
    @Column(name = "context_value")
    private Map<String, String> transactionContext;

    @ElementCollection
    @CollectionTable(name = "phonepe_callback_payment_modes", joinColumns = @JoinColumn(name = "response_id"))
    @MapKeyColumn(name = "mode_type")
    @Column(name = "mode_details", columnDefinition = "TEXT")
    private Map<String, String> paymentModes;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(columnDefinition = "TEXT")
    private String rawJsonData;
}
