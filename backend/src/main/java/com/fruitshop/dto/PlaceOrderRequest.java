package com.fruitshop.dto;

import jakarta.validation.constraints.NotNull;

public record PlaceOrderRequest(
        @NotNull(message = "Delivery address is required")
        Long addressId,

        /** COD, RAZORPAY, CARD, UPI, NETBANKING. Defaults to COD. */
        String paymentMethod,

        /** Optional coupon code. */
        String couponCode
) {
}
