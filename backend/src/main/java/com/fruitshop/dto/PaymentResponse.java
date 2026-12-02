package com.fruitshop.dto;

import com.fruitshop.model.Payment;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long orderId,
        String method,
        String status,
        BigDecimal amount,
        String currency,
        String razorpayOrderId,
        String razorpayPaymentId,
        LocalDateTime createdAt,
        LocalDateTime paidAt
) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(
                p.getId(), p.getOrderId(), p.getMethod().name(), p.getStatus().name(),
                p.getAmount(), p.getCurrency(), p.getRazorpayOrderId(), p.getRazorpayPaymentId(),
                p.getCreatedAt(), p.getPaidAt());
    }
}
