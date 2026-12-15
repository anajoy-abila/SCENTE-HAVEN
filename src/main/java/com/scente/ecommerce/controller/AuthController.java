package com.scente.ecommerce.controller;

import com.scente.ecommerce.dto.request.*;
import com.scente.ecommerce.dto.response.AuthResponse;
import com.scente.ecommerce.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // POST /api/v1/auth/register
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(authService.register(request));
    }

    // POST /api/v1/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // POST /api/v1/auth/logout
    // JWT is stateless — logout is handled client-side by deleting the token
    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        return ResponseEntity.ok("Logged out successfully. " +
            "Please delete your token on the client side.");
    }

    // POST /api/v1/auth/forgot-password
@PostMapping("/forgot-password")
public ResponseEntity<Map<String, String>> forgotPassword(
        @Valid @RequestBody ForgotPasswordRequest request) {
    authService.forgotPassword(request);
    // Always return 200 — never confirm if email exists
    return ResponseEntity.ok(
        Map.of("message", "If that email exists, a reset link has been sent.")
    );
}

// POST /api/v1/auth/reset-password
@PostMapping("/reset-password")
public ResponseEntity<Map<String, String>> resetPassword(
        @Valid @RequestBody ResetPasswordRequest request) {
    authService.resetPassword(request);
    return ResponseEntity.ok(
        Map.of("message", "Password reset successfully.")
    );
}
}
