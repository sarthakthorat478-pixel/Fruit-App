package com.fruitshop.dto;

import com.fruitshop.model.Order;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        Long userId,
        String customerName,
        String customerEmail,
        List<OrderItemResponse> items,
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal deliveryFee,
        BigDecimal totalAmount,
        String couponCode,
        String status,
        String paymentMethod,
        String paymentStatus,
        ShippingInfo shipping,
        String adminNote,
        LocalDateTime placedAt,
        LocalDateTime deliveredAt
) {
    public record ShippingInfo(String name, String mobile, String line1, String line2,
                               String city, String state, String pincode, String country) {
    }

    public static OrderResponse from(Order o) {
        return new OrderResponse(
                o.getId(), o.getOrderNumber(), o.getUser().getId(),
                o.getUser().getFullName(), o.getUser().getEmail(),
                o.getItems().stream().map(OrderItemResponse::from).toList(),
                o.getSubtotal(), o.getDiscount(), o.getDeliveryFee(), o.getTotalAmount(),
                o.getCouponCode(), o.getStatus().name(), o.getPaymentMethod().name(),
                o.getPaymentStatus().name(),
                new ShippingInfo(o.getShippingName(), o.getShippingMobile(), o.getShippingLine1(),
                        o.getShippingLine2(), o.getShippingCity(), o.getShippingState(),
                        o.getShippingPincode(), o.getShippingCountry()),
                o.getAdminNote(), o.getPlacedAt(), o.getDeliveredAt());
    }
}
