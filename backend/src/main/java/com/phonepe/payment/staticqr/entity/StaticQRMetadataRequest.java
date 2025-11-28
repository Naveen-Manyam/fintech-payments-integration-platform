package com.phonepe.payment.staticqr.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "static_qr_metadata_request")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaticQRMetadataRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Merchant ID is required")
    private String merchantId;

    @NotBlank(message = "Provider is required")
    private String provider;

    @NotBlank(message = "PhonePe transaction ID is required")
    private String phonepeTransactionId;

    @NotBlank(message = "Schema version number is required")
    private String schemaVersionNumber;

    @ElementCollection
    @CollectionTable(name = "static_qr_metadata_request_metadata", joinColumns = @JoinColumn(name = "request_id"))
    @MapKeyColumn(name = "metadata_key")
    @Column(name = "metadata_value")
    private Map<String, String> metadata;

    private LocalDateTime createdAt;

}