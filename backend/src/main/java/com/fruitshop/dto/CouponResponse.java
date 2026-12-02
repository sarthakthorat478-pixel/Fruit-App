package com.fruitshop.dto;

import com.fruitshop.model.Coupon;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CouponResponse(
        Long id,
        String code,
        String description,
        String discountType,
        BigDecimal discountValue,
        BigDecimal minOrderAmount,
        BigDecimal maxDiscount,
        LocalDateTime validFrom,
        LocalDateTime validTo,
        int usageLimit,
        int usedCount,
        boolean active,
        boolean seasonal
) {
    public static CouponResponse from(Coupon c) {
        return new CouponResponse(
                c.getId(), c.getCode(), c.getDescription(), c.getDiscountType().name(),
                c.getDiscountValue(), c.getMinOrderAmount(), c.getMaxDiscount(),
                c.getValidFrom(), c.getValidTo(), c.getUsageLimit(), c.getUsedCount(),
                c.isActive(), c.isSeasonal());
    }
}
