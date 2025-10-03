package com.venhancer.payment_service.controller;

import com.venhancer.payment_service.dto.PaymentReject;
import com.venhancer.payment_service.dto.PaymentSuccess;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
public class PaymentCallbackController {

    @GetMapping("/success")
    public ResponseEntity<?> handleSuccess(@ModelAttribute PaymentSuccess paymentSuccess) {
        System.out.println(paymentSuccess);
        return ResponseEntity.ok("Payment success callback handled");
    }

    @GetMapping("/reject")
    public ResponseEntity<?> handleReject(@ModelAttribute PaymentReject paymentReject) {
        System.out.println(paymentReject);
        return ResponseEntity.ok("Payment reject callback handled");
    }
}
