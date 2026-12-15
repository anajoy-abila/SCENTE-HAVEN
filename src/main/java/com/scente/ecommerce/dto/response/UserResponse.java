package com.scente.ecommerce.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {
    private Long id;
    private String email;
    // NO PASSWORD FIELD HERE!
    private String role;
    private boolean isActive;
    
    // Flattened profile data makes frontend developers happy
    private String firstName;
    private String lastName;
}