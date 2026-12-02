package com.fruitshop.dto;

import java.math.BigDecimal;
import java.util.List;

public record AdminDashboardResponse(
        long totalFruits,
        long totalOrders,
        long totalCustomers,
        BigDecimal totalRevenue,
        long pendingOrders,
        long lowStockFruits,
        List<NameValue> ordersByStatus,
        List<NameValue> topFruits,
        List<OrderResponse> recentOrders
) {
}
