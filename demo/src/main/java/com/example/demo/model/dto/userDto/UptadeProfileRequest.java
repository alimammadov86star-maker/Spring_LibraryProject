package com.example.demo.model.dto.userDto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UptadeProfileRequest(
        @Size(min = 3, max = 50)
        String username,
        @Email
        String mail
) {
}
