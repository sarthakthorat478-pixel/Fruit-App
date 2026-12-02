package com.fruitshop.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        List<CartItemResponse> items,
        List<CartItemResponse> savedForLater,
        BigDecimal subtotal,
        int itemCount
) {
}
