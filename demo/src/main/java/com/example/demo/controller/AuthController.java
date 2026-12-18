package com.example.demo.controller;

import com.example.demo.model.dto.auth.AuthResponse;
import com.example.demo.model.dto.auth.LoginRequest;
import com.example.demo.model.dto.auth.LoginResponse;
import com.example.demo.model.dto.auth.RegisterRequest;
import com.example.demo.service.AuthService;
import com.example.demo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

//    @GetMapping("/csrf")
//    public Map<String, String> csrf(CsrfToken token){
//
//        return Map.of(
//                "headerName", token.getHeaderName(),
//                "token", token.getToken()
//        );
//    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request){
        AuthResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED) // 201
                .body(response);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {

        return authService.login(request);
    }

//    @GetMapping("/me")
//    public AuthResponse me(Authentication auth) {
//        String role = auth.getAuthorities()
//                .iterator()
//                .next()
//                .getAuthority()
//                .replaceFirst("^ROLE_", "");
//
//        return new AuthResponse(
//                "Authenticated user",
//                auth.getName(),
//                role
//        );
//    }
}