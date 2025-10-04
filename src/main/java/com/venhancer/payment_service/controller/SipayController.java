package com.venhancer.payment_service.controller;

import com.venhancer.payment_service.dto.*;
import com.venhancer.payment_service.service.AuthService;
import com.venhancer.payment_service.service.PaymentService;
import com.venhancer.payment_service.service.TokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sipay")
@RequiredArgsConstructor
public class SipayController {

    private final TokenService tokenService;
    private final PaymentService paymentService;


    @GetMapping("/token")
    public ResponseEntity<String> getToken(){
        String token = tokenService.getToken();
        return new ResponseEntity<>(token, HttpStatus.OK);
    }

    @GetMapping("/cached")
    public ResponseEntity<String> getCachedToken(){
        String token = tokenService.getCachedToken();
        return new ResponseEntity<>(token, HttpStatus.OK);
    }

    @PostMapping("/3d")
    public ResponseEntity<?> pay(@Valid @RequestBody PaymentRequest request)
    {
        return ResponseEntity.ok(paymentService.makePayment(request));
    }

}
