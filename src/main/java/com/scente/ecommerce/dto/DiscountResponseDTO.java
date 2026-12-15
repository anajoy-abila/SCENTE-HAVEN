package com.scente.ecommerce.dto;

import com.scente.ecommerce.model.Discount;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiscountResponseDTO {
    private boolean valid;
    private String  message;
    private String  code;
    private Discount.Type type;
    private Double  value;   // percentage or fixed amount
}