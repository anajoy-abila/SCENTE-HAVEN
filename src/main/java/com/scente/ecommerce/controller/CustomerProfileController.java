package com.scente.ecommerce.controller;

import com.scente.ecommerce.dto.CustomerDTO;
import com.scente.ecommerce.dto.request.UpdateCustomerRequest;
import com.scente.ecommerce.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerProfileController {

    private final CustomerService customerService;

    // GET /api/v1/profile/me — load current user's profile
    @GetMapping("/me")
    public ResponseEntity<CustomerDTO> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
            customerService.getByEmail(userDetails.getUsername()));
    }

    // PUT /api/v1/profile/me — update current user's profile
    @PutMapping("/me")
    public ResponseEntity<CustomerDTO> updateMyProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateCustomerRequest request) {
        return ResponseEntity.ok(
            customerService.updateCustomerByEmail(userDetails.getUsername(), request));
    }
}