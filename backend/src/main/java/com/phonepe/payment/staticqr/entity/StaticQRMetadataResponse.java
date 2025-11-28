package com.phonepe.payment.staticqr.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Map;

@Entity
@Table(name = "static_qr_metadata_response")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaticQRMetadataResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean success;

    private String code;

    private String message;

    @Embedded
    private MetadataResponseData data;

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MetadataResponseData {

        private String merchantId;

        private String phonepeTransactionId;

        private String schemaVersionNumber;

        @ElementCollection
        @CollectionTable(name = "static_qr_metadata", joinColumns = @JoinColumn(name = "response_id"))
        @MapKeyColumn(name = "metadata_key")
        @Column(name = "metadata_value")
        private Map<String, String> metadata;

        private Integer resultCount;
    }
}
