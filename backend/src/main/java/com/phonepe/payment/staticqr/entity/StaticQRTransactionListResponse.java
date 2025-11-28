package com.phonepe.payment.staticqr.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "static_qr_transaction_list_response")
public class StaticQRTransactionListResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean success;

    private String code;

    private String message;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "transaction_history_id", referencedColumnName = "id")
    private TransactionHistoryData data;

    // ------------------ CHILD ENTITIES ------------------

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Entity
    @Table(name = "transaction_history_data")
    public static class TransactionHistoryData {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private Integer resultCount;

        private Long startTimestamp;

        private Long endTimestamp;

        @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
        @JoinColumn(name = "transaction_history_id") // foreign key in transaction table
        private List<Transaction> transactions;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Entity
    @Table(name = "transactions")
    public static class Transaction {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String transactionId;

        private String providerReferenceId;

        private Long amount;

        private String paymentState;

        private String transactionDate;

        private String payResponseCode;

        @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
        @JoinColumn(name = "transaction_id") // foreign key in payment_modes table
        private List<PaymentMode> paymentModes;

        @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
        @JoinColumn(name = "transaction_context_id")
        private TransactionContext transactionContext;

        private String mobileNumber;

        private String phoneNumber;

        private String name;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Entity
    @Table(name = "payment_modes")
    public static class PaymentMode {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String type;

        private Long amount;

        private String utr;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Entity
    @Table(name = "transaction_context")
    public static class TransactionContext {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String qrCodeId;

        private String posDeviceId;

        private String storeId;

        private String terminalId;
    }
}
