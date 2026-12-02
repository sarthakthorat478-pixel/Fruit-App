package com.fruitshop.dto;

import com.fruitshop.model.Address;

public record AddressResponse(
        Long id,
        String label,
        String fullName,
        String mobile,
        String line1,
        String line2,
        String city,
        String state,
        String pincode,
        String country,
        boolean defaultAddress
) {
    public static AddressResponse from(Address a) {
        return new AddressResponse(
                a.getId(), a.getLabel(), a.getFullName(), a.getMobile(),
                a.getLine1(), a.getLine2(), a.getCity(), a.getState(),
                a.getPincode(), a.getCountry(), a.isDefaultAddress());
    }
}
