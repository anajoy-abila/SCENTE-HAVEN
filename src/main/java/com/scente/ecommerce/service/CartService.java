package com.scente.ecommerce.service;

import com.scente.ecommerce.dto.*;
import com.scente.ecommerce.dto.request.*;
import com.scente.ecommerce.model.*;
import com.scente.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
    private final UserRepository userRepository;

    // GET cart for a user
    public CartDTO getCart(String email) {
        User user = getUserByEmail(email);
        List<Cart> items = cartRepository.findByUserId(user.getId());

        List<CartItemDTO> itemDTOs = items.stream()
            .map(this::toItemDTO).collect(Collectors.toList());

        BigDecimal subtotal = itemDTOs.stream()
            .map(CartItemDTO::getItemTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        CartDTO dto = new CartDTO();
        dto.setItems(itemDTOs);
        dto.setTotalItems(items.size());
        dto.setSubtotal(subtotal);
        return dto;
    }

    // POST add to cart
    @Transactional
    public CartDTO addToCart(String email, AddToCartRequest request) {
        User user = getUserByEmail(email);

        Product product = productRepository.findById(request.getProductId())
            .orElseThrow(() -> new RuntimeException(
                "Product not found: " + request.getProductId()));

        if (!product.isActive()) {
            throw new RuntimeException("Product is not available");
        }

        // Check if enough stock
        inventoryService.validateStock(product.getId(), request.getQuantity());

        // If product already in cart, increase quantity
        cartRepository.findByUserIdAndProductId(user.getId(), product.getId())
            .ifPresentOrElse(
                existing -> {
                    int newQty = existing.getQuantity() + request.getQuantity();
                    inventoryService.validateStock(product.getId(), newQty);
                    existing.setQuantity(newQty);
                    cartRepository.save(existing);
                },
                () -> {
                    Cart item = Cart.builder()
                        .user(user)
                        .product(product)
                        .quantity(request.getQuantity())
                        .build();
                    cartRepository.save(item);
                }
            );

        return getCart(email);
    }

    // PUT update cart item quantity
    @Transactional
    public CartDTO updateCartItem(String email, Long cartItemId,
                                   UpdateCartRequest request) {
        User user = getUserByEmail(email);
        Cart item = cartRepository.findByIdAndUserId(cartItemId, user.getId())
            .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (request.getQuantity() == 0) {
            cartRepository.delete(item);
        } else {
            inventoryService.validateStock(
                item.getProduct().getId(), request.getQuantity());
            item.setQuantity(request.getQuantity());
            cartRepository.save(item);
        }
        return getCart(email);
    }

    // DELETE remove one item from cart
    @Transactional
    public CartDTO removeFromCart(String email, Long cartItemId) {
        User user = getUserByEmail(email);
        Cart item = cartRepository.findByIdAndUserId(cartItemId, user.getId())
            .orElseThrow(() -> new RuntimeException("Cart item not found"));
        cartRepository.delete(item);
        return getCart(email);
    }

    // Clear entire cart (called after checkout)
    @Transactional
    public void clearCart(Long userId) {
        cartRepository.deleteAllByUserId(userId);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found: " + email));
    }

    private CartItemDTO toItemDTO(Cart item) {
        CartItemDTO dto = new CartItemDTO();
        dto.setCartItemId(item.getId());
        dto.setProductId(item.getProduct().getId());
        dto.setProductName(item.getProduct().getName());
        dto.setProductImageUrl(item.getProduct().getImageUrl());
        dto.setProductPrice(item.getProduct().getPrice());
        dto.setQuantity(item.getQuantity());
        dto.setItemTotal(item.getProduct().getPrice()
            .multiply(BigDecimal.valueOf(item.getQuantity())));
        return dto;
    }
}