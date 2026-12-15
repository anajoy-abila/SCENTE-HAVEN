package com.scente.ecommerce.controller;

import com.scente.ecommerce.dto.CartDTO;
import com.scente.ecommerce.dto.request.*;
import com.scente.ecommerce.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class CartController {

    private final CartService cartService;

    // GET /api/v1/cart
    @GetMapping
    public ResponseEntity<CartDTO> getCart(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cartService.getCart(userDetails.getUsername()));
    }

    // POST /api/v1/cart
    @PostMapping
    public ResponseEntity<CartDTO> addToCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.ok(
            cartService.addToCart(userDetails.getUsername(), request));
    }

    // PUT /api/v1/cart/{itemId}
    @PutMapping("/{itemId}")
    public ResponseEntity<CartDTO> updateCartItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartRequest request) {
        return ResponseEntity.ok(
            cartService.updateCartItem(userDetails.getUsername(), itemId, request));
    }

    // DELETE /api/v1/cart/{itemId}
    @DeleteMapping("/{itemId}")
    public ResponseEntity<CartDTO> removeItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(
            cartService.removeFromCart(userDetails.getUsername(), itemId));
    }
}
