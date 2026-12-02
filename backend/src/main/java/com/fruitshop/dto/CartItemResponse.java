package com.fruitshop.dto;

import com.fruitshop.model.CartItem;
import com.fruitshop.model.FruitImage;
import java.math.BigDecimal;

public record CartItemResponse(
        Long id,
        Long fruitId,
        String name,
        String imageUrl,
        BigDecimal pricePerKg,
        BigDecimal quantityKg,
        BigDecimal lineTotal,
        BigDecimal stockQuantity,
        boolean savedForLater
) {
    public static CartItemResponse from(CartItem item) {
        var fruit = item.getFruit();
        String img = fruit.getImages().stream()
                .filter(FruitImage::isPrimaryImage).map(FruitImage::getImageUrl).findFirst()
                .orElse(fruit.getImages().isEmpty() ? null : fruit.getImages().get(0).getImageUrl());
        BigDecimal line = fruit.getPricePerKg().multiply(item.getQuantityKg());
        return new CartItemResponse(
                item.getId(), fruit.getId(), fruit.getName(), img,
                fruit.getPricePerKg(), item.getQuantityKg(), line,
                fruit.getStockQuantity(), item.isSavedForLater());
    }
}
