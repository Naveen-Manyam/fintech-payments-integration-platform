package com.phonepe.payment.user_management.controller;

import com.phonepe.payment.user_management.dto.AuthResponse;
import com.phonepe.payment.user_management.dto.SigninRequest;
import com.phonepe.payment.user_management.dto.SignupRequest;
import com.phonepe.payment.user_management.exception.AuthException;
import com.phonepe.payment.user_management.service.AuthService;
import com.phonepe.payment.util.FailureApiResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Slf4j
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest request) {
        try {
            AuthResponse response = authService.signup(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (AuthException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(FailureApiResponse.builder()
                    .success(false)
                    .code(HttpStatus.BAD_REQUEST.toString())
                    .message(e.getMessage())
                    .build());
        } catch (Exception e) {
            log.error("Error during signup: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(FailureApiResponse.builder()
                    .success(false)
                    .code(HttpStatus.INTERNAL_SERVER_ERROR.toString())
                    .message("An unexpected error occurred during signup.")
                    .build());
        }
    }

    @PostMapping("/signin")
    public ResponseEntity<?> signin(@Valid @RequestBody SigninRequest request) {
        try {
            AuthResponse response = authService.signin(request);
            return ResponseEntity.ok(response);
        } catch (AuthException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(FailureApiResponse.builder()
                    .success(false)
                    .code(HttpStatus.UNAUTHORIZED.toString())
                    .message(e.getMessage())
                    .build());
        } catch (Exception e) {
            log.error("Error during signin: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(FailureApiResponse.builder()
                    .success(false)
                    .code(HttpStatus.INTERNAL_SERVER_ERROR.toString())
                    .message("An unexpected error occurred during signin.")
                    .build());
        }
    }
}
