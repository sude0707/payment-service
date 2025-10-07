package com.venhancer.payment_service.controller;

import com.venhancer.payment_service.dto.InvoiceCreateRequest;
import com.venhancer.payment_service.entity.*;
import com.venhancer.payment_service.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {
    private final InvoiceRepository invoiceRepo;

    @PostMapping
    public ResponseEntity<?> create(@AuthenticationPrincipal AppUser me,
                                    @RequestBody InvoiceCreateRequest req) {
        var inv = new Invoice();
        inv.setUser(me);
        inv.setAmount(req.amount());
        inv.setCurrency(req.currency());
        inv.setStatus(InvoiceStatus.PENDING);
        invoiceRepo.save(inv);
        return ResponseEntity.ok(Map.of("invoiceId", inv.getId()));
    }

    @GetMapping
    public ResponseEntity<?> myInvoices(@AuthenticationPrincipal AppUser me) {
        return ResponseEntity.ok(invoiceRepo.findByUserIdOrderByCreatedAtDesc(me.getId()));
    }
}
