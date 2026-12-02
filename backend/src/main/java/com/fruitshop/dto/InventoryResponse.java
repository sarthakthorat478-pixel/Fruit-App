package com.fruitshop.dto;

import com.fruitshop.model.Inventory;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InventoryResponse(
        Long id,
        Long fruitId,
        String type,
        BigDecimal quantity,
        BigDecimal balanceAfter,
        String note,
        String createdBy,
        LocalDateTime createdAt
) {
    public static InventoryResponse from(Inventory i) {
        return new InventoryResponse(
                i.getId(),
                i.getFruit().getId(),
                i.getType().name(),
                i.getQuantity(),
                i.getBalanceAfter(),
                i.getNote(),
                i.getCreatedBy(),
                i.getCreatedAt());
    }
}
