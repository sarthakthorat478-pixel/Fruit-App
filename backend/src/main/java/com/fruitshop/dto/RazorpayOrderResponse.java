package com.fruitshop.dto;

import java.math.BigDecimal;

/** Returned to the frontend to open the Razorpay checkout (or mock checkout in dev). */
public record RazorpayOrderResponse(
        String razorpayOrderId,
        String keyId,
        BigDecimal amount,
        String currency,
        boolean mock,
        Long orderId
) {
}
