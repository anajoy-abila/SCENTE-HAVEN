package com.scente.ecommerce.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {
    private String orderNumber;
    private String status;
    private BigDecimal totalAmount;
    private LocalDateTime orderedAt;
    
    // We attach the list of child DTOs here
    private List<OrderItemResponse> items;
    
    // Flattened shipping info
    private String shippingAddress;
    private String shippingCity;
}