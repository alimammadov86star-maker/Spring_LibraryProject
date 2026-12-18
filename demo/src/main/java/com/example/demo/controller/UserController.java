package com.example.demo.controller;

import com.example.demo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/me")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Get current user")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public com.example.demo.model.dto.userDto.UserResponse me(Authentication authentication) {
        return userService.getCurrentUser(
                authentication.getName()
        );
    }
}
