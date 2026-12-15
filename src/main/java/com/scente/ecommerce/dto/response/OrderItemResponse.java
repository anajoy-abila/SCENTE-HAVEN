package com.scente.ecommerce.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class OrderItemResponse {
    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal productPrice;
    private BigDecimal subtotal;
    // Notice there is NO 'Order' object here. This breaks the infinite loop!
}