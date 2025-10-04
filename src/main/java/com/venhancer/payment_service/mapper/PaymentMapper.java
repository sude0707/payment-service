package com.venhancer.payment_service.mapper;

import com.venhancer.payment_service.dto.PaymentSuccess;
import com.venhancer.payment_service.dto.PaymentReject;
import com.venhancer.payment_service.entity.Transaction;
import com.venhancer.payment_service.entity.TxStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class PaymentMapper {

    public Transaction toTransaction(PaymentSuccess success) {
        return Transaction.builder()
                .invoiceId(success.invoice_id())
                .orderId(success.order_id())
                .status(TxStatus.CAPTURED) // veya TxStatus.AUTHORIZED, durumuna göre
                .statusCode(success.status_code())
                .statusDetail(success.status_description())
                .mdStatus(parseMdStatus(success.md_status()))
                .threeDSecure(true)
                .errorMessage(success.error())
                .total(parseAmount(success.amount()))
                .installmentsNumber(parseInstallment(success.installment()))
                .responsePayload(Map.of(
                        "hash_key", success.hash_key(),
                        "raw_response", success
                ))
                .build();
    }

    public Transaction toTransaction(PaymentReject reject) {
        return Transaction.builder()
                .invoiceId(reject.invoice_id())
                .orderId(reject.order_id())
                .status(TxStatus.FAILED)
                .statusCode(reject.status_code())
                .statusDetail(reject.status_description())
                .threeDSecure(false)
                .errorMessage(reject.error())
                .total(parseAmount(reject.amount()))
                .installmentsNumber(parseInstallment(reject.installment()))
                .responsePayload(Map.of(
                        "hash_key", reject.hash_key(),
                        "raw_response", reject
                ))
                .build();
    }

    private Integer parseMdStatus(String mdStatus) {
        try {
            return mdStatus != null ? Integer.parseInt(mdStatus) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal parseAmount(String amount) {
        try {
            return amount != null ? new BigDecimal(amount) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseInstallment(String installment) {
        try {
            return installment != null ? Integer.parseInt(installment) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
