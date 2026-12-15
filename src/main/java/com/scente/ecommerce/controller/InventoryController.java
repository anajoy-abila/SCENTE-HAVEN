package com.scente.ecommerce.controller;

import com.scente.ecommerce.dto.InventoryDTO;
import com.scente.ecommerce.dto.request.StockUpdateRequest;
import com.scente.ecommerce.service.AuditLogService;
import com.scente.ecommerce.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class InventoryController {

    private final InventoryService inventoryService;
    private final AuditLogService auditLogService; // ← ADD THIS

    // GET /api/v1/inventory — ADMIN ONLY (no audit log needed for viewing)
    @GetMapping
    public ResponseEntity<List<InventoryDTO>> getAllInventory() {
        return ResponseEntity.ok(inventoryService.getAllInventory());
    }

    // PUT /api/v1/inventory/{productId} — ADMIN ONLY ✅ WITH AUDIT LOG
    @PutMapping("/{productId}")
    public ResponseEntity<InventoryDTO> updateStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockUpdateRequest request,
            @AuthenticationPrincipal UserDetails admin) { // ← ADD admin param

        InventoryDTO updated = inventoryService.updateStock(productId, request);

        // ✅ Log the stock update action
        auditLogService.log(
            admin,
            "STOCK_UPDATED",
            "Inventory",
            productId,
            "Admin updated stock for product ID " + productId
                + " → new quantity: " + updated.getQuantity()
                + (request.getReason() != null
                    ? " | Reason: " + request.getReason()
                    : "")
        );

        return ResponseEntity.ok(updated);
    }

    


}