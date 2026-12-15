package com.scente.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdateCartRequest {

    @NotNull
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantity;
}
