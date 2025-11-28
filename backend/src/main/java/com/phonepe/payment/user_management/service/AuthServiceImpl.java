package com.phonepe.payment.user_management.service;

import com.phonepe.payment.user_management.dto.AuthResponse;
import com.phonepe.payment.user_management.dto.SigninRequest;
import com.phonepe.payment.user_management.dto.SignupRequest;
import com.phonepe.payment.user_management.entity.User;
import com.phonepe.payment.user_management.exception.AuthException;
import com.phonepe.payment.user_management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new AuthException("User with this email already exists.");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new AuthException("Password and confirm password do not match.");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();
        userRepository.save(user);

        return AuthResponse.builder().message("User registered successfully.").success(true).build();
    }

    @Override
    public AuthResponse signin(SigninRequest request) {
        Optional<User> userOptional = userRepository.findByFullNameOrEmail(request.getUsername(), request.getUsername());

        if (userOptional.isEmpty()) {
            throw new AuthException("Invalid username or password.");
        }

        User user = userOptional.get();
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthException("Invalid username or password.");
        }

        return AuthResponse.builder().message("User signed in successfully.").success(true).build();
    }
}
