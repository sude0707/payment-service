package com.venhancer.payment_service.repository;

import com.venhancer.payment_service.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    Optional<Transaction> findByInvoiceId(String invoiceId);
    boolean existsByInvoiceId(String invoiceId);
    List<Transaction> findAllByUser_Id(Long userId);
    Optional<Transaction> findFirstByInvoiceIdOrderByCreatedAtDesc(String invoiceId);


}
