package com.fruitshop.dto;

import com.fruitshop.model.OrderItem;
import java.math.BigDecimal;

public record OrderItemResponse(
        Long fruitId,
        String fruitName,
        BigDecimal pricePerKg,
        BigDecimal quantityKg,
        BigDecimal lineTotal
) {
    public static OrderItemResponse from(OrderItem i) {
        return new OrderItemResponse(
                i.getFruit() != null ? i.getFruit().getId() : null,
                i.getFruitName(), i.getPricePerKg(), i.getQuantityKg(), i.getLineTotal());
    }
}
