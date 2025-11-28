package com.phonepe.payment.user_management.service;

import com.phonepe.payment.user_management.dto.AuthResponse;
import com.phonepe.payment.user_management.dto.SigninRequest;
import com.phonepe.payment.user_management.dto.SignupRequest;

public interface AuthService {
    AuthResponse signup(SignupRequest request);
    AuthResponse signin(SigninRequest request);
}
