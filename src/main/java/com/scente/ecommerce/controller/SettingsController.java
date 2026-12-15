package com.scente.ecommerce.controller;

import com.scente.ecommerce.service.SettingsService;
import com.scente.ecommerce.dto.request.SettingsDTO;
import com.scente.ecommerce.security.JwtUtil;
import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;

@Controller
@RequestMapping("/home/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final SettingsService settingsService;
    private final JwtUtil jwtUtil;

    // GET — load page (permitted, JS will guard it)
    @GetMapping
    public String showSettings() {
        return "settings"; // Just return the page — JS loads data via API
    }

    // POST — save notifications (called via fetch with Bearer token)
    @ResponseBody
    @PostMapping("/notifications")
    public ResponseEntity<?> saveNotifications(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "false") boolean orderUpdates,
            @RequestParam(defaultValue = "false") boolean promotions) {

        String email = extractEmail(authHeader);
        if (email == null) return ResponseEntity.status(401).body("Unauthorized");

        settingsService.saveNotifications(email, orderUpdates, promotions);
        return ResponseEntity.ok("Notification preferences saved!");
    }

    // POST — change password
    @ResponseBody
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam String newPassword) {

        String email = extractEmail(authHeader);
        if (email == null) return ResponseEntity.status(401).body("Unauthorized");

        String result = settingsService.changePassword(email, newPassword);
        if ("success".equals(result)) {
            return ResponseEntity.ok("Password changed successfully!");
        }
        return ResponseEntity.badRequest().body(result);
    }

    // POST — delete account
    @ResponseBody
    @PostMapping("/delete-account")
    public ResponseEntity<?> deleteAccount(
            @RequestHeader("Authorization") String authHeader) {

        String email = extractEmail(authHeader);
        if (email == null) return ResponseEntity.status(401).body("Unauthorized");

        settingsService.deleteAccount(email);
        return ResponseEntity.ok("Account deleted.");
    }

    // Helper — extract email from Bearer token
    private String extractEmail(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        String token = authHeader.substring(7);
        return jwtUtil.extractUsername(token);
    }

    // GET — return current settings as JSON (for JS fetch on page load)
    @ResponseBody
    @GetMapping("/data")
    public ResponseEntity<?> getSettingsData(
            @RequestHeader("Authorization") String authHeader) {

        String email = extractEmail(authHeader);
        if (email == null) return ResponseEntity.status(401).body("Unauthorized");

        SettingsDTO dto = settingsService.getSettings(email);
        // Also return email so sidebar can show it
        Map<String, Object> response = new java.util.HashMap<>();
        response.put("orderUpdates", dto.isOrderUpdates());
        response.put("promotions", dto.isPromotions());
        response.put("email", email);
        return ResponseEntity.ok(response);
    }

    
}