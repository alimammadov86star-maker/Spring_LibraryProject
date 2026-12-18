package com.example.demo.model.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    @NotBlank
    @Schema(description = "Username", example = "Harry Potter")
   private String username;
    @NotBlank
    @Schema(description = "Password", example = "Harry Potter")
   private String password;
}
