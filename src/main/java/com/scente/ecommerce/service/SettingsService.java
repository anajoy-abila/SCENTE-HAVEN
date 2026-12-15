package com.scente.ecommerce.service;

import com.scente.ecommerce.dto.request.SettingsDTO;
import com.scente.ecommerce.model.User;
import com.scente.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SettingsService {

    private final UserRepository    userRepository;
    private final PasswordEncoder   passwordEncoder;

    // Load current settings to pre-fill the page
    public SettingsDTO getSettings(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

        SettingsDTO dto = new SettingsDTO();
        dto.setOrderUpdates(user.isOrderUpdates());
        dto.setPromotions(user.isPromotions());
        // Never pre-fill password
        return dto;
    }

    // Save notification toggles
    @Transactional
    public void saveNotifications(String email, boolean orderUpdates, boolean promotions) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
        user.setOrderUpdates(orderUpdates);
        user.setPromotions(promotions);
        userRepository.save(user);
    }

    // Change password — uses your existing BCryptPasswordEncoder bean
    @Transactional
    public String changePassword(String email, String newPassword) {
        if (newPassword == null || newPassword.trim().length() < 6) {
            return "Password must be at least 6 characters.";
        }
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return "success";
    }

    // Soft delete — reuses your existing isActive field
    @Transactional
    public void deleteAccount(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(false);
        userRepository.save(user);
    }
}
