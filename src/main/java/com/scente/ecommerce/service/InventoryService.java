package com.scente.ecommerce.service;

import com.scente.ecommerce.dto.InventoryDTO;
import com.scente.ecommerce.dto.request.StockUpdateRequest;
import com.scente.ecommerce.model.Inventory;
import com.scente.ecommerce.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    // GET all inventory
    public List<InventoryDTO> getAllInventory() {
        return inventoryRepository.findAll()
            .stream().map(this::toDTO).collect(Collectors.toList());
    }

    // PUT update stock
    @Transactional
    public InventoryDTO updateStock(Long productId, StockUpdateRequest request) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
            .orElseThrow(() -> new RuntimeException(
                "Inventory not found for product: " + productId));

        int oldQty = inventory.getQuantity();
        inventory.setQuantity(request.getQuantity());
        Inventory saved = inventoryRepository.save(inventory);

        log.info("Stock updated for product {}: {} → {} | Reason: {}",
            productId, oldQty, request.getQuantity(), request.getReason());

        return toDTO(saved);
    }

    // Used internally by OrderService — deduct stock when order is placed
    @Transactional
    public void deductStock(Long productId, int quantity) {
        Inventory inv = inventoryRepository.findByProductId(productId)
            .orElseThrow(() -> new RuntimeException(
                "Inventory not found for product: " + productId));

        if (inv.getQuantity() < quantity) {
            throw new RuntimeException(
                "Insufficient stock for product " + productId +
                ". Available: " + inv.getQuantity());
        }
        inv.setQuantity(inv.getQuantity() - quantity);
        inventoryRepository.save(inv);
    }

    // Used internally — restore stock when order is cancelled
    @Transactional
    public void restoreStock(Long productId, int quantity) {
        Inventory inv = inventoryRepository.findByProductId(productId)
            .orElseThrow(() -> new RuntimeException(
                "Inventory not found for product: " + productId));
        inv.setQuantity(inv.getQuantity() + quantity);
        inventoryRepository.save(inv);
    }

    // Used by CartService — validate before adding to cart
    public void validateStock(Long productId, int requested) {
        Inventory inv = inventoryRepository.findByProductId(productId)
            .orElseThrow(() -> new RuntimeException(
                "Inventory not found for product: " + productId));
        if (inv.getQuantity() < requested) {
            throw new RuntimeException(
                "Out of Stock " + inv.getQuantity() + " units available.");
        }
    }

    private InventoryDTO toDTO(Inventory inv) {
        InventoryDTO dto = new InventoryDTO();
        dto.setId(inv.getId());
        dto.setQuantity(inv.getQuantity());
        dto.setLowStockAlert(inv.getLowStockAlert());
        dto.setLowStock(inv.getQuantity() <= inv.getLowStockAlert());
        dto.setLastUpdated(inv.getLastUpdated());
        if (inv.getProduct() != null) {
            dto.setProductId(inv.getProduct().getId());
            dto.setProductName(inv.getProduct().getName());
            dto.setActive(inv.getProduct().isActive()); 
        }
        return dto;
    }
}