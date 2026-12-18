package com.example.demo.model.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshTokenRequest(
        @Schema(description = "RefreshToken")
        @NotBlank
        @Size(max = 128)
        String refreshToken
) {
        public String getRefreshToken() {
                return refreshToken;
        }
}
