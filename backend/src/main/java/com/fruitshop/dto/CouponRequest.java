package com.fruitshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CouponRequest(
        @NotBlank(message = "Code is required") String code,
        String description,
        @NotBlank(message = "Discount type is required (PERCENT or FLAT)") String discountType,
        @NotNull(message = "Discount value is required") BigDecimal discountValue,
        BigDecimal minOrderAmount,
        BigDecimal maxDiscount,
        LocalDateTime validFrom,
        LocalDateTime validTo,
        Integer usageLimit,
        Boolean active,
        Boolean seasonal
) {
}
