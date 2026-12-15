package com.scente.ecommerce.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String sku;
    
    // Instead of a nested Category object, just send what the frontend needs
    private Long categoryId;
    private String categoryName; 
    
    // Flatten the inventory status too!
    private int currentStock;
}