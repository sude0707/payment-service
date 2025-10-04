package com.venhancer.payment_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank @Size(min=10, max=20)
    private String phone;
    @NotBlank @Size(min=6, max=100)
    private String password;
}
