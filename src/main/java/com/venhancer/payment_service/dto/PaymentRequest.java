package com.venhancer.payment_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.CreditCardNumber;

public record PaymentRequest(
        @NotBlank
        @Size(max = 64)
        String ccHolderName,

        @NotBlank
        @Pattern(regexp = "\\d{12,19}", message = "Kart numarası 12-19 haneli olmalı (sadece rakam).")
        @CreditCardNumber(message = "Geçersiz kart numarası.")
        String ccNo,

        @NotBlank
        @Pattern(regexp = "0[1-9]|1[0-2]", message = "Geçersiz son kullanma ayı (01-12).")
        String expiryMonth,

        @NotBlank
        @Pattern(regexp = "\\d{2}|\\d{4}", message = "Geçersiz son kullanma yılı (yy veya yyyy).")
        String expiryYear,

        @NotBlank
        @Pattern(regexp = "\\d{3,4}", message = "CVV 3 veya 4 haneli olmalı.")
        String cvv,

        @NotBlank
        @Size(max = 64)
        String name,

        @NotBlank
        @Size(max = 64)
        String surname
) {}
