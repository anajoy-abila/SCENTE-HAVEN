package com.scente.ecommerce.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CustomerDTO {
    private Long id;
    private String email;
    private String role;
    private boolean active;
    private LocalDateTime createdAt;
    // Profile fields
    private String firstName;
    private String lastName;
    private LocalDate birthDate; 
    private String phone;
    private boolean pwd;
    private boolean senior;
    private String streetAddress;
    private String city;
    private String province;
    private String zipCode;
    private String avatarBase64;
}
