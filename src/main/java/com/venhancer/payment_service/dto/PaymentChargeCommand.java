package com.venhancer.payment_service.dto;

public record PaymentChargeCommand(
        Long invoiceId,
        String ccHolderName,
        String ccNo,
        String expiryMonth,
        String expiryYear,
        String cvv,
        String name,
        String surname
) {}
