package com.fruitshop.dto;

import java.math.BigDecimal;
import java.util.List;

public record UserDashboardResponse(
        long totalOrders,
        long pendingOrders,
        long deliveredOrders,
        BigDecimal totalSpent,
        int cartCount,
        int wishlistCount,
        List<NameValue> ordersByStatus,
        List<OrderResponse> recentOrders
) {
}
