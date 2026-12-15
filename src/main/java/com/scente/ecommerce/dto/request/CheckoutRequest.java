package com.scente.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CheckoutRequest {

    @NotBlank(message = "Billing first name is required")
    private String billingFirstName;

    @NotBlank(message = "Billing last name is required")
    private String billingLastName;

    @NotBlank(message = "Billing email is required")
    @Email
    private String billingEmail;

    @NotBlank
    private String billingPhone;

    @NotBlank
    private String billingAddress;

    @NotBlank
    private String billingCity;

    @NotBlank
    private String billingProvince;

    @NotBlank
    private String billingZip;

    private String shippingAddress;
    private String shippingCity;

    @NotBlank(message = "Shipping province is required for shipping calculation")
    private String shippingProvince;

    private String shippingZip;

    private String discountCode;    // optional

    private String voucherCode;     // optional — shipping voucher 

    @NotBlank
    private String paymentMethod;   // COD, GCASH, CREDIT_CARD
}
