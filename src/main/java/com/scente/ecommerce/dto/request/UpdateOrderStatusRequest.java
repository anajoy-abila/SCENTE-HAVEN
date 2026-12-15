package com.scente.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateOrderStatusRequest {

    @NotBlank(message = "Status is required")
    private String status;  // CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED

    private String notes;
}
