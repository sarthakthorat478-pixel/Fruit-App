package com.fruitshop.dto;

import jakarta.validation.constraints.NotBlank;

public record AddressRequest(
        String label,
        @NotBlank(message = "Full name is required") String fullName,
        @NotBlank(message = "Mobile is required") String mobile,
        @NotBlank(message = "Address line 1 is required") String line1,
        String line2,
        @NotBlank(message = "City is required") String city,
        @NotBlank(message = "State is required") String state,
        @NotBlank(message = "Pincode is required") String pincode,
        String country,
        Boolean defaultAddress
) {
}
