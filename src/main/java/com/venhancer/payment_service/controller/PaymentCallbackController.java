package com.venhancer.payment_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
public class PaymentCallbackController {

    @PostMapping("/success")
    public ResponseEntity<?> handleSuccess(
            @RequestParam("sipay_status") int status,
            @RequestParam("order_no") String orderId,
            @RequestParam("invoice_id") String invoiceId
    ) {
        if (status == 1) {
            System.out.printf("✅ SUCCESS payment: orderId=%s, invoiceId=%s%n", orderId, invoiceId);
        }
        return ResponseEntity.ok("Payment success callback handled");
    }

    @PostMapping("/reject")
    public ResponseEntity<?> handleReject(
            @RequestParam("sipay_status") int status,
            @RequestParam("order_no") String orderId,
            @RequestParam("invoice_id") String invoiceId
    ) {
        System.out.printf("❌ REJECT payment: orderId=%s, invoiceId=%s%n", orderId, invoiceId);

        return ResponseEntity.ok("Payment reject callback handled");
    }
}
