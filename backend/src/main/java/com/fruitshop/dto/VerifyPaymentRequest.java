package com.fruitshop.dto;

import jakarta.validation.constraints.NotNull;

public record VerifyPaymentRequest(
        @NotNull(message = "Order id is required") Long orderId,
        String razorpayOrderId,
        String razorpayPaymentId,
        String razorpaySignature
) {
}
