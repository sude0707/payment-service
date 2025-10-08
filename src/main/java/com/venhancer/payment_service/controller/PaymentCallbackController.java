package com.venhancer.payment_service.controller;

import com.venhancer.payment_service.entity.Transaction;
import com.venhancer.payment_service.entity.TxStatus;
import com.venhancer.payment_service.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentCallbackController {

    private final TransactionRepository transactionRepository;

    @GetMapping(value = "/success", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> success(@RequestParam Map<String,String> qp) {
        return handle(qp, null, true);
    }

    @PostMapping(value = "/success", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> successPost(@RequestParam Map<String,String> qp,
                                              @RequestBody(required = false) MultiValueMap<String,String> form) {
        return handle(qp, form, true);
    }

    @GetMapping(value = "/reject", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> reject(@RequestParam Map<String,String> qp) {
        return handle(qp, null, false);
    }

    private ResponseEntity<String> handle(Map<String,String> qp,
                                          MultiValueMap<String,String> form,
                                          boolean successPath) {

        String invoiceId    = first(qp, form, "invoice_id", "invoiceId");
        String sipayStatus  = first(qp, form, "sipay_status", "status");
        String orderNo      = first(qp, form, "order_no", "orderId", "sipay_tx_id");
        String errCode      = first(qp, form, "error_code", "err_code");
        String errMessage   = first(qp, form, "error_message", "err_msg", "status_description");

        if (invoiceId == null || invoiceId.isBlank()) {
            return html(400, "<h2>Bad Request</h2><p>invoice_id missing</p>");
        }
        if (successPath && sipayStatus == null) {
            return html(400, "<h2>Bad Request</h2><p>sipay_status missing</p>");
        }

        var opt = transactionRepository.findFirstByInvoiceIdOrderByCreatedAtDesc(invoiceId);
        if (opt.isEmpty()) {
            return html(404, "<h2>Not Found</h2><p>No transaction for invoice_id="+invoiceId+"</p>");
        }

        Transaction tx = opt.get();

        boolean ok = successPath && ("1".equals(sipayStatus) || "SUCCESS".equalsIgnoreCase(sipayStatus));

        if (tx.getStatus() == TxStatus.SUCCESS && ok) {
            return html(200, "<h2>Payment Success (idempotent)</h2><p>invoice_id="+invoiceId+"</p>");
        }
        tx.setSipayTransactionId(orderNo);
        tx.setStatusCode(sipayStatus);
        tx.setProviderStatusDescription(ok ? "Payment Successfully Completed" : "Payment Failed");

        String raw = "query=" + (qp==null? "{}" : qp.toString());
        if (form != null && !form.isEmpty()) {
            raw += " | form=" + form.toSingleValueMap().toString();
        }
        tx.setRawPayload(raw);

        tx.setErrorCode(ok ? null : errCode);
        tx.setErrorMessage(ok ? null : errMessage);

        TxStatus old = tx.getStatus();
        if (ok) {
            tx.setStatus(TxStatus.SUCCESS);
        } else {
            tx.setStatus(TxStatus.FAILED);
        }

        boolean savedWithStatus = true;
        try {
            transactionRepository.save(tx);
        } catch (DataIntegrityViolationException ex) {
            savedWithStatus = false;
            tx.setStatus(old); // örn. PENDING kalır
            try {
                transactionRepository.save(tx);
            } catch (Exception ignored) {
            }
        } catch (Exception ex) {
        }

        String note = savedWithStatus ? "" :
                "<p style='color:#777'>Not: DB status alanı kısıtından dolayı sadece ek bilgiler güncellendi.</p>";

        return ok
                ? html(200, "<h2>Payment Success</h2><p>invoice_id="+invoiceId+"</p>"+note)
                : html(200, "<h2>Payment Failed</h2><p>invoice_id="+invoiceId+"</p>"+note);
    }

    private static String first(Map<String,String> qp, MultiValueMap<String,String> form, String... keys) {
        for (String k : keys) {
            if (qp != null && qp.containsKey(k) && notBlank(qp.get(k))) return qp.get(k);
            if (form != null && form.containsKey(k) && notBlank(form.getFirst(k))) return form.getFirst(k);
        }
        return null;
    }
    private static boolean notBlank(String s){ return s!=null && !s.isBlank(); }

    private ResponseEntity<String> html(int status, String body) {
        return ResponseEntity.status(status)
                .contentType(MediaType.TEXT_HTML)
                .body("""
                    <!doctype html><html><head><meta charset="utf-8"><title>Payment</title>
                    <style>body{font-family:system-ui,Segoe UI,Arial,sans-serif;margin:24px}</style>
                    </head><body>%s</body></html>
                """.formatted(body));
    }
}
