package com.scente.ecommerce.controller;

import com.scente.ecommerce.dto.DiscountResponseDTO;
import com.scente.ecommerce.service.DiscountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/discounts")
@RequiredArgsConstructor
public class DiscountController {

    private final DiscountService discountService;

    @PostMapping("/validate")
    public ResponseEntity<DiscountResponseDTO> validate(@RequestBody Map<String, String> body) {
        String code = body.get("code");
        DiscountResponseDTO result = discountService.validate(code);

        // Return 200 in both cases — valid/invalid is in the response body
        return ResponseEntity.ok(result);
    }

    @PostMapping("/validate-voucher")
    public ResponseEntity<DiscountResponseDTO> validateVoucher(@RequestBody Map<String, String> body) {
        String code = body.get("code");
        DiscountResponseDTO result = discountService.validateShippingVoucher(code);
        return ResponseEntity.ok(result);
}
}
