package com.venhancer.payment_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record TokenRequest(
        @JsonProperty("app_id") @NotBlank String appId,
        @JsonProperty("app_secret") @NotBlank String appSecret
) {}
