package com.example.demo.model.dto.userDto;

public record UserResponse(
        Long id,
        String username,
        String email,
        String role
) {
}
