package com.example.demo.model.dto.auth;

public record LoginResponse(
        String username,
        String token,
        String refreshToken
) {
}