package com.venhancer.payment_service.repository;

import com.venhancer.payment_service.entity.Transaction;
import com.venhancer.payment_service.entity.TxStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    Optional<Transaction> findByInvoiceId(String invoiceId);

    boolean existsByInvoiceId(String invoiceId);

    List<Transaction> findAllByUser_Id(Long userId);

    Optional<Transaction> findFirstByInvoiceIdOrderByCreatedAtDesc(String invoiceId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
           update Transaction t set
               t.status                    = COALESCE(:status, t.status),
               t.statusCode                = COALESCE(:statusCode, t.statusCode),
               t.statusDetail              = COALESCE(:statusDetail, t.statusDetail),
               t.mdStatus                  = COALESCE(:mdStatus, t.mdStatus),
               t.threeDSecure              = COALESCE(:threeDSecure, t.threeDSecure),
               t.orderId                   = COALESCE(:orderId, t.orderId),
               t.sipayTransactionId        = COALESCE(:sipayTxId, t.sipayTransactionId),
               t.responsePayload           = COALESCE(:responsePayload, t.responsePayload),
               t.providerStatusDescription = COALESCE(:providerDesc, t.providerStatusDescription)
           where t.invoiceId = :invoiceId
           """)
    int applyGatewayResult(String invoiceId,
                           TxStatus status,
                           String statusCode,
                           String statusDetail,
                           Integer mdStatus,
                           Boolean threeDSecure,
                           String orderId,
                           String sipayTxId,
                           Map<String, Object> responsePayload,
                           String providerDesc);
}
