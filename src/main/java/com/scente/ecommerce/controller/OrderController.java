package com.scente.ecommerce.controller;

import com.scente.ecommerce.dto.OrderDTO;
import com.scente.ecommerce.dto.request.*;
import com.scente.ecommerce.service.AuditLogService;
import com.scente.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final AuditLogService auditLogService; // ← ADD THIS

    // POST /api/v1/orders — CUSTOMER: Place order
    // ✅ No audit log here — customer action, not admin
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderDTO> placeOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CheckoutRequest request) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(orderService.placeOrder(userDetails.getUsername(), request));
    }

    // GET /api/v1/orders/my — CUSTOMER: View my orders
    // ✅ No audit log here — just reading, not an admin action
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Page<OrderDTO>> getMyOrders(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(
            orderService.getMyOrders(userDetails.getUsername(), pageable));
    }

    // GET /api/v1/orders — ADMIN: List all orders
    // ✅ No audit log here — just reading, not a write action
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<OrderDTO>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(
            orderService.getAllOrders(PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "orderedAt"))));
    }

    // GET /api/v1/orders/{id} — BOTH: View order detail
    // ✅ No audit log here — just reading
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrderDTO> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    // PUT /api/v1/orders/{id}/status — ADMIN ✅ WITH AUDIT LOG
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderDTO> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request,
            @AuthenticationPrincipal UserDetails admin) { // ← ADD admin param

        OrderDTO updated = orderService.updateStatus(id, request);

        // ✅ Log the status change
        auditLogService.log(
            admin,
            "ORDER_STATUS_CHANGED",
            "Order",
            id,
            "Admin changed order #" + updated.getOrderNumber()
                + " status to: " + request.getStatus()
                + (request.getNotes() != null
                    ? " | Notes: " + request.getNotes()
                    : "")
        );

        return ResponseEntity.ok(updated);
    }

    // DELETE /api/v1/orders/{id} — ADMIN: soft-delete order
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails admin) {

        OrderDTO order = orderService.getOrderById(id);
        orderService.deleteOrder(id);

        auditLogService.log(
            admin,
            "DELETE",
            "Order",
            id,
            "Admin deleted order #" + order.getOrderNumber()
        );

        return ResponseEntity.ok().build();
    }

    // PATCH /api/v1/orders/{id}/cancel — CUSTOMER: Cancel own order
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderDTO> cancelOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        OrderDTO cancelled = orderService.cancelOrder(id, userDetails.getUsername());
        return ResponseEntity.ok(cancelled);
    }
}