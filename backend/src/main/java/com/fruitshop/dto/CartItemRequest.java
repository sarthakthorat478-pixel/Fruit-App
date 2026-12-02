package com.fruitshop.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CartItemRequest(
        @NotNull(message = "Fruit id is required")
        Long fruitId,

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.1", message = "Quantity must be at least 0.1 kg")
        BigDecimal quantityKg
) {
}
