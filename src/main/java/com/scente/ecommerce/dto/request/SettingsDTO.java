package com.scente.ecommerce.dto.request;

import lombok.Data;

@Data
public class SettingsDTO {
    private boolean orderUpdates;
    private boolean promotions;
    private String  newPassword;
}
