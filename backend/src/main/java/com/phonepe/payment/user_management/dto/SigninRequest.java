package com.phonepe.payment.user_management.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SigninRequest {

    @NotBlank(message = "Username is required")
    private String username; // Can be full name or email

    @NotBlank(message = "Password is required")
    private String password;
}
