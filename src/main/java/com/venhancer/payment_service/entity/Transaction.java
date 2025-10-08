package com.venhancer.payment_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(
        name = "transactions",
        indexes = {
                @Index(name = "ix_transactions_invoice", columnList = "invoice_id"),
                @Index(name = "ix_transactions_status", columnList = "status"),
                @Index(name = "ix_transactions_user", columnList = "user_id")
        }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Transaction {

    @Id
    @UuidGenerator
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "invoice_id", length = 100, nullable = false)
    private String invoiceId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_transactions_user"))
    private AppUser user;

    @Column(name = "order_id", length = 100)
    private String orderId;

    @Column(name = "sipay_tx_id", length = 120)
    private String sipayTransactionId;

    @Column(name = "total", precision = 19, scale = 2)
    private BigDecimal total;

    @Column(name = "currency_code", length = 8)
    private String currencyCode;

    @Column(name = "installments_number")
    private Integer installmentsNumber;

    @Column(name = "status_code", length = 50)
    private String statusCode;

    @Column(name = "status_detail", length = 255)
    private String statusDetail;

    @Column(name = "md_status")
    private Integer mdStatus;

    @Column(name = "three_d_secure")
    private Boolean threeDSecure;

    @Column(name = "error_code", length = 50)
    private String errorCode;

    @Column(name = "error_message", length = 255)
    private String errorMessage;

    @Column(name = "card_brand", length = 30)
    private String cardBrand;

    @Column(name = "card_type", length = 20)
    private String cardType;

    @Column(name = "bin", length = 10)
    private String bin;

    @Column(name = "last4", length = 4)
    private String last4;

    @Column(name = "card_holder_name", length = 64)
    private String cardHolderName;

    @Column(name = "card_exp_month", length = 2)
    private String cardExpMonth;

    @Column(name = "card_exp_year", length = 4)
    private String cardExpYear;
    // ------------------------------------

    @Column(name = "customer_ip", length = 64)
    private String customerIp;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "request_payload", columnDefinition = "jsonb")
    private Map<String, Object> requestPayload;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "response_payload", columnDefinition = "jsonb")
    private Map<String, Object> responsePayload;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Column(name = "provider_status_description", length = 256)
    private String providerStatusDescription;

    @Lob
    @Column(name = "raw_payload", columnDefinition = "TEXT")
    private String rawPayload;


    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "varchar(50)")
    private TxStatus status;


    @PrePersist
    void prePersist() {
        if (status == null) {
            status = TxStatus.PENDING; // default
        }
    }

    public void markSuccess(String orderId, String sipayTxId, String providerDesc) {
        this.status = TxStatus.SUCCESS;
        this.orderId = orderId;
        this.sipayTransactionId = sipayTxId;
        this.providerStatusDescription = providerDesc;
        this.errorCode = null;
        this.errorMessage = null;
    }

    public void markFailed(String errorCode, String errorMessage, String providerDesc) {
        this.status = TxStatus.FAILED;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.providerStatusDescription = providerDesc;
    }
}
