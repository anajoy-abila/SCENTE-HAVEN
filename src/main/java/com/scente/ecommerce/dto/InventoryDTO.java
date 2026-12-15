package com.scente.ecommerce.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InventoryDTO {
    private Long id;
    private Long productId;
    private String productName;
    private Integer quantity;
    private Integer lowStockAlert;
    private boolean isLowStock;
    private LocalDateTime lastUpdated;
    private boolean isActive; 
}
