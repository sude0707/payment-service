package com.venhancer.payment_service.dto;


import com.fasterxml.jackson.annotation.JsonProperty;

public record TokenResponse(
        @JsonProperty("status_code") int statusCode,
        @JsonProperty("status_description") String statusDescription,
        Data data
) {
    public record Data(
            String token,
            @JsonProperty("is_3d") Integer is3d,
            @JsonProperty("expires_at") String expiresAt
    ) {}
}
