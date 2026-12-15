package com.scente.ecommerce.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    // reads from application.properties → app.base-url=https://yourdomain.com
    @Value("${app.base-url}")
    private String baseUrl;

    public void sendPasswordResetEmail(String toEmail, String token) {
        String resetLink = baseUrl + "/reset-password?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Scenté Haven – Reset Your Password");
        message.setText(
            "Hello,\n\n" +
            "We received a request to reset your password.\n\n" +
            "Click the link below to set a new password (valid for 30 minutes):\n" +
            resetLink + "\n\n" +
            "If you did not request this, you can safely ignore this email.\n\n" +
            "– Scenté Haven Team"
        );

        mailSender.send(message);
    }
}