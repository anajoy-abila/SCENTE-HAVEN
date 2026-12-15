package com.scente.ecommerce.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductDTO {
    private Long id;
    private String name;
    private String description;
    private String safetyInstructions;
    private BigDecimal price;
    private String sku;
    private String imageUrl;
    private BigDecimal weightKg;
    private Long categoryId;
    private String categoryName;
    private Integer stockQuantity;
    private boolean inStock;
    private boolean active;
}   



