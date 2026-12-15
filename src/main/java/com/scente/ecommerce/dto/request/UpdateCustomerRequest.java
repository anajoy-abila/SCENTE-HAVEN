package com.scente.ecommerce.dto.request;

import java.time.LocalDate;

import lombok.Data;

@Data
public class UpdateCustomerRequest {
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String phone;
    private boolean pwd;
    private boolean senior;
    private boolean active;
    private String streetAddress;
    private String city;
    private String province;
    private String zipCode;
    private String avatarBase64; // ← Add this for profile picture
}
