package com.venhancer.payment_service.controller;

import com.venhancer.payment_service.dto.PaymentReject;
import com.venhancer.payment_service.dto.PaymentSuccess;
import com.venhancer.payment_service.mapper.PaymentMapper;
import com.venhancer.payment_service.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentCallbackController {

    private final TransactionRepository transactionRepository;
    private final PaymentMapper paymentMapper;

    @GetMapping("/success")
    public ResponseEntity<?> handleSuccess(@ModelAttribute PaymentSuccess paymentSuccess) {
        System.out.println(paymentSuccess);
        transactionRepository.save(paymentMapper.toTransaction(paymentSuccess));
        return ResponseEntity.ok("Payment success callback handled");
    }

    @GetMapping("/reject")
    public ResponseEntity<?> handleReject(@ModelAttribute PaymentReject paymentReject) {
        System.out.println(paymentReject);
        transactionRepository.save(paymentMapper.toTransaction(paymentReject));
        return ResponseEntity.ok("Payment reject callback handled");
    }
}