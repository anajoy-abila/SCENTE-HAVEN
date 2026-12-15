package com.scente.ecommerce.service;

import com.scente.ecommerce.dto.DiscountResponseDTO;
import com.scente.ecommerce.model.Discount;
import com.scente.ecommerce.repository.DiscountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DiscountService {

    private final DiscountRepository discountRepository;

    public DiscountResponseDTO validate(String code) {

        if (code == null || code.isBlank()) {
            return invalid("Please enter a discount code.");
        }

        Optional<Discount> opt = discountRepository.findByCodeIgnoreCaseAndIsActiveTrue(code.trim());

        if (opt.isEmpty()) {
            return invalid("Invalid or inactive discount code.");
        }

        Discount discount = opt.get();

        // Check expiry
        if (discount.getExpiresAt() != null && discount.getExpiresAt().isBefore(LocalDateTime.now())) {
            return invalid("This discount code has already expired.");
        }

        // Check usage limit (maxUses null = unlimited)
        if (discount.getMaxUses() != null && discount.getCurrentUses() >= discount.getMaxUses()) {
            return invalid("This discount code has reached its usage limit.");
        }

        return DiscountResponseDTO.builder()
                .valid(true)
                .code(discount.getCode())
                .type(discount.getType())
                .value(discount.getValue().doubleValue())
                .message("Discount applied successfully.")
                .build();
    }

    public DiscountResponseDTO validateShippingVoucher(String code) {

    if (code == null || code.isBlank()) {
        return invalid("Please enter a voucher code.");
    }

    Optional<Discount> opt = discountRepository.findByCodeIgnoreCaseAndIsActiveTrue(code.trim());

    if (opt.isEmpty()) {
        return invalid("Invalid or inactive voucher code.");
    }

    Discount discount = opt.get();

    // Check expiry
    if (discount.getExpiresAt() != null && discount.getExpiresAt().isBefore(LocalDateTime.now())) {
        return invalid("This voucher code has already expired.");
    }

    // Check usage limit
    if (discount.getMaxUses() != null && discount.getCurrentUses() >= discount.getMaxUses()) {
        return invalid("This voucher code has reached its usage limit.");
    }

    // Only allow PERCENTAGE or FIXED types for shipping vouchers
    if (discount.getType() != Discount.Type.PERCENTAGE && discount.getType() != Discount.Type.FIXED) {
        return invalid("This code is not a shipping voucher.");
    }

    return DiscountResponseDTO.builder()
            .valid(true)
            .code(discount.getCode())
            .type(discount.getType())
            .value(discount.getValue().doubleValue())
            .message("Shipping voucher applied successfully.")
            .build();
}

    // ── increment uses after a successful order ───────────────────────────────
    public void incrementUses(String code) {
        discountRepository.findByCodeIgnoreCaseAndIsActiveTrue(code)
                .ifPresent(d -> {
                    d.setCurrentUses(d.getCurrentUses() + 1);
                    discountRepository.save(d);
                });
    }

    private DiscountResponseDTO invalid(String message) {
        return DiscountResponseDTO.builder()
                .valid(false)
                .message(message)
                .build();
    }
}
