package com.venhancer.payment_service.dto;

public record PaymentReject(
        String invoice_id,
        String order_id,
        String error,
        String status_code,
        String status_description,
        String amount,
        String installment,
        String hash_key
) {}
