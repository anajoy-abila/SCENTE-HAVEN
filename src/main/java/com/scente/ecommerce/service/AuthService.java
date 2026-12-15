package com.scente.ecommerce.service;

import com.scente.ecommerce.dto.request.*;
import com.scente.ecommerce.dto.response.AuthResponse;
import com.scente.ecommerce.model.User;
import com.scente.ecommerce.repository.UserRepository;
import com.scente.ecommerce.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final EmailService emailService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already registered: "
                + request.getEmail());
        }
       
        // Create new user
        User user = User.builder()
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword())) // hash password
            .role(User.Role.CUSTOMER)  // It Can be change the role of the user
            .isActive(true)
            .build();

        userRepository.save(user);

        // Generate token right after register so user is logged in immediately
        UserDetails userDetails =
            userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        return new AuthResponse(token, user.getEmail(),
            user.getRole().name(), "Registration successful");
    }

    public AuthResponse login(LoginRequest request) {
        // This throws BadCredentialsException if wrong password
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getEmail(), request.getPassword())
        );

        UserDetails userDetails =
            userDetailsService.loadUserByUsername(request.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        User user = userRepository.findByEmail(request.getEmail()).get();

        return new AuthResponse(token, user.getEmail(),
            user.getRole().name(), "Login successful");
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        // Always return quietly — never reveal if email exists (security)
        userRepository.findByEmail(request.getEmail()).ifPresent(user -> {

            // Generate a secure random token
            String token = UUID.randomUUID().toString();

            // Save token + 30-minute expiry to the user record
            user.setResetToken(token);
            user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
            userRepository.save(user);

            // Send the email with the reset link
            emailService.sendPasswordResetEmail(user.getEmail(), token);
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        // Find user by token
        User user = userRepository.findByResetToken(request.getToken())
            .orElseThrow(() -> new RuntimeException("Invalid or expired reset token."));

        // Check token hasn't expired
        if (user.getResetTokenExpiry() == null ||
            user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Invalid or expired reset token.");
        }

        // Hash and save the new password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        // Clear the token so it can't be reused
        user.setResetToken(null);
        user.setResetTokenExpiry(null);

        userRepository.save(user);
    }
}