package com.venhancer.payment_service.service;

import com.venhancer.payment_service.config.SipayProperties;
import com.venhancer.payment_service.dto.PaymentRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final SipayProperties sipayProperties;
    private final TokenService tokenService;

    public void makePayment(PaymentRequest request){
        String token = tokenService.getCachedToken();
        String merchantKey = sipayProperties.merchantKey();
        // String hashKey = ....


        System.out.println(request);
    }
}
