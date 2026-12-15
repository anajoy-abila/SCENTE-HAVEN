package com.scente.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CategoryRequest {

    @NotBlank(message = "Category name is required")
    @Size(max = 100, message = "Name must be 100 characters or less")
    private String name;

    private String description;
}
