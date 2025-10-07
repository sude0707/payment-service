package com.venhancer.payment_service.dto;

import java.math.BigDecimal;

public record InvoiceCreateRequest(BigDecimal amount, String currency) {}
