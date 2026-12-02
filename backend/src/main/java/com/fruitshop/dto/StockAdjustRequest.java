package com.fruitshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record StockAdjustRequest(
        @NotBlank(message = "Type is required (IN, OUT, ADJUSTMENT)")
        String type,

        @NotNull(message = "Quantity is required")
        BigDecimal quantity,

        String note
) {
}
