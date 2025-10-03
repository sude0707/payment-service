package com.venhancer.payment_service.dto;

public record PaymentSuccess(
        String md_status,
        String invoice_id,
        String order_id,
        String auth_code,
        String error,
        String status_code,
        String status_description,
        String amount,
        String installment,
        String hash_key
) {}
