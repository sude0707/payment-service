package com.venhancer.payment_service.controller;

import com.venhancer.payment_service.dto.PaymentRequest;
import com.venhancer.payment_service.entity.AppUser;
import com.venhancer.payment_service.service.PaymentService;
import com.venhancer.payment_service.service.TokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sipay")
@RequiredArgsConstructor
public class SipayController {

    private final TokenService tokenService;
    private final PaymentService paymentService;

    // (opsiyonel) Token test uçları varsa kalsın:
    @GetMapping("/token")
    public ResponseEntity<String> getToken() {
        return ResponseEntity.ok(tokenService.getToken());
    }

    @GetMapping("/cached")
    public ResponseEntity<String> getCachedToken() {
        return ResponseEntity.ok(tokenService.getCachedToken());
    }

    // 🔹 Net path: /api/sipay/3d/charge?invoiceId=INV-001
    @PostMapping("/3d/charge")
    public ResponseEntity<?> payWithInvoice(
            @AuthenticationPrincipal AppUser me,
            @RequestParam(required = false) String invoiceId,  // <-- opsiyonel
            @RequestBody PaymentRequest request
    ) {
        if (me == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing/invalid token");
        }
        try {
            return ResponseEntity.ok(paymentService.makePayment(me, invoiceId, request));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Sipay 3D charge failed: " + e.getMessage());
        }
    }

}

