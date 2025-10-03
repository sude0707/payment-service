package com.venhancer.payment_service.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "sipay")
public record SipayProperties(
        @NotBlank String merchantKey,
        @NotBlank String appKey,
        @NotBlank String appSecret,
        @NotBlank String merchantId,
        @NotBlank String tokenUrl,
        @NotBlank String paymentUrl,
        @NotBlank String testCcNumber,
        @NotBlank String testExpiryMonth,
        @NotBlank String testExpiryYear,
        @NotBlank String testCvv
) {}
